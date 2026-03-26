package com.spendnote.ui.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

enum class Period { DAY, WEEK, MONTH }

fun LocalDate.toStartMillis(): Long =
    atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun LocalDate.toEndMillis(): Long =
    atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

fun getStartOfPeriod(date: LocalDate, period: Period): LocalDate = when (period) {
    Period.DAY -> date
    Period.WEEK -> date.with(java.time.DayOfWeek.MONDAY)
    Period.MONTH -> date.with(TemporalAdjusters.firstDayOfMonth())
}

fun getEndOfPeriod(date: LocalDate, period: Period): LocalDate = when (period) {
    Period.DAY -> date
    Period.WEEK -> date.with(java.time.DayOfWeek.SUNDAY)
    Period.MONTH -> date.with(TemporalAdjusters.lastDayOfMonth())
}

fun formatPeriodLabel(date: LocalDate, period: Period): String = when (period) {
    Period.DAY -> date.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
    Period.WEEK -> {
        val start = getStartOfPeriod(date, period)
        val end = getEndOfPeriod(date, period)
        "${start.format(DateTimeFormatter.ofPattern("dd MMM"))} - ${end.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))}"
    }
    Period.MONTH -> date.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
}

fun Long.formatDate(): String =
    toLocalDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))

fun Long.formatShortDate(): String =
    toLocalDate().format(DateTimeFormatter.ofPattern("dd MMM"))
