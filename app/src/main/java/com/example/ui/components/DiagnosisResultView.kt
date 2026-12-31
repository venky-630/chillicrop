package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Healing
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FertilizerRecommendation
import com.example.data.model.PesticideRecommendation
import com.example.data.model.PlantDiagnosis
import com.example.data.model.PlantHealthStatus
import com.example.ui.theme.ChilliCrimson
import com.example.ui.theme.ChilliCrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HydrationBlue
import com.example.ui.theme.HydrationBlueContainer
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OnChilliCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnHydrationBlueContainer
import com.example.ui.theme.OnTurmericAmberContainer
import com.example.ui.theme.TurmericAmber
import com.example.ui.theme.TurmericAmberContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiagnosisResultSection(
    diagnosis: PlantDiagnosis,
    onShare: () -> Unit,
    onScanAnother: () -> Unit,
    modifier: Modifier = Modifier,
    showActionButtons: Boolean = true
) {
    val (accent, container, onContainer, badgeLabel) = when (diagnosis.status) {
        PlantHealthStatus.HEALTHY -> Quad(EmeraldPrimary, EmeraldContainer, OnEmeraldContainer, "Healthy Plant")
        PlantHealthStatus.MODERATE -> Quad(TurmericAmber, TurmericAmberContainer, OnTurmericAmberContainer, "Mild / Needs Care")
        PlantHealthStatus.INFECTED -> Quad(ChilliCrimson, ChilliCrimsonContainer, OnChilliCrimsonContainer, "Disease Detected")
        PlantHealthStatus.NOT_CHILLI -> Quad(HydrationBlue, HydrationBlueContainer, OnHydrationBlueContainer, "Retake Photo")
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Verdict + Animated Plant Condition Ring
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + slideInVertically(animationSpec = spring(dampingRatio = 0.8f)) { it / 3 }
        ) {
            GlassCard(fillAlpha = 0.9f) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = container,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (diagnosis.status == PlantHealthStatus.HEALTHY) {
                                            Icons.Outlined.CheckCircle
                                        } else {
                                            Icons.Outlined.WarningAmber
                                        },
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "$badgeLabel • ${diagnosis.confidencePercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = onContainer
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = diagnosis.diseaseName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = InkPrimary
                            )
                            Text(
                                text = diagnosis.scientificName,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }

                        if (diagnosis.isChilliPlant) {
                            Spacer(modifier = Modifier.width(12.dp))
                            HealthScoreGauge(score = diagnosis.healthScore)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Direct Answer: Does it need pesticides?
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (diagnosis.needsPesticide) ChilliCrimsonContainer else EmeraldContainer,
                        border = BorderStroke(
                            1.dp,
                            if (diagnosis.needsPesticide) ChilliCrimson.copy(alpha = 0.25f)
                            else EmeraldPrimary.copy(alpha = 0.25f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (diagnosis.needsPesticide) ChilliCrimson else EmeraldPrimary
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (diagnosis.needsPesticide) {
                                        Icons.Outlined.Science
                                    } else {
                                        Icons.Outlined.Spa
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (diagnosis.needsPesticide) {
                                        "Pesticide / Spray Needed: YES"
                                    } else {
                                        "Pesticide Needed: NO"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (diagnosis.needsPesticide) OnChilliCrimsonContainer else OnEmeraldContainer
                                )
                                if (diagnosis.pesticideUrgencyReason.isNotBlank()) {
                                    Text(
                                        text = diagnosis.pesticideUrgencyReason,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                    }

                    if (diagnosis.overallConditionSummary.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = diagnosis.overallConditionSummary,
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkSecondary
                        )
                    }
                }
            }
        }

        if (diagnosis.isChilliPlant) {
            // 2. Plant Condition Breakdown (2x2 Bento Grid)
            GlassCard(cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        icon = Icons.Outlined.Eco,
                        title = "Plant Condition",
                        iconTint = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ConditionTile(
                            label = "Leaves",
                            value = diagnosis.leafCondition,
                            icon = Icons.Outlined.Spa,
                            modifier = Modifier.weight(1f)
                        )
                        ConditionTile(
                            label = "Fruits / Flowers",
                            value = diagnosis.fruitFlowerCondition,
                            icon = Icons.Outlined.LocalFlorist,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ConditionTile(
                            label = "Stem Vigor",
                            value = diagnosis.stemVigor,
                            icon = Icons.Outlined.Healing,
                            modifier = Modifier.weight(1f)
                        )
                        ConditionTile(
                            label = "Primary Stress",
                            value = "${diagnosis.stressFactor} (${diagnosis.severity})",
                            icon = Icons.Outlined.Thermostat,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (diagnosis.observedSymptoms.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            diagnosis.observedSymptoms.forEach { symptom ->
                                Surface(
                                    color = EmeraldContainer.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = symptom,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnEmeraldContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Recommended Pesticides / Fungicides
            if (diagnosis.pesticides.isNotEmpty()) {
                GlassCard(cornerRadius = 22.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeader(
                            icon = Icons.Outlined.BugReport,
                            title = "Pesticides & Sprays",
                            iconTint = ChilliCrimson
                        )
                        diagnosis.pesticides.forEach { item ->
                            PesticideCard(item)
                        }
                    }
                }
            }

            // 4. Precautions
            if (diagnosis.precautions.isNotEmpty()) {
                GlassCard(cornerRadius = 22.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SectionHeader(
                            icon = Icons.Outlined.Shield,
                            title = "Precautions",
                            iconTint = TurmericAmber
                        )
                        diagnosis.precautions.forEachIndexed { idx, step ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = TurmericAmberContainer,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnTurmericAmberContainer
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 5. Fertilizers & Nutrients
            if (diagnosis.fertilizers.isNotEmpty()) {
                GlassCard(cornerRadius = 22.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeader(
                            icon = Icons.Outlined.Spa,
                            title = "Fertilizers & Recovery",
                            iconTint = EmeraldPrimary
                        )
                        diagnosis.fertilizers.forEach { fert ->
                            FertilizerCard(fert)
                        }
                    }
                }
            }

            // 6. Watering & Recovery Timeline
            GlassCard(cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(HydrationBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WaterDrop,
                            contentDescription = null,
                            tint = HydrationBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Watering & Recovery",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = diagnosis.wateringAdvice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                        if (diagnosis.recoveryTimeline.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Expected recovery: ${diagnosis.recoveryTimeline}",
                                style = MaterialTheme.typography.labelSmall,
                                color = HydrationBlue
                            )
                        }
                    }
                }
            }
        }

        if (showActionButtons) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("share_report_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.45f))
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share", color = EmeraldPrimary)
                }
                Button(
                    onClick = onScanAnother,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("scan_another_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Scan Another", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
    iconTint: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary
        )
    }
}

@Composable
private fun ConditionTile(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun PesticideCard(item: PesticideRecommendation) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ChilliCrimsonContainer.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, ChilliCrimson.copy(alpha = 0.16f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = if (item.type.contains("Organic", ignoreCase = true) ||
                        item.type.contains("Bio", ignoreCase = true)
                    ) EmeraldContainer else ChilliCrimsonContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = item.type,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.type.contains("Organic", ignoreCase = true) ||
                            item.type.contains("Bio", ignoreCase = true)
                        ) OnEmeraldContainer else OnChilliCrimsonContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "Dosage: ${item.dosage}  •  ${item.frequency}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = InkSecondary
            )
            if (item.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        }
    }
}

@Composable
private fun FertilizerCard(item: FertilizerRecommendation) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = EmeraldContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.16f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = Color.White.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = item.method,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Dosage: ${item.dosage}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = InkSecondary
            )
            if (item.purpose.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.purpose,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
