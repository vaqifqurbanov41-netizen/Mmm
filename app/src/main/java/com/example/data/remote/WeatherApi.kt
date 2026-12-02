package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

data class OpenMeteoResponse(
    val current: CurrentWeatherDto? = null,
    val daily: DailyWeatherDto? = null,
)

data class CurrentWeatherDto(
    @param:Json(name = "temperature_2m") val temperature2m: Double = 0.0,
    @param:Json(name = "relative_humidity_2m") val humidity2m: Int = 0,
    val precipitation: Double = 0.0,
    @param:Json(name = "wind_speed_10m") val windSpeed10m: Double = 0.0,
)

data class DailyWeatherDto(
    val time: List<String> = emptyList(),
    @param:Json(name = "temperature_2m_max") val tempMax: List<Double> = emptyList(),
    @param:Json(name = "temperature_2m_min") val tempMin: List<Double> = emptyList(),
    @param:Json(name = "precipitation_sum") val precipitationSum: List<Double> = emptyList(),
    @param:Json(name = "wind_speed_10m_max") val windMax: List<Double> = emptyList(),
)

data class HistoricalClimateResponse(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val elevation: Double? = null,
    val daily: HistoricalDailyDto? = null,
)

data class HistoricalDailyDto(
    val time: List<String> = emptyList(),
    @param:Json(name = "temperature_2m_max") val tempMax: List<Double?> = emptyList(),
    @param:Json(name = "temperature_2m_min") val tempMin: List<Double?> = emptyList(),
    @param:Json(name = "temperature_2m_mean") val tempMean: List<Double?> = emptyList(),
    @param:Json(name = "precipitation_sum") val precipitationSum: List<Double?> = emptyList(),
    @param:Json(name = "et0_fao_evapotranspiration") val et0Sum: List<Double?> = emptyList(),
    @param:Json(name = "wind_speed_10m_max") val windMax: List<Double?> = emptyList(),
    @param:Json(name = "shortwave_radiation_sum") val radiationSum: List<Double?> = emptyList(),
    @param:Json(name = "relative_humidity_2m_mean") val humidityMean: List<Double?> = emptyList(),
    @param:Json(name = "rain_sum") val rainSum: List<Double?> = emptyList(),
    @param:Json(name = "snowfall_sum") val snowfallSum: List<Double?> = emptyList(),
    @param:Json(name = "wind_gusts_10m_max") val windGustsMax: List<Double?> = emptyList(),
    @param:Json(name = "wind_direction_10m_dominant") val windDirectionDominant: List<Double?> = emptyList(),
    @param:Json(name = "sunshine_duration") val sunshineDuration: List<Double?> = emptyList(),
    @param:Json(name = "cloud_cover_mean") val cloudCoverMean: List<Double?> = emptyList(),
    @param:Json(name = "pressure_msl_mean") val pressureMslMean: List<Double?> = emptyList(),
    @param:Json(name = "weather_code") val weatherCode: List<Int?> = emptyList(),
)

interface OpenMeteoService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m",
        @Query("daily") daily: String = "temperature_2m_max,temperature_2m_min,precipitation_sum,wind_speed_10m_max",
        @Query("timezone") timezone: String = "auto",
    ): OpenMeteoResponse

    @GET("https://archive-api.open-meteo.com/v1/archive")
    suspend fun getHistoricalClimate(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String,
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,temperature_2m_mean,precipitation_sum,rain_sum,snowfall_sum,relative_humidity_2m_mean,pressure_msl_mean,cloud_cover_mean,wind_speed_10m_max,wind_gusts_10m_max,wind_direction_10m_dominant,shortwave_radiation_sum,sunshine_duration,et0_fao_evapotranspiration",
        @Query("timezone") timezone: String = "auto",
    ): HistoricalClimateResponse

    companion object {
        private const val CHUNK_MAX_DAYS = 1800

        fun create(): OpenMeteoService {
            val client = OkHttpClient.Builder()
                .connectTimeout(25, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .callTimeout(90, TimeUnit.SECONDS)
                .build()
            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()
            return Retrofit.Builder()
                .baseUrl("https://api.open-meteo.com/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(OpenMeteoService::class.java)
        }

        fun splitDateRangeChunks(
            startDate: String,
            endDate: String,
            maxChunkDays: Int = CHUNK_MAX_DAYS,
        ): List<Pair<String, String>> {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val start = runCatching { fmt.parse(startDate.trim()) }.getOrNull() ?: return listOf(startDate to endDate)
            val end = runCatching { fmt.parse(endDate.trim()) }.getOrNull() ?: return listOf(startDate to endDate)
            if (start.after(end)) return emptyList()
            val safeChunkDays = maxChunkDays.coerceAtLeast(30)

            val chunks = mutableListOf<Pair<String, String>>()
            val cursor = Calendar.getInstance().apply { time = start }
            val endCal = Calendar.getInstance().apply { time = end }
            while (!cursor.after(endCal)) {
                val chunkStart = fmt.format(cursor.time)
                val chunkEndCal = (cursor.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, safeChunkDays - 1) }
                if (chunkEndCal.after(endCal)) {
                    chunkEndCal.time = endCal.time
                }
                val chunkEnd = fmt.format(chunkEndCal.time)
                chunks.add(chunkStart to chunkEnd)
                cursor.time = chunkEndCal.time
                cursor.add(Calendar.DAY_OF_YEAR, 1)
            }
            return chunks
        }

        fun mergeHistoricalResponses(responses: List<HistoricalClimateResponse>): HistoricalClimateResponse {
            if (responses.isEmpty()) return HistoricalClimateResponse()
            if (responses.size == 1) return responses.first()
            val first = responses.first()
            val seenDates = HashSet<String>()
            val time = mutableListOf<String>()
            val tempMax = mutableListOf<Double?>()
            val tempMin = mutableListOf<Double?>()
            val tempMean = mutableListOf<Double?>()
            val precip = mutableListOf<Double?>()
            val et0 = mutableListOf<Double?>()
            val windMax = mutableListOf<Double?>()
            val radiation = mutableListOf<Double?>()
            val humidity = mutableListOf<Double?>()
            val rain = mutableListOf<Double?>()
            val snow = mutableListOf<Double?>()
            val gusts = mutableListOf<Double?>()
            val windDir = mutableListOf<Double?>()
            val sunshine = mutableListOf<Double?>()
            val cloud = mutableListOf<Double?>()
            val pressure = mutableListOf<Double?>()
            val weatherCode = mutableListOf<Int?>()

            responses.forEach { resp ->
                val d = resp.daily ?: return@forEach
                d.time.forEachIndexed { idx, date ->
                    if (seenDates.add(date)) {
                        time.add(date)
                        tempMax.add(d.tempMax.getOrNull(idx))
                        tempMin.add(d.tempMin.getOrNull(idx))
                        tempMean.add(d.tempMean.getOrNull(idx))
                        precip.add(d.precipitationSum.getOrNull(idx))
                        et0.add(d.et0Sum.getOrNull(idx))
                        windMax.add(d.windMax.getOrNull(idx))
                        radiation.add(d.radiationSum.getOrNull(idx))
                        humidity.add(d.humidityMean.getOrNull(idx))
                        rain.add(d.rainSum.getOrNull(idx))
                        snow.add(d.snowfallSum.getOrNull(idx))
                        gusts.add(d.windGustsMax.getOrNull(idx))
                        windDir.add(d.windDirectionDominant.getOrNull(idx))
                        sunshine.add(d.sunshineDuration.getOrNull(idx))
                        cloud.add(d.cloudCoverMean.getOrNull(idx))
                        pressure.add(d.pressureMslMean.getOrNull(idx))
                        weatherCode.add(d.weatherCode.getOrNull(idx))
                    }
                }
            }
            return HistoricalClimateResponse(
                latitude = first.latitude,
                longitude = first.longitude,
                elevation = first.elevation ?: responses.firstNotNullOfOrNull { it.elevation },
                daily = HistoricalDailyDto(
                    time = time,
                    tempMax = tempMax,
                    tempMin = tempMin,
                    tempMean = tempMean,
                    precipitationSum = precip,
                    et0Sum = et0,
                    windMax = windMax,
                    radiationSum = radiation,
                    humidityMean = humidity,
                    rainSum = rain,
                    snowfallSum = snow,
                    windGustsMax = gusts,
                    windDirectionDominant = windDir,
                    sunshineDuration = sunshine,
                    cloudCoverMean = cloud,
                    pressureMslMean = pressure,
                    weatherCode = weatherCode,
                ),
            )
        }

        suspend fun fetchHistoricalClimateChunked(
            service: OpenMeteoService,
            latitude: Double,
            longitude: Double,
            startDate: String,
            endDate: String,
            onChunkProgress: ((Int, Int) -> Unit)? = null,
        ): HistoricalClimateResponse {
            val chunks = splitDateRangeChunks(startDate, endDate)
            if (chunks.size <= 1) {
                onChunkProgress?.invoke(1, 1)
                return service.getHistoricalClimate(
                    latitude = latitude,
                    longitude = longitude,
                    startDate = startDate,
                    endDate = endDate,
                )
            }
            val responses = mutableListOf<HistoricalClimateResponse>()
            chunks.forEachIndexed { idx, (cStart, cEnd) ->
                onChunkProgress?.invoke(idx + 1, chunks.size)
                responses.add(
                    service.getHistoricalClimate(
                        latitude = latitude,
                        longitude = longitude,
                        startDate = cStart,
                        endDate = cEnd,
                    )
                )
            }
            return mergeHistoricalResponses(responses)
        }
    }
}
