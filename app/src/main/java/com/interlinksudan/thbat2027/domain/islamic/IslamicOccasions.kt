package com.interlinksudan.thbat2027.domain.islamic

import java.time.LocalDate
import java.time.chrono.HijrahDate

/**
 * Returns the next date in the supported Hijri occasion list.
 * This is a calendar estimate; local moon-sighting may differ.
 */
fun nextIslamicOccasion(today: LocalDate): Pair<String, LocalDate> {
    val hijriYear = HijrahDate.from(today).get(java.time.temporal.ChronoField.YEAR)
    val occasions = listOf(
        Triple(1, 1, "رأس السنة الهجرية"),
        Triple(3, 12, "المولد النبوي الشريف"),
        Triple(9, 1, "بداية شهر رمضان"),
        Triple(10, 1, "عيد الفطر المبارك"),
        Triple(12, 9, "يوم عرفة"),
        Triple(12, 10, "عيد الأضحى المبارك")
    )
    val next = (hijriYear..hijriYear + 1).flatMap { year ->
        occasions.map { (month, day, name) ->
            name to LocalDate.from(HijrahDate.of(year, month, day))
        }
    }.filter { (_, date) -> !date.isBefore(today) }
        .minByOrNull { it.second }
    return checkNotNull(next) { "No upcoming Hijri occasion found for $today" }
}
