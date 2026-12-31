package com.example.data.weather

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    val current: CurrentWeatherDto? = null,
    val hourly: HourlyWeatherDto? = null
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    @Json(name = "temperature_2m") val temperature2m: Double = 0.0,
    @Json(name = "apparent_temperature") val apparentTemperature: Double = 0.0,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int = 0,
    val precipitation: Double = 0.0,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double = 0.0,
    @Json(name = "weather_code") val weatherCode: Int = 0
)

@JsonClass(generateAdapter = true)
data class HourlyWeatherDto(
    val time: List<String> = emptyList(),
    @Json(name = "temperature_2m") val temperature2m: List<Double> = emptyList(),
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: List<Int> = emptyList(),
    @Json(name = "precipitation_probability") val precipitationProbability: List<Int> = emptyList(),
    @Json(name = "soil_moisture_0_to_1cm") val soilMoisture0To1cm: List<Double?> = emptyList()
)

interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,apparent_temperature,relative_humidity_2m,precipitation,wind_speed_10m,weather_code",
        @Query("hourly") hourly: String = "temperature_2m,relative_humidity_2m,precipitation_probability,soil_moisture_0_to_1cm",
        @Query("forecast_days") forecastDays: Int = 1,
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoResponse
}

data class FarmLocation(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double
)

object PresetChilliLocations {
    val all = listOf(
        FarmLocation("Guntur", "Andhra Pradesh", 16.3067, 80.4365),
        FarmLocation("Warangal", "Telangana", 17.9689, 79.5941),
        FarmLocation("Byadgi", "Karnataka", 14.6806, 75.4892),
        FarmLocation("Khammam", "Telangana", 17.2473, 80.1514),
        FarmLocation("Nashik", "Maharashtra", 19.9975, 73.7898)
    )
}

data class HourlySlot(
    val timeLabel: String,
    val tempC: Int,
    val humidityPercent: Int,
    val rainChancePercent: Int
)

data class FieldWeatherReport(
    val locationName: String,
    val regionLabel: String,
    val tempC: Double,
    val feelsLikeC: Double,
    val humidityPercent: Int,
    val rainMm: Double,
    val windKmh: Double,
    val soilMoisturePercent: Int,
    val conditionLabel: String,
    val isSafeToSpray: Boolean,
    val sprayHeadline: String,
    val sprayDetail: String,
    val wateringHeadline: String,
    val wateringDetail: String,
    val outbreakRiskLevel: String, // "Low", "Moderate", "High"
    val outbreakDetail: String,
    val hourlySlots: List<HourlySlot>
) {
    fun toAiContextString(): String {
        return "$locationName: ${tempC.toInt()}°C, ${humidityPercent}% humidity, " +
            "${rainMm}mm rain, wind ${windKmh.toInt()} km/h, soil moisture ${soilMoisturePercent}%. " +
            "Spray safety: $sprayHeadline. Risk: $outbreakRiskLevel."
    }
}

class WeatherRepository {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val api: OpenMeteoApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoApi::class.java)
    }

    suspend fun fetchWeather(location: FarmLocation): FieldWeatherReport {
        val response = api.getForecast(
            latitude = location.latitude,
            longitude = location.longitude
        )
        val current = response.current ?: throw IllegalStateException("Weather data unavailable.")
        val hourly = response.hourly

        val soilRaw = hourly?.soilMoisture0To1cm?.firstOrNull { it != null } ?: 0.22
        val soilPercent = (soilRaw * 100.0).toInt().coerceIn(5, 100)

        val rainChanceNextHours = hourly?.precipitationProbability?.take(8)?.maxOrNull() ?: 0

        val isRainy = current.precipitation > 0.2 || rainChanceNextHours >= 55
        val isWindy = current.windSpeed10m >= 18.0
        val isHotMidday = current.temperature2m >= 35.0
        val isSafeToSpray = !isRainy && !isWindy && !isHotMidday

        val (sprayHeadline, sprayDetail) = when {
            isRainy -> "Hold Spray — Rain Expected" to "Rain (${current.precipitation} mm / ${rainChanceNextHours}% chance) will wash off pesticides. Wait for a dry 4-hour window."
            isWindy -> "Caution — High Wind" to "Wind at ${current.windSpeed10m.toInt()} km/h causes spray drift. Apply early morning or evening below 15 km/h."
            isHotMidday -> "Wait for Cool Hours" to "High heat (${current.temperature2m.toInt()}°C) may cause leaf burn. Spray before 9 AM or after 5 PM."
            else -> "Good Spray Window" to "Calm wind (${current.windSpeed10m.toInt()} km/h), low rain risk, and moderate temperature suit foliar sprays."
        }

        val (wateringHeadline, wateringDetail) = when {
            current.precipitation >= 2.0 || rainChanceNextHours >= 70 ->
                "Skip Irrigation Today" to "Sufficient moisture expected from rain. Check field drainage to prevent chilli root rot and wilt."
            soilPercent < 25 || current.temperature2m >= 33.0 ->
                "Water Deeply (Morning)" to "Soil moisture is low (${soilPercent}%). Give drip/furrow irrigation at dawn; keep leaves dry."
            soilPercent > 65 ->
                "Light / Hold Watering" to "Soil holds good moisture (${soilPercent}%). Overwatering invites Phytophthora wilt."
            else ->
                "Normal Drip Schedule" to "Soil moisture (${soilPercent}%) is balanced. Water at the root zone in the early morning."
        }

        val (riskLevel, riskDetail) = when {
            current.relativeHumidity2m >= 78 && current.temperature2m in 20.0..32.0 ->
                "High" to "Warm & humid (${current.relativeHumidity2m}% RH) favors Anthracnose, Die-back & fungal leaf spots. Inspect lower canopy daily."
            current.temperature2m >= 32.0 && current.relativeHumidity2m <= 50 ->
                "Moderate" to "Hot, dry weather favors Thrips & Yellow Mites, which transmit Leaf Curl Virus. Monitor tender shoots."
            current.relativeHumidity2m >= 68 ->
                "Moderate" to "Rising humidity (${current.relativeHumidity2m}% RH) can trigger Powdery Mildew or Cercospora leaf spots."
            else ->
                "Low" to "Balanced temperature and humidity reduce immediate fungal and pest flare-up risk."
        }

        val slots = buildList {
            if (hourly != null) {
                val count = minOf(hourly.time.size, 12)
                for (i in 0 until count) {
                    val rawTime = hourly.time[i]
                    val hourLabel = rawTime.substringAfter("T", rawTime).take(5)
                    add(
                        HourlySlot(
                            timeLabel = hourLabel,
                            tempC = hourly.temperature2m.getOrNull(i)?.toInt() ?: current.temperature2m.toInt(),
                            humidityPercent = hourly.relativeHumidity2m.getOrNull(i) ?: current.relativeHumidity2m,
                            rainChancePercent = hourly.precipitationProbability.getOrNull(i) ?: 0
                        )
                    )
                }
            }
        }

        return FieldWeatherReport(
            locationName = location.name,
            regionLabel = location.region,
            tempC = current.temperature2m,
            feelsLikeC = current.apparentTemperature,
            humidityPercent = current.relativeHumidity2m,
            rainMm = current.precipitation,
            windKmh = current.windSpeed10m,
            soilMoisturePercent = soilPercent,
            conditionLabel = mapWmoCode(current.weatherCode),
            isSafeToSpray = isSafeToSpray,
            sprayHeadline = sprayHeadline,
            sprayDetail = sprayDetail,
            wateringHeadline = wateringHeadline,
            wateringDetail = wateringDetail,
            outbreakRiskLevel = riskLevel,
            outbreakDetail = riskDetail,
            hourlySlots = slots
        )
    }

    private fun mapWmoCode(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Misty / Foggy"
        51, 53, 55 -> "Light Drizzle"
        61, 63, 65 -> "Rain"
        80, 81, 82 -> "Rain Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Humid / Fair"
    }
}
