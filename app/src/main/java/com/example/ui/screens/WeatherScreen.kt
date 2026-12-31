package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.weather.FarmLocation
import com.example.data.weather.HourlySlot
import com.example.data.weather.PresetChilliLocations
import com.example.ui.WeatherUiState
import com.example.ui.components.GlassCard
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
import com.example.ui.theme.OnTurmericAmberContainer
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.TurmericAmber
import com.example.ui.theme.TurmericAmberContainer
import com.google.android.gms.location.LocationServices

@Composable
fun WeatherScreen(
    weatherState: WeatherUiState,
    selectedLocation: FarmLocation,
    onSelectLocation: (FarmLocation) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    @SuppressLint("MissingPermission")
    fun fetchGpsLocation() {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.lastLocation
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    onSelectLocation(
                        FarmLocation(
                            name = "My Field",
                            region = "GPS Location",
                            latitude = loc.latitude,
                            longitude = loc.longitude
                        )
                    )
                } else {
                    Toast.makeText(
                        context,
                        "GPS fix unavailable yet. Showing ${selectedLocation.name}.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(context, "Could not get GPS location.", Toast.LENGTH_SHORT).show()
            }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchGpsLocation()
        } else {
            Toast.makeText(context, "Location permission denied. Pick a chilli belt below.", Toast.LENGTH_SHORT).show()
        }
    }

    val onUseGpsClick = {
        val hasCoarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasFine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCoarse || hasFine) {
            fetchGpsLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Field Weather",
                        style = MaterialTheme.typography.headlineMedium,
                        color = EmeraldDeep
                    )
                    Text(
                        text = "Live temp, humidity, water & spray advice",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("refresh_weather_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh weather",
                        tint = EmeraldPrimary
                    )
                }
            }
        }

        // Location chips + GPS
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onUseGpsClick,
                    shape = RoundedCornerShape(20.dp),
                    color = EmeraldPrimary,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("use_gps_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MyLocation,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Use GPS",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }

                PresetChilliLocations.all.forEach { loc ->
                    val isSelected = selectedLocation.name == loc.name
                    Surface(
                        onClick = { onSelectLocation(loc) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) EmeraldContainer else Color.White.copy(alpha = 0.8f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) EmeraldPrimary else EmeraldPrimary.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = loc.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) OnEmeraldContainer else InkSecondary
                            )
                        }
                    }
                }
            }
        }

        when (weatherState) {
            is WeatherUiState.Loading -> {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = EmeraldPrimary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Fetching live weather for ${selectedLocation.name}…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                        }
                    }
                }
            }

            is WeatherUiState.Error -> {
                item {
                    GlassCard(tintColor = ChilliCrimsonContainer, fillAlpha = 0.9f) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "Weather unavailable",
                                style = MaterialTheme.typography.titleMedium,
                                color = OnChilliCrimsonContainer
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = weatherState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onRefresh,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Try Again")
                            }
                        }
                    }
                }
            }

            is WeatherUiState.Success -> {
                val report = weatherState.report

                // Atmospheric Hero Weather Card
                item {
                    GlassCard(cornerRadius = 28.dp, fillAlpha = 0.9f) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            val bannerPainter = if (LocalInspectionMode.current) {
                                painterResource(R.drawable.img_weather_banner_1798695492103)
                            } else null
                            AsyncImage(
                                model = R.drawable.img_weather_banner_1798695492103,
                                contentDescription = "Chilli farm rows",
                                placeholder = bannerPainter,
                                error = bannerPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xBB06361F), Color(0xE0042213))
                                        )
                                    )
                            )
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column {
                                        Text(
                                            text = report.locationName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "${report.regionLabel} • ${report.conditionLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${report.tempC.toInt()}°C",
                                            fontFamily = SpaceGroteskFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 40.sp,
                                            color = Color.White,
                                            lineHeight = 42.sp
                                        )
                                        Text(
                                            text = "Feels ${report.feelsLikeC.toInt()}°C",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HeroStatPill(
                                        icon = Icons.Outlined.WaterDrop,
                                        label = "Humidity",
                                        value = "${report.humidityPercent}%",
                                        modifier = Modifier.weight(1f)
                                    )
                                    HeroStatPill(
                                        icon = Icons.Outlined.Grass,
                                        label = "Soil Water",
                                        value = "${report.soilMoisturePercent}%",
                                        modifier = Modifier.weight(1f)
                                    )
                                    HeroStatPill(
                                        icon = Icons.Outlined.Thermostat,
                                        label = "Rain",
                                        value = "${report.rainMm} mm",
                                        modifier = Modifier.weight(1f)
                                    )
                                    HeroStatPill(
                                        icon = Icons.Outlined.Air,
                                        label = "Wind",
                                        value = "${report.windKmh.toInt()} km/h",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Smart Crop Action Advisories
                item {
                    AdvisoryCard(
                        icon = if (report.isSafeToSpray) Icons.Outlined.CheckCircle else Icons.Outlined.Science,
                        accent = if (report.isSafeToSpray) EmeraldPrimary else TurmericAmber,
                        container = if (report.isSafeToSpray) EmeraldContainer else TurmericAmberContainer,
                        onContainer = if (report.isSafeToSpray) OnEmeraldContainer else OnTurmericAmberContainer,
                        category = "Pesticide Spray Window",
                        headline = report.sprayHeadline,
                        detail = report.sprayDetail
                    )
                }

                item {
                    AdvisoryCard(
                        icon = Icons.Outlined.WaterDrop,
                        accent = HydrationBlue,
                        container = HydrationBlueContainer,
                        onContainer = Color(0xFF0C4A6E),
                        category = "Water & Irrigation",
                        headline = report.wateringHeadline,
                        detail = report.wateringDetail
                    )
                }

                item {
                    val (riskAccent, riskBg, riskOn) = when (report.outbreakRiskLevel) {
                        "High" -> Triple(ChilliCrimson, ChilliCrimsonContainer, OnChilliCrimsonContainer)
                        "Moderate" -> Triple(TurmericAmber, TurmericAmberContainer, OnTurmericAmberContainer)
                        else -> Triple(EmeraldPrimary, EmeraldContainer, OnEmeraldContainer)
                    }
                    AdvisoryCard(
                        icon = Icons.Outlined.WarningAmber,
                        accent = riskAccent,
                        container = riskBg,
                        onContainer = riskOn,
                        category = "Chilli Outbreak Risk • ${report.outbreakRiskLevel}",
                        headline = "${report.outbreakRiskLevel} disease pressure",
                        detail = report.outbreakDetail
                    )
                }

                // Hourly Forecast Strip
                if (report.hourlySlots.isNotEmpty()) {
                    item {
                        Text(
                            text = "Today's Hourly Conditions",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(report.hourlySlots) { slot ->
                                HourlyTile(slot)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFBBF7D0),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 10.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdvisoryCard(
    icon: ImageVector,
    accent: Color,
    container: Color,
    onContainer: Color,
    category: String,
    headline: String,
    detail: String
) {
    GlassCard(cornerRadius = 22.dp, fillAlpha = 0.88f) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelSmall,
                    color = onContainer
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            }
        }
    }
}

@Composable
private fun HourlyTile(slot: HourlySlot) {
    GlassCard(
        cornerRadius = 18.dp,
        fillAlpha = 0.86f,
        modifier = Modifier.width(82.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = slot.timeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${slot.tempC}°C",
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InkPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${slot.humidityPercent}% RH",
                style = MaterialTheme.typography.bodySmall,
                color = HydrationBlue,
                fontSize = 11.sp
            )
            Text(
                text = "Rain ${slot.rainChancePercent}%",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
                fontSize = 10.sp
            )
        }
    }
}
