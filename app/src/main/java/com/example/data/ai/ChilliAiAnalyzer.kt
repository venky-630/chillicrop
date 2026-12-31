package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.FertilizerRecommendation
import com.example.data.model.PesticideRecommendation
import com.example.data.model.PlantDiagnosis
import com.example.data.model.PlantHealthStatus
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ChilliAiAnalyzer"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class ChilliAiAnalyzer {

    private val diagnosisSchema = Schema.obj(
        properties = mapOf(
            "isChilliPlant" to Schema.boolean(description = "True if image shows a chilli/pepper plant, leaf, stem, flower, or fruit"),
            "status" to Schema.enumeration(
                values = listOf("HEALTHY", "MODERATE", "INFECTED", "NOT_CHILLI"),
                description = "Overall plant health classification"
            ),
            "diseaseName" to Schema.string(description = "Short common name of detected disease/pest, or 'Healthy Chilli Plant' if none"),
            "scientificName" to Schema.string(description = "Scientific/pathogen name or 'Capsicum annuum' if healthy"),
            "confidencePercent" to Schema.integer(description = "Confidence score from 0 to 100"),
            "healthScore" to Schema.integer(description = "Overall plant condition health score from 0 to 100"),
            "severity" to Schema.enumeration(
                values = listOf("None", "Mild", "Moderate", "Severe"),
                description = "Disease or stress severity level"
            ),
            "needsPesticide" to Schema.boolean(description = "True if pesticide, insecticide, or fungicide spray is recommended now"),
            "pesticideUrgencyReason" to Schema.string(description = "One clear sentence explaining why pesticide is or is not needed"),
            "overallConditionSummary" to Schema.string(description = "2 crisp farmer-friendly sentences assessing overall plant condition"),
            "leafCondition" to Schema.string(description = "Short status of leaves, e.g. 'Vibrant green', 'Yellow curling edges', 'Brown necrotic spots'"),
            "fruitFlowerCondition" to Schema.string(description = "Short status of visible flowers/fruits or 'Not visible in photo'"),
            "stemVigor" to Schema.string(description = "Short status of stem/petiole or 'Not visible in photo'"),
            "stressFactor" to Schema.string(description = "Primary suspected stress: Fungal, Viral, Pest, Nutrient, Heat/Water, or None"),
            "observedSymptoms" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 specific visual clues observed in the image"
            ),
            "precautions" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 practical immediate precautions to protect the crop"
            ),
            "pesticides" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Product or active ingredient name"),
                        "type" to Schema.string(description = "Organic, Fungicide, Insecticide, or Bactericide"),
                        "dosage" to Schema.string(description = "Exact dilution e.g. 2 ml per liter of water"),
                        "frequency" to Schema.string(description = "When and how often to spray"),
                        "notes" to Schema.string(description = "Short safety or application tip")
                    )
                ),
                description = "1 to 3 targeted pesticides/fungicides if needed; empty array if plant is healthy"
            ),
            "fertilizers" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Fertilizer or micronutrient name"),
                        "dosage" to Schema.string(description = "Practical dosage per liter or per acre"),
                        "method" to Schema.string(description = "Foliar spray, drip fertigation, or soil basal"),
                        "purpose" to Schema.string(description = "How it helps plant recovery")
                    )
                ),
                description = "1 to 3 recovery fertilizers or nutrient boosters"
            ),
            "wateringAdvice" to Schema.string(description = "Actionable watering and drainage instruction for this plant condition"),
            "recoveryTimeline" to Schema.string(description = "Expected timeline for visible recovery e.g. '7–14 days with prompt spray'")
        )
    )

    private val systemPrompt = content {
        text(
            "You are an expert agricultural pathologist specializing in chilli crops (Capsicum annuum). " +
                "Inspect the submitted plant photo carefully. Identify whether it is a chilli/pepper plant (or crop leaf/fruit), " +
                "detect any disease (such as Leaf Curl Virus, Anthracnose/Die-back, Powdery Mildew, Bacterial Leaf Spot, Cercospora, " +
                "Thrips, Mites, Wilt, or nutrient deficiency), assess overall plant condition with a 0-100 health score, " +
                "and clearly state whether pesticides/fungicides are needed right now. " +
                "Give practical, concise, accurate dosages suitable for Indian and global chilli farmers, including both organic and targeted treatments. " +
                "If the image is NOT a plant or chilli crop, set isChilliPlant to false, status to NOT_CHILLI, needsPesticide to false, and politely ask for a clear close-up photo of a chilli leaf or plant. " +
                "If the plant looks healthy, celebrate it, set needsPesticide to false, pesticides to empty list, and still give preventive precautions and light maintenance nutrition."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = diagnosisSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model transient error; falling back to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyzePlant(
        bitmap: Bitmap,
        weatherContext: String? = null,
        onStatusProgress: (String) -> Unit = {}
    ): PlantDiagnosis {
        val weatherLine = if (!weatherContext.isNullOrBlank()) {
            "\nCurrent local field weather context: $weatherContext"
        } else {
            ""
        }

        val prompt = content {
            image(bitmap)
            text(
                "Analyze this plant photo for chilli crop disease, overall plant condition, " +
                    "whether pesticides are needed, precautions, pesticide/fungicide options with dosages, " +
                    "and fertilizer recommendations.$weatherLine"
            )
        }

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            var receivedFirstText = false
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    if (!receivedFirstText) {
                        receivedFirstText = true
                        onStatusProgress("Building care plan & dosages…")
                    }
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI returned an empty diagnosis. Please try a clearer photo.")
        }

        return parseDiagnosisJson(jsonText)
    }

    private fun parseDiagnosisJson(rawJson: String): PlantDiagnosis {
        val json = JSONObject(rawJson)

        fun readStringList(key: String): List<String> {
            val arr = json.optJSONArray(key) ?: return emptyList()
            return (0 until arr.length()).mapNotNull { idx ->
                arr.optString(idx).takeIf { it.isNotBlank() }
            }
        }

        val pesticides = buildList {
            val arr = json.optJSONArray("pesticides")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        PesticideRecommendation(
                            name = obj.optString("name", "Neem Oil"),
                            type = obj.optString("type", "Organic"),
                            dosage = obj.optString("dosage", "Follow label dosage"),
                            frequency = obj.optString("frequency", "As needed"),
                            notes = obj.optString("notes", "")
                        )
                    )
                }
            }
        }

        val fertilizers = buildList {
            val arr = json.optJSONArray("fertilizers")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        FertilizerRecommendation(
                            name = obj.optString("name", "NPK 19:19:19"),
                            dosage = obj.optString("dosage", "Follow label dosage"),
                            method = obj.optString("method", "Foliar spray"),
                            purpose = obj.optString("purpose", "")
                        )
                    )
                }
            }
        }

        return PlantDiagnosis(
            isChilliPlant = json.optBoolean("isChilliPlant", true),
            status = PlantHealthStatus.fromRaw(json.optString("status", "MODERATE")),
            diseaseName = json.optString("diseaseName", "Unknown Condition"),
            scientificName = json.optString("scientificName", "Capsicum annuum"),
            confidencePercent = json.optInt("confidencePercent", 80).coerceIn(0, 100),
            healthScore = json.optInt("healthScore", 50).coerceIn(0, 100),
            severity = json.optString("severity", "Moderate"),
            needsPesticide = json.optBoolean("needsPesticide", false),
            pesticideUrgencyReason = json.optString("pesticideUrgencyReason", ""),
            overallConditionSummary = json.optString("overallConditionSummary", ""),
            leafCondition = json.optString("leafCondition", "Reviewed"),
            fruitFlowerCondition = json.optString("fruitFlowerCondition", "Not visible"),
            stemVigor = json.optString("stemVigor", "Not visible"),
            stressFactor = json.optString("stressFactor", "None"),
            observedSymptoms = readStringList("observedSymptoms"),
            precautions = readStringList("precautions"),
            pesticides = pesticides,
            fertilizers = fertilizers,
            wateringAdvice = json.optString("wateringAdvice", "Water evenly at the root zone in the morning."),
            recoveryTimeline = json.optString("recoveryTimeline", "7–14 days with consistent care")
        )
    }
}
