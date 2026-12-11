package com.mrbachorecz.noalcohol

import com.mrbachorecz.noalcohol.maincard.isSantaSeason
import java.time.LocalDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SantaSeasonTest {

    @Test
    fun `starts on december 6`() {
        assertFalse(isSantaSeason(LocalDate.of(2026, 12, 5)))
        assertTrue(isSantaSeason(LocalDate.of(2026, 12, 6)))
    }

    @Test
    fun `ends on december 23, before the christmas ornaments`() {
        assertTrue(isSantaSeason(LocalDate.of(2026, 12, 23)))
        assertFalse(isSantaSeason(LocalDate.of(2026, 12, 24)))
    }

    @Test
    fun `covers the days in between`() {
        assertTrue(isSantaSeason(LocalDate.of(2026, 12, 11)))
        assertTrue(isSantaSeason(LocalDate.of(2026, 12, 18)))
    }

    @Test
    fun `is off outside december`() {
        assertFalse(isSantaSeason(LocalDate.of(2026, 11, 6)))
        assertFalse(isSantaSeason(LocalDate.of(2027, 1, 6)))
        assertFalse(isSantaSeason(LocalDate.of(2026, 6, 12)))
    }

    @Test
    fun `is off on new year and on christmas day`() {
        assertFalse(isSantaSeason(LocalDate.of(2026, 12, 25)))
        assertFalse(isSantaSeason(LocalDate.of(2026, 12, 31)))
        assertFalse(isSantaSeason(LocalDate.of(2027, 1, 1)))
    }
}
