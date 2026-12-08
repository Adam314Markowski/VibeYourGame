package com.byd.workout.ui.exercise

import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

fun fullDayName(dayIndex: Int, locale: Locale = Locale.getDefault()): String =
    DayOfWeek.of(dayIndex.coerceIn(0, 6) + 1)
        .getDisplayName(TextStyle.FULL, locale)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
