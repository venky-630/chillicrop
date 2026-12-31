package com.example.data.local

import com.example.data.model.FertilizerRecommendation
import com.example.data.model.PesticideRecommendation
import com.example.data.model.PlantDiagnosis
import com.example.data.model.PlantHealthStatus
import com.example.data.model.SavedScanRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class ScanRepository(private val scanDao: ScanDao) {

    val allScans: Flow<List<SavedScanRecord>> = scanDao.observeAllScans().map { entities ->
        entities.map { entity ->
            SavedScanRecord(
                id = entity.id,
                diagnosis = entity.toDomain()
            )
        }
    }

    suspend fun saveScan(diagnosis: PlantDiagnosis): Long {
        return scanDao.insertScan(diagnosis.toEntity())
    }

    suspend fun deleteScan(record: SavedScanRecord) {
        scanDao.deleteScanById(record.id)
        record.diagnosis.imagePath?.let { path ->
            runCatching {
                val file = File(path)
                if (file.exists()) file.delete()
            }
        }
    }

    private fun PlantDiagnosis.toEntity(): ScanEntity {
        val symptomsArray = JSONArray().apply { observedSymptoms.forEach { put(it) } }
        val precautionsArray = JSONArray().apply { precautions.forEach { put(it) } }
        val pesticidesArray = JSONArray().apply {
            pesticides.forEach { p ->
                put(JSONObject().apply {
                    put("name", p.name)
                    put("type", p.type)
                    put("dosage", p.dosage)
                    put("frequency", p.frequency)
                    put("notes", p.notes)
                })
            }
        }
        val fertilizersArray = JSONArray().apply {
            fertilizers.forEach { f ->
                put(JSONObject().apply {
                    put("name", f.name)
                    put("dosage", f.dosage)
                    put("method", f.method)
                    put("purpose", f.purpose)
                })
            }
        }

        return ScanEntity(
            isChilliPlant = isChilliPlant,
            status = status.name,
            diseaseName = diseaseName,
            scientificName = scientificName,
            confidencePercent = confidencePercent,
            healthScore = healthScore,
            severity = severity,
            needsPesticide = needsPesticide,
            pesticideUrgencyReason = pesticideUrgencyReason,
            overallConditionSummary = overallConditionSummary,
            leafCondition = leafCondition,
            fruitFlowerCondition = fruitFlowerCondition,
            stemVigor = stemVigor,
            stressFactor = stressFactor,
            observedSymptomsJson = symptomsArray.toString(),
            precautionsJson = precautionsArray.toString(),
            pesticidesJson = pesticidesArray.toString(),
            fertilizersJson = fertilizersArray.toString(),
            wateringAdvice = wateringAdvice,
            recoveryTimeline = recoveryTimeline,
            imagePath = imagePath,
            timestampMs = timestampMs
        )
    }

    private fun ScanEntity.toDomain(): PlantDiagnosis {
        fun parseStringList(raw: String): List<String> = runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                arr.optString(idx).takeIf { it.isNotBlank() }
            }
        }.getOrDefault(emptyList())

        val pesticides = runCatching {
            val arr = JSONArray(pesticidesJson)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                PesticideRecommendation(
                    name = obj.optString("name"),
                    type = obj.optString("type", "Chemical"),
                    dosage = obj.optString("dosage"),
                    frequency = obj.optString("frequency"),
                    notes = obj.optString("notes")
                )
            }
        }.getOrDefault(emptyList())

        val fertilizers = runCatching {
            val arr = JSONArray(fertilizersJson)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                FertilizerRecommendation(
                    name = obj.optString("name"),
                    dosage = obj.optString("dosage"),
                    method = obj.optString("method"),
                    purpose = obj.optString("purpose")
                )
            }
        }.getOrDefault(emptyList())

        return PlantDiagnosis(
            isChilliPlant = isChilliPlant,
            status = PlantHealthStatus.fromRaw(status),
            diseaseName = diseaseName,
            scientificName = scientificName,
            confidencePercent = confidencePercent,
            healthScore = healthScore,
            severity = severity,
            needsPesticide = needsPesticide,
            pesticideUrgencyReason = pesticideUrgencyReason,
            overallConditionSummary = overallConditionSummary,
            leafCondition = leafCondition,
            fruitFlowerCondition = fruitFlowerCondition,
            stemVigor = stemVigor,
            stressFactor = stressFactor,
            observedSymptoms = parseStringList(observedSymptomsJson),
            precautions = parseStringList(precautionsJson),
            pesticides = pesticides,
            fertilizers = fertilizers,
            wateringAdvice = wateringAdvice,
            recoveryTimeline = recoveryTimeline,
            imagePath = imagePath,
            timestampMs = timestampMs
        )
    }
}
