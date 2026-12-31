package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.ShareUtils
import com.example.data.model.PlantHealthStatus
import com.example.data.model.SavedScanRecord
import com.example.ui.components.DiagnosisResultSection
import com.example.ui.components.GlassCard
import com.example.ui.theme.ChilliCrimson
import com.example.ui.theme.ChilliCrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OnChilliCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnTurmericAmberContainer
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.TurmericAmber
import com.example.ui.theme.TurmericAmberContainer
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    scans: List<SavedScanRecord>,
    onDeleteScan: (SavedScanRecord) -> Unit,
    onStartScanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedRecord by remember { mutableStateOf<SavedScanRecord?>(null) }

    val healthyCount = scans.count { it.diagnosis.status == PlantHealthStatus.HEALTHY }
    val actionNeededCount = scans.count { it.diagnosis.needsPesticide }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Scan History",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EmeraldDeep
                )
                Text(
                    text = "Saved locally on this phone — no login needed",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        }

        if (scans.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryStatTile(
                        label = "Total",
                        value = "${scans.size}",
                        color = InkPrimary,
                        bg = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatTile(
                        label = "Healthy",
                        value = "$healthyCount",
                        color = EmeraldPrimary,
                        bg = EmeraldContainer,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatTile(
                        label = "Spray Needed",
                        value = "$actionNeededCount",
                        color = ChilliCrimson,
                        bg = ChilliCrimsonContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            items(scans, key = { it.id }) { record ->
                HistoryScanCard(
                    record = record,
                    onClick = { selectedRecord = record },
                    onDelete = { onDeleteScan(record) }
                )
            }
        } else {
            item {
                GlassCard(
                    cornerRadius = 26.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(EmeraldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Eco,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "No plant scans yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Snap or upload a chilli leaf photo to check for disease, plant condition, and exact spray guidance.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onStartScanClick,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("empty_history_scan_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DocumentScanner,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scan First Plant")
                        }
                    }
                }
            }
        }
    }

    selectedRecord?.let { record ->
        ModalBottomSheet(
            onDismissRequest = { selectedRecord = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFFF3FAF6),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 32.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatScanDate(record.diagnosis.timestampMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = InkMuted
                    )
                    IconButton(onClick = { selectedRecord = null }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close")
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                DiagnosisResultSection(
                    diagnosis = record.diagnosis,
                    onShare = { ShareUtils.shareDiagnosis(context, record.diagnosis) },
                    onScanAnother = {
                        selectedRecord = null
                        onStartScanClick()
                    }
                )
            }
        }
    }
}

@Composable
private fun SummaryStatTile(
    label: String,
    value: String,
    color: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMedium,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary
            )
        }
    }
}

@Composable
private fun HistoryScanCard(
    record: SavedScanRecord,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val d = record.diagnosis
    val (badgeColor, badgeBg) = when (d.status) {
        PlantHealthStatus.HEALTHY -> OnEmeraldContainer to EmeraldContainer
        PlantHealthStatus.MODERATE -> OnTurmericAmberContainer to TurmericAmberContainer
        else -> OnChilliCrimsonContainer to ChilliCrimsonContainer
    }
    val previewFile = d.imagePath?.let { File(it) }?.takeIf { it.exists() }
    val fallbackPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_scan_placeholder_1798695490783)
    } else null

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("history_card_${record.id}"),
        cornerRadius = 20.dp,
        fillAlpha = 0.88f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = previewFile ?: R.drawable.img_scan_placeholder_1798695490783,
                contentDescription = "Saved plant scan thumbnail",
                placeholder = fallbackPainter,
                error = fallbackPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = d.diseaseName,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = badgeBg, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "Health ${d.healthScore}/100",
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (d.needsPesticide) {
                        Text(
                            text = "Spray",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChilliCrimson
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatScanDate(d.timestampMs),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_scan_${record.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete scan",
                    tint = InkMuted
                )
            }
        }
    }
}

private fun formatScanDate(timestampMs: Long): String {
    val formatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return formatter.format(Date(timestampMs))
}
