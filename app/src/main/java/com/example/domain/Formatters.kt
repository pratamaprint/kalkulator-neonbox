package com.example.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {
    private val idLocale = Locale.forLanguageTag("id-ID")
    private val idSymbols = DecimalFormatSymbols(idLocale).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    private val intFormat = DecimalFormat("#,##0", idSymbols)
    private val dec2Format = DecimalFormat("#,##0.##", idSymbols)
    private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", idLocale)
    private val dateOnlyFormat = SimpleDateFormat("dd MMM yyyy", idLocale)
    private val quotePrefixFormat = SimpleDateFormat("yyyyMM", idLocale)

    fun rupiah(value: Long): String {
        val sign = if (value < 0) "-" else ""
        return "${sign}Rp ${intFormat.format(abs(value))}"
    }

    fun rupiahCompact(value: Long): String {
        val absVal = abs(value)
        val sign = if (value < 0) "-" else ""
        return when {
            absVal >= 1_000_000_000L -> "${sign}Rp ${dec2Format.format(absVal / 1_000_000_000.0)} M"
            absVal >= 1_000_000L -> "${sign}Rp ${dec2Format.format(absVal / 1_000_000.0)} jt"
            absVal >= 1_000L -> "${sign}Rp ${dec2Format.format(absVal / 1_000.0)} rb"
            else -> rupiah(value)
        }
    }

    fun number(value: Long): String = intFormat.format(value)

    fun decimal(value: Double): String = dec2Format.format(value)

    fun area(value: Double): String = "${dec2Format.format(value)} m²"

    fun dateTime(timestamp: Long): String = dateTimeFormat.format(Date(timestamp))

    fun dateOnly(timestamp: Long): String = dateOnlyFormat.format(Date(timestamp))

    fun quotePrefixNow(): String = "PP-${quotePrefixFormat.format(Date())}"

    fun parseFlexibleDouble(input: String, default: Double = 0.0): Double {
        val cleaned = input.trim().replace(" ", "").replace(",", ".")
        if (cleaned.isEmpty()) return default
        return cleaned.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: default
    }

    fun parseFlexibleLong(input: String, default: Long = 0L): Long {
        val digitsOnly = input.filter { it.isDigit() }
        if (digitsOnly.isEmpty()) return default
        return digitsOnly.toLongOrNull() ?: default
    }

    fun normalizeWhatsappNumber(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.isEmpty() -> ""
            digits.startsWith("62") -> digits
            digits.startsWith("0") -> "62${digits.substring(1)}"
            digits.startsWith("8") -> "62$digits"
            else -> digits
        }
    }
}
