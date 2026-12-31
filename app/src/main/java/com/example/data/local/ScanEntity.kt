package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plant_scans")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isChilliPlant: Boolean,
    val status: String,
    val diseaseName: String,
    val scientificName: String,
    val confidencePercent: Int,
    val healthScore: Int,
    val severity: String,
    val needsPesticide: Boolean,
    val pesticideUrgencyReason: String,
    val overallConditionSummary: String,
    val leafCondition: String,
    val fruitFlowerCondition: String,
    val stemVigor: String,
    val stressFactor: String,
    val observedSymptomsJson: String,
    val precautionsJson: String,
    val pesticidesJson: String,
    val fertilizersJson: String,
    val wateringAdvice: String,
    val recoveryTimeline: String,
    val imagePath: String?,
    val timestampMs: Long
)
