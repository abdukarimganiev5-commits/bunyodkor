package com.example.domain

import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

data class CartItem(
    val productId: Int,
    val productName: String,
    val quantity: Int,
    val dailyPrice: Double,
)

data class ReturnReceipt(
    val clientName: String,
    val clientPhone: String,
    val lines: List<ReceiptLine>,
    val grandTotal: Double,
) {
    fun toShareText(): String = buildString {
        appendLine("БУНЁДКОР — Чек (Қабули бор)")
        appendLine("Клент: $clientName ($clientPhone)")
        appendLine("--------------------------------")
        lines.forEach { line ->
            appendLine("• ${line.productName} (${line.quantity} дона × ${line.daysUsed} рӯз × ${formatMoney(line.dailyPrice)}) = ${formatMoney(line.totalCost)} сом.")
        }
        appendLine("--------------------------------")
        appendLine("ИТОГ (ҶАМЪИ ПАРДОХТ): ${formatMoney(grandTotal)} сомонӣ")
    }
}

data class ReceiptLine(
    val productName: String,
    val quantity: Int,
    val daysUsed: Int,
    val dailyPrice: Double,
    val totalCost: Double,
)

data class MonthKey(val year: Int, val monthZeroBased: Int) {
    fun previous(): MonthKey = if (monthZeroBased == 0) MonthKey(year - 1, 11) else MonthKey(year, monthZeroBased - 1)
    fun next(): MonthKey = if (monthZeroBased == 11) MonthKey(year + 1, 0) else MonthKey(year, monthZeroBased + 1)
}

object ArendaUtils {
    private const val MILLIS_PER_DAY = 86_400_000L

    private val tajikMonths = arrayOf(
        "Январ", "Феврал", "Март", "Апрел", "Май", "Июн",
        "Июл", "Август", "Сентябр", "Октябр", "Ноябр", "Декабр",
    )

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        return epochDayFromYmd(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
    }

    fun epochDayFromYmd(year: Int, monthZeroBased: Int, dayOfMonth: Int): Long {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, monthZeroBased, dayOfMonth, 12, 0, 0)
        }
        return cal.timeInMillis / MILLIS_PER_DAY
    }

    fun ymdFromEpochDay(epochDay: Long): Triple<Int, Int, Int> {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = epochDay * MILLIS_PER_DAY + (MILLIS_PER_DAY / 2)
        }
        return Triple(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
    }

    fun currentMonthKey(): MonthKey {
        val cal = Calendar.getInstance()
        return MonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
    }

    fun formatMonthTitle(key: MonthKey): String {
        val name = tajikMonths.getOrElse(key.monthZeroBased) { "" }
        return "$name ${key.year}"
    }

    fun isEpochDayInMonth(epochDay: Long, key: MonthKey): Boolean {
        val (y, m, _) = ymdFromEpochDay(epochDay)
        return y == key.year && m == key.monthZeroBased
    }

    fun formatEpochDay(epochDay: Long): String {
        val (y, m, d) = ymdFromEpochDay(epochDay)
        return String.format(Locale.US, "%02d.%02d.%04d", d, m + 1, y)
    }

    fun calculateDaysUsed(rentDateEpochDay: Long, returnDateEpochDay: Long = todayEpochDay()): Int {
        val diff = (returnDateEpochDay - rentDateEpochDay).toInt()
        return if (diff <= 0) 1 else diff
    }

    fun calculateCost(daysUsed: Int, dailyPrice: Double, quantity: Int): Double {
        return daysUsed * dailyPrice * quantity
    }

    fun normalizePhone(input: String): String = input.filter { it.isDigit() }

    /** Exact port of C# IsClientMatch supporting last 4 digits, full phone, or client name */
    fun isClientMatch(clientName: String, clientPhone: String, rawQuery: String): Boolean {
        val query = rawQuery.trim()
        if (query.isEmpty()) return false

        val queryDigits = normalizePhone(query)
        val clientDigits = normalizePhone(clientPhone)
        if (queryDigits.isNotEmpty()) {
            if (clientDigits.endsWith(queryDigits) || clientDigits.contains(queryDigits)) {
                return true
            }
        }
        return clientPhone.contains(query, ignoreCase = true) ||
            clientName.contains(query, ignoreCase = true)
    }

    fun parseDecimal(raw: String): Double? {
        val normalized = raw.trim().replace(',', '.').replace(" ", "")
        if (normalized.isEmpty()) return null
        return normalized.toDoubleOrNull()
    }
}

fun formatMoney(amount: Double): String {
    val isWhole = abs(amount - amount.toLong().toDouble()) < 0.005
    return if (isWhole) {
        String.format(Locale.US, "%,d", amount.toLong()).replace(',', ' ')
    } else {
        String.format(Locale.US, "%,.2f", amount).replace(',', ' ')
    }
}
