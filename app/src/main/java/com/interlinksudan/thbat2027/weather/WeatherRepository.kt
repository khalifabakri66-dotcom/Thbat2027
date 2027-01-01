package com.interlinksudan.thbat2027.weather

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import com.interlinksudan.thbat2027.data.City
import kotlin.math.abs

private const val WEATHER_PREFS = "thbat_weather_cache"
private val KHARTOUM_ZONE: ZoneId = ZoneId.of("Africa/Khartoum")

/**
 * Independent global numerical models exposed individually by Open-Meteo.
 * Provider APIs that merely repackage these same model runs are deliberately
 * not counted as extra votes.
 */
internal data class WeatherModelSource(val id: String, val label: String, val family: String)

internal val GLOBAL_WEATHER_MODELS = listOf(
    WeatherModelSource("ecmwf_ifs025", "ECMWF IFS", "ECMWF"),
    WeatherModelSource("ecmwf_aifs025_single", "ECMWF AIFS", "ECMWF"),
    WeatherModelSource("ncep_gfs_global", "NOAA GFS", "NOAA"),
    WeatherModelSource("ncep_aigfs025", "NOAA AI-GFS", "NOAA"),
    WeatherModelSource("ncep_gfs_graphcast025", "NOAA GFS-GraphCast", "NOAA"),
    WeatherModelSource("icon_global", "DWD ICON", "DWD"),
    WeatherModelSource("cmc_gem_gdps", "Canada GEM", "CMC"),
    WeatherModelSource("ukmo_global_deterministic_10km", "UK Met Office", "UKMO"),
    WeatherModelSource("jma_gsm", "Japan JMA", "JMA"),
    WeatherModelSource("cma_grapes_global", "China CMA", "CMA"),
    WeatherModelSource("bom_access_global", "Australia ACCESS", "BOM"),
    WeatherModelSource("kma_gdps", "Korea KMA", "KMA"),
    WeatherModelSource("meteofrance_arpege_world", "Météo-France ARPEGE World", "Météo-France")
)

internal data class WeatherHour(
    val timeMillis: Long,
    val temperature: Double?,
    val code: Int?,
    val precipitationProbability: Double?,
    val precipitationMm: Double?,
    val windGustKmh: Double?
)

internal data class WeatherEvent(
    val key: String,
    val title: String,
    val icon: String,
    val startMillis: Long,
    val endMillis: Long
)

internal data class WeatherSnapshot(
    val temperatureC: Double,
    val apparentC: Double?,
    val weatherCode: Int,
    val modelCount: Int,
    val modelTotal: Int,
    val sourceNames: List<String>,
    val temperatureSpreadC: Double,
    val fetchedAtMillis: Long,
    val events: List<WeatherEvent>,
    val dustUgM3: Double?,
    val pm10UgM3: Double?
) {
    fun toCacheJson(): String {
        val root = JSONObject()
            .put("temperatureC", temperatureC)
            .put("apparentC", apparentC ?: JSONObject.NULL)
            .put("weatherCode", weatherCode)
            .put("modelCount", modelCount)
            .put("modelTotal", modelTotal)
            .put("sourceNames", JSONArray().also { array -> sourceNames.forEach { array.put(it) } })
            .put("temperatureSpreadC", temperatureSpreadC)
            .put("fetchedAtMillis", fetchedAtMillis)
            .put("dustUgM3", dustUgM3 ?: JSONObject.NULL)
            .put("pm10UgM3", pm10UgM3 ?: JSONObject.NULL)
        val array = JSONArray()
        events.forEach { event ->
            array.put(JSONObject()
                .put("key", event.key)
                .put("title", event.title)
                .put("icon", event.icon)
                .put("startMillis", event.startMillis)
                .put("endMillis", event.endMillis))
        }
        root.put("events", array)
        return root.toString()
    }

    companion object {
        fun fromCacheJson(raw: String): WeatherSnapshot? = runCatching {
            val root = JSONObject(raw)
            val namesJson = root.optJSONArray("sourceNames") ?: JSONArray()
            val sourceNames = (0 until namesJson.length()).map { namesJson.optString(it) }
            val eventsJson = root.optJSONArray("events") ?: JSONArray()
            val events = (0 until eventsJson.length()).mapNotNull { index ->
                val item = eventsJson.optJSONObject(index) ?: return@mapNotNull null
                WeatherEvent(
                    item.getString("key"), item.getString("title"), item.getString("icon"),
                    item.getLong("startMillis"), item.getLong("endMillis")
                )
            }
            WeatherSnapshot(
                temperatureC = root.getDouble("temperatureC"),
                apparentC = root.optNullableDouble("apparentC"),
                weatherCode = root.optInt("weatherCode", 0),
                modelCount = root.optInt("modelCount", 0),
                modelTotal = root.optInt("modelTotal", GLOBAL_WEATHER_MODELS.map { it.family }.distinct().size),
                sourceNames = sourceNames,
                temperatureSpreadC = root.optDouble("temperatureSpreadC", 0.0),
                fetchedAtMillis = root.getLong("fetchedAtMillis"),
                events = events,
                dustUgM3 = root.optNullableDouble("dustUgM3"),
                pm10UgM3 = root.optNullableDouble("pm10UgM3")
            )
        }.getOrNull()
    }
}

private fun JSONObject.optNullableDouble(key: String): Double? =
    if (isNull(key) || !has(key)) null else optDouble(key).takeIf { it.isFinite() }

private data class ModelResult(
    val source: WeatherModelSource,
    val currentTemperature: Double?,
    val apparentTemperature: Double?,
    val currentCode: Int?,
    val hours: List<WeatherHour>
)

private data class AirQualityResult(
    val dustByHour: Map<Long, Double>,
    val pm10ByHour: Map<Long, Double>,
    val currentDust: Double?,
    val currentPm10: Double?
)

internal object WeatherRepository {
    /** Read the latest successful weather snapshot without starting network work from a notification update. */
    fun cachedTemperatureC(context: Context, city: City): Double? {
        val key = "snapshot_v3_${weatherCoordinate(city.latitude)}_${weatherCoordinate(city.longitude)}"
        val raw = context.applicationContext
            .getSharedPreferences(WEATHER_PREFS, Context.MODE_PRIVATE)
            .getString(key, null) ?: return null
        return WeatherSnapshot.fromCacheJson(raw)?.temperatureC
    }

    suspend fun load(context: Context, city: City): WeatherSnapshot? {
        val prefs = context.applicationContext.getSharedPreferences(WEATHER_PREFS, Context.MODE_PRIVATE)
        val cacheKey = "snapshot_v3_${weatherCoordinate(city.latitude)}_${weatherCoordinate(city.longitude)}"
        val oldCache = prefs.getString(cacheKey, null)?.let(WeatherSnapshot::fromCacheJson)
        val now = System.currentTimeMillis()
        if (oldCache != null && now - oldCache.fetchedAtMillis < 30 * 60 * 1000L) return oldCache

        val models = coroutineScope {
            GLOBAL_WEATHER_MODELS.map { source ->
                async(Dispatchers.IO) { fetchModel(source, city) }
            }.awaitAll().filterNotNull()
        }
        if (models.isEmpty()) return oldCache

        val air = withContext(Dispatchers.IO) { fetchAirQuality(city) }
        // First combine models from the same national centre (e.g. ECMWF IFS + AIFS),
        // then compare centres. This prevents one provider from receiving two votes.
        val familyModels = models.groupBy { it.source.family }
        val familyTemperatures = familyModels.values.mapNotNull { family ->
            median(family.mapNotNull { it.currentTemperature }.filter { it in -30.0..60.0 })
        }.sorted()
        if (familyTemperatures.isEmpty()) return oldCache

        val centre = median(familyTemperatures) ?: return oldCache
        val deviations = familyTemperatures.map { abs(it - centre) }
        val mad = median(deviations) ?: 0.0
        val outlierLimit = maxOf(2.0, mad * 3.5)
        val acceptedFamilies = familyModels.mapNotNull { (family, results) ->
            val familyTemperature = median(
                results.mapNotNull { it.currentTemperature }.filter { it in -30.0..60.0 }
            )
            family.takeIf { familyTemperature != null && abs(familyTemperature - centre) <= outlierLimit }
        }.toSet().ifEmpty { familyModels.keys }
        // Apply the same accepted-family set to every current-weather field.
        // Otherwise an outlier excluded from temperature could still influence
        // the apparent temperature or the displayed weather condition.
        val acceptedModelGroups = familyModels.filterKeys { it in acceptedFamilies }
        val currentTemps = acceptedModelGroups.values.mapNotNull { family ->
            median(family.mapNotNull { it.currentTemperature }.filter { it in -30.0..60.0 })
        }.ifEmpty { familyTemperatures }
        val currentTime = System.currentTimeMillis()
        val temperature = median(currentTemps) ?: return oldCache
        val apparent = median(acceptedModelGroups.values.mapNotNull { family ->
            median(family.mapNotNull { it.apparentTemperature }.filter { it in -60.0..70.0 })
        })
        val familyCodes = acceptedModelGroups.values.mapNotNull { family ->
            mode(family.mapNotNull { it.currentCode })
        }
        val commonCode = mode(familyCodes) ?: 0
        val spread = (currentTemps.maxOrNull()!! - currentTemps.minOrNull()!!).coerceAtLeast(0.0)

        val groupedHours = models.filter { it.source.family in acceptedFamilies }.flatMap { model ->
            model.hours.map { model.source.family to it }
        }.groupBy { it.second.timeMillis }
        val aggregateHours = groupedHours.mapNotNull { (time, familyRows) ->
            if (time < currentTime - 30 * 60 * 1000L) return@mapNotNull null
            val byFamily = familyRows.groupBy { it.first }.values.map { rows -> rows.map { it.second } }
            WeatherHour(
                timeMillis = time,
                temperature = median(byFamily.mapNotNull { rows -> median(rows.mapNotNull { it.temperature }) }),
                code = mode(byFamily.mapNotNull { rows -> mode(rows.mapNotNull { it.code }) }),
                precipitationProbability = median(byFamily.mapNotNull { rows -> median(rows.mapNotNull { it.precipitationProbability }) }),
                precipitationMm = median(byFamily.mapNotNull { rows -> median(rows.mapNotNull { it.precipitationMm }) }),
                windGustKmh = median(byFamily.mapNotNull { rows -> median(rows.mapNotNull { it.windGustKmh }) })
            )
        }.sortedBy { it.timeMillis }

        val events = buildEvents(aggregateHours, air, currentTime)
        val snapshot = WeatherSnapshot(
            temperatureC = temperature,
            apparentC = apparent,
            weatherCode = commonCode,
            modelCount = currentTemps.size,
            modelTotal = GLOBAL_WEATHER_MODELS.map { it.family }.distinct().size,
            sourceNames = models.filter { it.currentTemperature != null && it.source.family in acceptedFamilies }.map { it.source.label },
            temperatureSpreadC = spread,
            fetchedAtMillis = currentTime,
            events = events,
            dustUgM3 = air?.currentDust,
            pm10UgM3 = air?.currentPm10
        )
        prefs.edit().putString(cacheKey, snapshot.toCacheJson()).apply()
        return snapshot
    }

    private suspend fun fetchModel(source: WeatherModelSource, city: City): ModelResult? =
        withContext(Dispatchers.IO) {
            runCatching {
                val query = listOf(
                    "latitude=${weatherCoordinate(city.latitude)}",
                    "longitude=${weatherCoordinate(city.longitude)}",
                    "models=${source.id}",
                    "current=temperature_2m,apparent_temperature,weather_code",
                    "hourly=temperature_2m,precipitation_probability,precipitation,weather_code,wind_gusts_10m",
                    "forecast_days=2",
                    "timezone=Africa%2FKhartoum",
                    "temperature_unit=celsius",
                    "wind_speed_unit=kmh"
                ).joinToString("&")
                val json = requestJson("https://api.open-meteo.com/v1/forecast?$query")
                val current = json.optJSONObject("current")
                val hourly = json.optJSONObject("hourly") ?: JSONObject()
                val times = hourly.optJSONArray("time") ?: JSONArray()
                val temperatures = hourly.optJSONArray("temperature_2m")
                val probabilities = hourly.optJSONArray("precipitation_probability")
                val precipitation = hourly.optJSONArray("precipitation")
                val codes = hourly.optJSONArray("weather_code")
                val gusts = hourly.optJSONArray("wind_gusts_10m")
                val hours = (0 until times.length()).mapNotNull { index ->
                    val time = parseTime(times.optString(index)) ?: return@mapNotNull null
                    WeatherHour(
                        time,
                        temperatures?.nullableNumber(index),
                        codes?.nullableNumber(index)?.toInt(),
                        probabilities?.nullableNumber(index),
                        precipitation?.nullableNumber(index),
                        gusts?.nullableNumber(index)
                    )
                }
                ModelResult(
                    source,
                    current?.optNullableDouble("temperature_2m"),
                    current?.optNullableDouble("apparent_temperature"),
                    current?.optNullableDouble("weather_code")?.toInt(),
                    hours
                )
            }.getOrNull()
        }

    private suspend fun fetchAirQuality(city: City): AirQualityResult? =
        withContext(Dispatchers.IO) {
            runCatching {
                val query = "latitude=${weatherCoordinate(city.latitude)}&longitude=${weatherCoordinate(city.longitude)}" +
                    "&current=dust,pm10&hourly=dust,pm10&forecast_days=2" +
                    "&domains=cams_global&timezone=Africa%2FKhartoum"
                val json = requestJson("https://air-quality-api.open-meteo.com/v1/air-quality?$query")
                val current = json.optJSONObject("current")
                val hourly = json.optJSONObject("hourly") ?: JSONObject()
                val times = hourly.optJSONArray("time") ?: JSONArray()
                val dust = hourly.optJSONArray("dust")
                val pm10 = hourly.optJSONArray("pm10")
                val dustMap = mutableMapOf<Long, Double>()
                val pm10Map = mutableMapOf<Long, Double>()
                for (index in 0 until times.length()) {
                    val time = parseTime(times.optString(index)) ?: continue
                    dust?.nullableNumber(index)?.let { dustMap[time] = it }
                    pm10?.nullableNumber(index)?.let { pm10Map[time] = it }
                }
                AirQualityResult(
                    dustMap, pm10Map,
                    current?.optNullableDouble("dust"),
                    current?.optNullableDouble("pm10")
                )
            }.getOrNull()
        }

    private fun buildEvents(
        hours: List<WeatherHour>,
        air: AirQualityResult?,
        now: Long
    ): List<WeatherEvent> {
        val future = hours.filter { it.timeMillis >= now && it.timeMillis <= now + 24 * 60 * 60 * 1000L }
        if (future.isEmpty()) return emptyList()
        fun nearestValue(values: Map<Long, Double>?, time: Long): Double? {
            val nearest = values?.minByOrNull { abs(it.key - time) } ?: return null
            return nearest.value.takeIf { abs(nearest.key - time) <= 90 * 60 * 1000L }
        }
        val definitions = listOf(
            Triple("thunder", "عواصف رعدية", "ϟ"),
            Triple("rain", "أمطار متوقعة", "☂"),
            Triple("dust", "غبار أو أتربة", "≋"),
            Triple("fog", "ضباب", "≋"),
            Triple("wind", "رياح نشطة", "↝")
        )
        return definitions.mapNotNull { (key, title, icon) ->
            val firstIndex = future.indexOfFirst { hour ->
                val code = hour.code ?: 0
                when (key) {
                    "thunder" -> code in setOf(95, 96, 99)
                    "rain" -> (code in 51..67 || code in 80..82 || code in 95..99) ||
                        (hour.precipitationProbability ?: 0.0) >= 45.0 ||
                        (hour.precipitationMm ?: 0.0) >= 0.3
                    "dust" -> (nearestValue(air?.dustByHour, hour.timeMillis) ?: 0.0) >= 60.0 ||
                        (nearestValue(air?.pm10ByHour, hour.timeMillis) ?: 0.0) >= 100.0
                    "fog" -> code == 45 || code == 48
                    "wind" -> (hour.windGustKmh ?: 0.0) >= 50.0
                    else -> false
                }
            }
            if (firstIndex < 0) return@mapNotNull null
            val start = future[firstIndex].timeMillis
            val nextClear = future.drop(firstIndex + 1).firstOrNull { hour ->
                val code = hour.code ?: 0
                when (key) {
                    "thunder" -> code !in setOf(95, 96, 99)
                    "rain" -> code !in 51..67 && code !in 80..82 && code !in 95..99 &&
                        (hour.precipitationProbability ?: 0.0) < 45.0 &&
                        (hour.precipitationMm ?: 0.0) < 0.3
                    "dust" -> (nearestValue(air?.dustByHour, hour.timeMillis) ?: 0.0) < 60.0 &&
                        (nearestValue(air?.pm10ByHour, hour.timeMillis) ?: 0.0) < 100.0
                    "fog" -> code != 45 && code != 48
                    "wind" -> (hour.windGustKmh ?: 0.0) < 50.0
                    else -> true
                }
            }
            val end = (nextClear?.timeMillis ?: (start + 2 * 60 * 60 * 1000L)).coerceAtLeast(start + 60 * 60 * 1000L)
            WeatherEvent(key, title, icon, start, end)
        }.sortedBy { it.startMillis }.take(4)
    }

    private fun requestJson(url: String): JSONObject {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 12_000
        connection.requestMethod = "GET"
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("User-Agent", "Thbat2027-Android/1.0")
        return try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (status !in 200..299) error("Weather API HTTP $status")
            JSONObject(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun JSONArray.nullableNumber(index: Int): Double? {
        if (index !in 0 until length() || isNull(index)) return null
        return optDouble(index).takeIf { it.isFinite() }
    }

    private fun parseTime(value: String): Long? = runCatching {
        OffsetDateTime.parse(value).toInstant().toEpochMilli()
    }.recoverCatching {
        LocalDateTime.parse(value, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            .atZone(KHARTOUM_ZONE).toInstant().toEpochMilli()
    }.getOrNull()

    private fun weatherCoordinate(value: Double): String =
        String.format(Locale.US, "%.4f", value)

    private fun mode(values: List<Int>): Int? =
        values.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key

    private fun median(values: List<Double>): Double? {
        val sorted = values.filter { it.isFinite() }.sorted()
        if (sorted.isEmpty()) return null
        val middle = sorted.size / 2
        return if (sorted.size % 2 == 0) (sorted[middle - 1] + sorted[middle]) / 2.0 else sorted[middle]
    }
}
