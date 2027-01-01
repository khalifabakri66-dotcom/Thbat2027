package com.interlinksudan.thbat2027.data

data class City(
    val name: String,
    val state: String,
    val latitude: Double,
    val longitude: Double,
    val isDeviceLocation: Boolean = false,
    val deviceAreaLabel: String? = null
) {
    val locationLabel: String get() = if (!isDeviceLocation) "$name · $state"
        else {
            val arabicArea = deviceAreaLabel?.trim()?.takeIf { label ->
                label.any { it in '\u0600'..'\u06FF' }
            }
            arabicArea ?: listOf(name.takeIf { it != "موقعك الحالي" }, state)
                .filterNotNull()
                .filter { it.isNotBlank() }
                .joinToString("، ")
                .ifBlank { "موقعك الحالي" }
        }
}

object SudanCities {
    val cities = listOf(
        City("الحصاحيصا", "الجزيرة", 14.7526, 33.2984), City("ود مدني", "الجزيرة", 14.4012, 33.5199), City("المناقل", "الجزيرة", 14.2459, 32.9891),
        City("الخرطوم", "الخرطوم", 15.5007, 32.5599), City("أم درمان", "الخرطوم", 15.6445, 32.4777), City("بحري", "الخرطوم", 15.6392, 32.5341),
        City("بورتسودان", "البحر الأحمر", 19.6158, 37.2164), City("سواكن", "البحر الأحمر", 19.1059, 37.3321), City("هيا", "البحر الأحمر", 18.3350, 36.3830),
        City("كسلا", "كسلا", 15.4500, 36.4000), City("حلفا الجديدة", "كسلا", 15.3167, 35.6000), City("أروما", "كسلا", 15.8000, 36.1333),
        City("القضارف", "القضارف", 14.0349, 35.3834), City("الفاو", "القضارف", 14.1000, 34.3667), City("قلع النحل", "القضارف", 13.7333, 35.2333),
        City("سنار", "سنار", 13.5691, 33.5672), City("سنجة", "سنار", 13.1483, 33.9312), City("الدندر", "سنار", 13.2000, 34.1667),
        City("الدمازين", "النيل الأزرق", 11.7891, 34.3592), City("الروصيرص", "النيل الأزرق", 11.8667, 34.3833), City("باو", "النيل الأزرق", 11.2500, 34.1000),
        City("ربك", "النيل الأبيض", 13.1809, 32.7390), City("كوستي", "النيل الأبيض", 13.1629, 32.6635), City("الدويم", "النيل الأبيض", 14.0012, 32.3116),
        City("الأبيض", "شمال كردفان", 13.1842, 30.2167), City("أم روابة", "شمال كردفان", 12.9061, 31.2158), City("بارا", "شمال كردفان", 13.7000, 30.3667),
        City("كادوقلي", "جنوب كردفان", 11.0111, 29.7183), City("الدلنج", "جنوب كردفان", 12.0500, 29.6500), City("أبو جبيهة", "جنوب كردفان", 11.4560, 31.2285),
        City("الفولة", "غرب كردفان", 11.7130, 28.3462), City("بابنوسة", "غرب كردفان", 11.3333, 27.8000), City("المجلد", "غرب كردفان", 11.0333, 27.7333),
        City("الفاشر", "شمال دارفور", 13.6279, 25.3494), City("كتم", "شمال دارفور", 14.2000, 24.6667), City("مليط", "شمال دارفور", 14.2000, 25.2167),
        City("نيالا", "جنوب دارفور", 12.0535, 24.8800), City("عد الفرسان", "جنوب دارفور", 11.4167, 24.9833), City("برام", "جنوب دارفور", 11.0000, 24.9000),
        City("الضعين", "شرق دارفور", 11.4619, 26.1258), City("عديلة", "شرق دارفور", 11.0000, 26.1500), City("أبو كارنكا", "شرق دارفور", 11.2500, 26.3000),
        City("زالنجي", "وسط دارفور", 12.9096, 23.4706), City("مكجر", "وسط دارفور", 12.5500, 23.2833), City("نيرتتي", "وسط دارفور", 12.9500, 24.0500),
        City("الجنينة", "غرب دارفور", 13.4526, 22.4473), City("سربا", "غرب دارفور", 13.8000, 22.9000), City("كرينك", "غرب دارفور", 13.5000, 22.8000),
        City("الدامر", "نهر النيل", 17.5900, 33.9592), City("عطبرة", "نهر النيل", 17.7022, 33.9864), City("شندي", "نهر النيل", 16.6915, 33.4341),
        City("دنقلا", "الشمالية", 19.1667, 30.4833), City("مروي", "الشمالية", 18.4833, 31.8167), City("وادي حلفا", "الشمالية", 21.8000, 31.3500)
    )
    fun nearestCity(latitude: Double, longitude: Double, maxLabelDistanceKm: Double = 80.0): City {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0)
        fun distanceKm(city: City): Double {
            val dLat = Math.toRadians(city.latitude - latitude)
            val dLon = Math.toRadians(city.longitude - longitude)
            val lat1 = Math.toRadians(latitude)
            val lat2 = Math.toRadians(city.latitude)
            val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
                kotlin.math.cos(lat1) * kotlin.math.cos(lat2) *
                kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)
            return 6371.0 * 2 * kotlin.math.asin(kotlin.math.sqrt(a.coerceIn(0.0, 1.0)))
        }
        val nearest = cities.minByOrNull(::distanceKm) ?: default
        return if (distanceKm(nearest) > maxLabelDistanceKm) {
            City("موقعك الحالي", "", latitude, longitude, isDeviceLocation = true)
        } else nearest
    }

    val default = cities.first()
}
