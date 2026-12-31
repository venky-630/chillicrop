package com.example.data.model

data class PesticideRecommendation(
    val name: String,
    val type: String, // "Organic" or "Chemical" or "Fungicide"
    val dosage: String,
    val frequency: String,
    val notes: String
)

data class FertilizerRecommendation(
    val name: String,
    val dosage: String,
    val method: String,
    val purpose: String
)

data class PlantDiagnosis(
    val isChilliPlant: Boolean,
    val status: PlantHealthStatus,
    val diseaseName: String,
    val scientificName: String,
    val confidencePercent: Int,
    val healthScore: Int, // 0..100
    val severity: String, // "None", "Mild", "Moderate", "Severe"
    val needsPesticide: Boolean,
    val pesticideUrgencyReason: String,
    val overallConditionSummary: String,
    val leafCondition: String,
    val fruitFlowerCondition: String,
    val stemVigor: String,
    val stressFactor: String,
    val observedSymptoms: List<String>,
    val precautions: List<String>,
    val pesticides: List<PesticideRecommendation>,
    val fertilizers: List<FertilizerRecommendation>,
    val wateringAdvice: String,
    val recoveryTimeline: String,
    val imagePath: String? = null,
    val timestampMs: Long = System.currentTimeMillis()
)

enum class PlantHealthStatus {
    HEALTHY,
    MODERATE,
    INFECTED,
    NOT_CHILLI;

    companion object {
        fun fromRaw(raw: String): PlantHealthStatus = when (raw.trim().uppercase()) {
            "HEALTHY" -> HEALTHY
            "MODERATE", "MILD", "WARNING" -> MODERATE
            "INFECTED", "DISEASED", "SEVERE" -> INFECTED
            "NOT_CHILLI" -> NOT_CHILLI
            else -> MODERATE
        }
    }
}

data class SavedScanRecord(
    val id: Long = 0,
    val diagnosis: PlantDiagnosis
)
