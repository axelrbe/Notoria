package com.androidapp.noteapp.utils

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val monthMap = mapOf(
    "janvier" to 1,
    "février" to 2, "fevrier" to 2,
    "mars" to 3,
    "avril" to 4,
    "mai" to 5,
    "juin" to 6,
    "juillet" to 7,
    "août" to 8, "aout" to 8,
    "septembre" to 9,
    "octobre" to 10,
    "novembre" to 11,
    "décembre" to 12, "decembre" to 12
)

private val numericDateRegex =
    Regex("""\b(0?[1-9]|[12][0-9]|3[01])[\/\-.](0?[1-9]|1[0-2])(?:[\/\-.](\d{2,4}))?\b""")

private val textDateRegex = Regex(
    """\b(0?[1-9]|[12][0-9]|3[01])\s+(${monthMap.keys.joinToString("|")})(?:\s+(\d{2,4}))?\b""",
    RegexOption.IGNORE_CASE
)

private fun parseYear(
    rawYear: String?,
    currentYear: Int
): Int {
    if (rawYear.isNullOrBlank()) return currentYear

    return when (rawYear.length) {
        2 -> 2000 + rawYear.toInt()
        4 -> rawYear.toInt()
        else -> currentYear
    }
}

fun extractDateFromText(
    text: String,
    now: LocalDate = LocalDate.now()
): LocalDate? {

    val normalizedText = text.lowercase()

    numericDateRegex.find(normalizedText)?.let { match ->
        val day = match.groupValues[1].toInt()
        val month = match.groupValues[2].toInt()
        val year = parseYear(match.groupValues[3], now.year)

        return runCatching {
            LocalDate.of(year, month, day)
        }.getOrNull()
    }

    textDateRegex.find(normalizedText)?.let { match ->
        val day = match.groupValues[1].toInt()
        val monthName = match.groupValues[2]
        val month = monthMap[monthName] ?: return null
        val year = parseYear(match.groupValues[3], now.year)

        return runCatching {
            LocalDate.of(year, month, day)
        }.getOrNull()
    }

    return null
}

val epochMillis: Long = LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun isDateInPast(
    date: LocalDate,
    now: LocalDate = LocalDate.now()
): Boolean {
    return date.isBefore(now)
}

fun getDateFormatted(
    timestamp: Long
): String {
    val date = Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()

    return date.format(
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
    )
}
