package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.core.ImageUtils
import com.example.core.ShareUtils
import com.example.data.model.ChilliDiseaseGuide
import com.example.data.model.DiseaseGuideEntry
import com.example.ui.ScanUiState
import com.example.ui.WeatherUiState
import com.example.ui.components.DiagnosisResultSection
import com.example.ui.components.GlassCard
import com.example.ui.components.ScannerViewfinderOverlay
import com.example.ui.theme.ChilliCrimson
import com.example.ui.theme.ChilliCrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HydrationBlue
import com.example.ui.theme.HydrationBlueContainer
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OnChilliCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.TurmericAmber
import com.example.ui.theme.TurmericAmberContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    scanState: ScanUiState,
    weatherState: WeatherUiState,
    onImageSelected: (Uri) -> Unit,
    onRetry: () -> Unit,
    onReset: () -> Unit,
    onWeatherPillClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var selectedGuideEntry by remember { mutableStateOf<DiseaseGuideEntry?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onImageSelected(uri)
        }
    }

    val launchCamera: () -> Unit = {
        runCatching {
            val (uri, _) = ImageUtils.createCameraImageUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        }.onFailure {
            Toast.makeText(context, "Could not open camera on this device.", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(
                context,
                "Camera permission denied. You can still upload a plant photo.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImageSelected(uri)
        }
    }

    val onTakePhotoClick: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            launchCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val onUploadClick = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Bar with Brand + Live Weather Quick Pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val logoPreview = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.ic_chilliguard_icon_1798695491405)
                    } else null
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(44.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.ic_chilliguard_icon_1798695491405,
                            contentDescription = "ChilliGuard logo",
                            placeholder = logoPreview,
                            error = logoPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "ChilliGuard",
                            style = MaterialTheme.typography.titleLarge,
                            color = EmeraldDeep
                        )
                        Text(
                            text = "Instant chilli plant doctor",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }

                // Live Weather Pill
                val pillText = when (weatherState) {
                    is WeatherUiState.Success -> "${weatherState.report.tempC.toInt()}°C • ${weatherState.report.humidityPercent}%"
                    is WeatherUiState.Loading -> "Weather…"
                    is WeatherUiState.Error -> "Weather"
                }
                val isSpraySafe = (weatherState as? WeatherUiState.Success)?.report?.isSafeToSpray ?: true
                Surface(
                    onClick = onWeatherPillClick,
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.22f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("header_weather_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Cloud,
                            contentDescription = "Field weather",
                            tint = if (isSpraySafe) HydrationBlue else TurmericAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = pillText,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium,
                            color = InkPrimary
                        )
                    }
                }
            }
        }

        // Main Hero Scanner Card
        item {
            GlassCard(cornerRadius = 28.dp, fillAlpha = 0.86f) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Photo Preview / Viewfinder Frame
                    val previewBitmap = when (scanState) {
                        is ScanUiState.Analyzing -> scanState.previewBitmap
                        is ScanUiState.Success -> scanState.previewBitmap
                        is ScanUiState.Error -> scanState.previewBitmap
                        ScanUiState.Idle -> null
                    }
                    val isScanning = scanState is ScanUiState.Analyzing

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFE7F3EC))
                    ) {
                        if (previewBitmap != null) {
                            Image(
                                bitmap = previewBitmap.asImageBitmap(),
                                contentDescription = "Scanned chilli plant photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            val placeholderPainter = if (LocalInspectionMode.current) {
                                painterResource(R.drawable.img_scan_placeholder_1798695490783)
                            } else null
                            AsyncImage(
                                model = R.drawable.img_scan_placeholder_1798695490783,
                                contentDescription = "Chilli leaf scan guide",
                                placeholder = placeholderPainter,
                                error = placeholderPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Subtle bottom scrim for legibility
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xCC062817))
                                    )
                                )
                        )

                        ScannerViewfinderOverlay(isScanning = isScanning)

                        if (isScanning) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0x55042113)),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(0xE605301B),
                                    border = BorderStroke(1.dp, Color(0x884ADE80))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            color = Color(0xFF86EFAC),
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = (scanState as ScanUiState.Analyzing).statusMessage,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        } else if (scanState is ScanUiState.Idle) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "Point at a chilli leaf or fruit",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Checks disease • condition • pesticides • fertilizers",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Two Action Buttons: Take Photo & Upload Photo
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onTakePhotoClick,
                            enabled = !isScanning,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("take_photo_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "Take Photo",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = onUploadClick,
                            enabled = !isScanning,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("upload_photo_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.4.dp, EmeraldPrimary.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoLibrary,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "Upload",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldPrimary
                            )
                        }
                    }
                }
            }
        }

        // Error Banner
        if (scanState is ScanUiState.Error) {
            item {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically { it / 2 }
                ) {
                    GlassCard(
                        tintColor = ChilliCrimsonContainer,
                        fillAlpha = 0.9f,
                        cornerRadius = 20.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.WarningAmber,
                                    contentDescription = "Scan error",
                                    tint = ChilliCrimson
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Scan couldn't complete",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = OnChilliCrimsonContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = scanState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (scanState.lastUri != null) {
                                    Button(
                                        onClick = onRetry,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ChilliCrimson),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("retry_scan_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Retry")
                                    }
                                }
                                OutlinedButton(
                                    onClick = onReset,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Clear", color = OnChilliCrimsonContainer)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Diagnosis Results
        if (scanState is ScanUiState.Success) {
            item {
                DiagnosisResultSection(
                    diagnosis = scanState.diagnosis,
                    onShare = { ShareUtils.shareDiagnosis(context, scanState.diagnosis) },
                    onScanAnother = {
                        onReset()
                    }
                )
            }
        }

        // Idle: Quick Chilli Guide + Hero Banner
        if (scanState is ScanUiState.Idle) {
            item {
                GlassCard(cornerRadius = 22.dp, fillAlpha = 0.85f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                    ) {
                        val heroPainter = if (LocalInspectionMode.current) {
                            painterResource(R.drawable.img_chilli_hero_1798695492223)
                        } else null
                        AsyncImage(
                            model = R.drawable.img_chilli_hero_1798695492223,
                            contentDescription = "Healthy chilli plants",
                            placeholder = heroPainter,
                            error = heroPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xDD04331C), Color(0x6604331C), Color.Transparent)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(18.dp)
                        ) {
                            Text(
                                text = "What ChilliGuard checks",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "• Disease & pest detection\n• Overall plant health score\n• Pesticides, dosages & fertilizers",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Quick Chilli Disease Guide",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // 2-Column Blinkit-style Compact Reference Grid
            val rows = ChilliDiseaseGuide.entries.chunked(2)
            rows.forEach { pair ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { entry ->
                            DiseaseGuideTile(
                                entry = entry,
                                onClick = { selectedGuideEntry = entry },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    selectedGuideEntry?.let { entry ->
        ModalBottomSheet(
            onDismissRequest = { selectedGuideEntry = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFFF6FBF8),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            DiseaseGuideSheetContent(
                entry = entry,
                onClose = { selectedGuideEntry = null }
            )
        }
    }
}

@Composable
private fun DiseaseGuideTile(
    entry: DiseaseGuideEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeBg = when {
        entry.typeLabel.contains("Viral") -> ChilliCrimsonContainer
        entry.typeLabel.contains("Fungal") -> TurmericAmberContainer
        entry.typeLabel.contains("Pest") -> HydrationBlueContainer
        else -> EmeraldContainer
    }
    val badgeTint = when {
        entry.typeLabel.contains("Viral") -> ChilliCrimson
        entry.typeLabel.contains("Fungal") -> TurmericAmber
        entry.typeLabel.contains("Pest") -> HydrationBlue
        else -> EmeraldPrimary
    }

    GlassCard(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("guide_card_${entry.id}"),
        cornerRadius = 18.dp,
        fillAlpha = 0.88f
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                color = badgeBg,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = entry.typeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeTint,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = entry.name,
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = entry.quickSymptom,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun DiseaseGuideSheetContent(
    entry: DiseaseGuideEntry,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary
                )
                Text(
                    text = entry.scientificName,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Outlined.Close, contentDescription = "Close")
            }
        }

        Surface(
            color = ChilliCrimsonContainer.copy(alpha = 0.7f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Science, contentDescription = null, tint = ChilliCrimson)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (entry.needsPesticide) "Targeted spray usually recommended" else "Monitor & manage organically",
                    style = MaterialTheme.typography.titleSmall,
                    color = OnChilliCrimsonContainer
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Shield, contentDescription = null, tint = TurmericAmber, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Precautions", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
        }
        entry.precautions.forEach { tip ->
            Text("• $tip", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.BugReport, contentDescription = null, tint = ChilliCrimson, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Pesticides / Fungicides", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
        }
        entry.pesticides.forEach { pest ->
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.14f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("${pest.name} (${pest.type})", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                    Text("${pest.dosage} • ${pest.frequency}", style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary)
                    Text(pest.notes, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Spa, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Fertilizers", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
        }
        entry.fertilizers.forEach { fert ->
            Surface(
                color = EmeraldContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(fert.name, style = MaterialTheme.typography.titleSmall, color = OnEmeraldContainer)
                    Text("${fert.dosage} • ${fert.method}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    Text(fert.purpose, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = HydrationBlue, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Watering: ${entry.wateringAdvice}", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
        }
    }
}
