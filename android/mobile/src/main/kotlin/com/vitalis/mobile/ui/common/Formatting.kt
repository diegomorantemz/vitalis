package com.vitalis.mobile.ui.common

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val spanish = Locale.forLanguageTag("es-MX")

private val dateTimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", spanish).withZone(ZoneId.systemDefault())

private val timeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("HH:mm:ss", spanish).withZone(ZoneId.systemDefault())

fun formatDateTime(isoInstant: String): String =
    runCatching { dateTimeFormatter.format(Instant.parse(isoInstant)) }.getOrDefault(isoInstant)

fun formatTime(isoInstant: String): String =
    runCatching { timeFormatter.format(Instant.parse(isoInstant)) }.getOrDefault(isoInstant)

fun durationBetween(startIso: String, endIso: String?): String {
    val start = runCatching { Instant.parse(startIso) }.getOrNull() ?: return "-"
    val end = endIso?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return "En curso"
    val seconds = (end.epochSecond - start.epochSecond).coerceAtLeast(0)
    return "%d:%02d min".format(seconds / 60, seconds % 60)
}
