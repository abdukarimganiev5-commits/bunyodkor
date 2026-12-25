package com.example

import com.example.domain.ArendaUtils
import com.example.domain.MonthKey
import com.example.domain.formatMoney
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArendaUtilsTest {

    @Test
    fun clientMatch_lastFourDigitsAndName() {
        assertTrue(ArendaUtils.isClientMatch("Али Каримов", "92 600 8444", "8444"))
        assertTrue(ArendaUtils.isClientMatch("Али Каримов", "92 600 8444", "926008444"))
        assertTrue(ArendaUtils.isClientMatch("Али Каримов", "92 600 8444", "али"))
        assertFalse(ArendaUtils.isClientMatch("Али Каримов", "92 600 8444", "1234"))
        assertFalse(ArendaUtils.isClientMatch("Али Каримов", "92 600 8444", "   "))
    }

    @Test
    fun calculateDaysAndCost_sameDayCountsAsOne() {
        val day = ArendaUtils.epochDayFromYmd(2026, 11, 25)
        assertEquals(1, ArendaUtils.calculateDaysUsed(day, day))
        assertEquals(1, ArendaUtils.calculateDaysUsed(day + 2, day))
        assertEquals(5, ArendaUtils.calculateDaysUsed(day, day + 5))
        assertEquals(250.0, ArendaUtils.calculateCost(5, 25.0, 2), 0.001)
    }

    @Test
    fun parseDecimal_acceptsCommaAndDot() {
        assertEquals(12.5, ArendaUtils.parseDecimal("12,5")!!, 0.001)
        assertEquals(100.0, ArendaUtils.parseDecimal(" 100.0 ")!!, 0.001)
        assertNull(ArendaUtils.parseDecimal(""))
        assertNull(ArendaUtils.parseDecimal("abc"))
    }

    @Test
    fun monthKey_wrapsAcrossYears() {
        val dec = MonthKey(2026, 11)
        assertEquals(MonthKey(2027, 0), dec.next())
        assertEquals(MonthKey(2026, 10), dec.previous())
        assertEquals("Декабр 2026", ArendaUtils.formatMonthTitle(dec))
    }

    @Test
    fun formatMoney_wholeAndFractional() {
        assertEquals("1 250", formatMoney(1250.0))
        assertEquals("12.50", formatMoney(12.5))
    }
}
