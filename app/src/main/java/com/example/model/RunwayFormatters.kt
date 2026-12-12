package com.example.model

import java.util.Locale
import kotlin.math.abs

object RunwayFormatters {

    fun formatCompactCurrency(amount: Double, showPositiveSign: Boolean = false): String {
        val sign = when {
            amount < -0.5 -> "-"
            showPositiveSign && amount > 0.5 -> "+"
            else -> ""
        }
        val absVal = abs(amount)
        return when {
            absVal >= 1_000_000.0 -> String.format(Locale.US, "%s$%.2fM", sign, absVal / 1_000_000.0)
            absVal >= 10_000.0 -> String.format(Locale.US, "%s$%.0fK", sign, absVal / 1_000.0)
            absVal >= 1_000.0 -> String.format(Locale.US, "%s$%.1fK", sign, absVal / 1_000.0)
            else -> String.format(Locale.US, "%s$%.0f", sign, absVal)
        }
    }

    fun formatWholeCurrency(amount: Double): String {
        val sign = if (amount < -0.5) "-" else ""
        val absVal = abs(amount)
        return String.format(Locale.US, "%s$%,.0f", sign, absVal)
    }

    fun formatPercent(value: Double, decimals: Int = 1, showPlus: Boolean = false): String {
        val sign = if (showPlus && value > 0.001) "+" else ""
        return String.format(Locale.US, "%s%.${decimals}f%%", sign, value)
    }

    fun formatMonths(months: Double?): String {
        if (months == null) return "∞"
        return String.format(Locale.US, "%.1f mo", months)
    }

    fun formatMultiple(value: Double?): String {
        if (value == null) return "N/A"
        return String.format(Locale.US, "%.1fx", value)
    }
}
