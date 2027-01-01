package com.interlinksudan.thbat2027.domain.islamic

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class IslamicOccasionsTest {
    @Test
    fun nextOccasionIsNotBeforeReferenceDate() {
        val referenceDate = LocalDate.of(2027, 1, 2)
        val (name, date) = nextIslamicOccasion(referenceDate)

        assertTrue(name.isNotBlank())
        assertFalse(date.isBefore(referenceDate))
    }

    @Test
    fun occasionOnReferenceDateIsIncluded() {
        val referenceDate = LocalDate.of(2027, 1, 2)
        val (_, date) = nextIslamicOccasion(referenceDate)

        assertFalse(date.isBefore(referenceDate))
    }
}
