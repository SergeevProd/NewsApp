package com.sergeev.news.presentation.screens.settings

import androidx.compose.runtime.Composable
import com.sergeev.news.domain.entity.Interval
import com.sergeev.news.domain.entity.Language

@Composable
fun Language.toReadableFormat(): String {
    return when(this) {
        Language.ENGLISH -> "English"
        Language.RUSSIAN -> "Русский"
        Language.FRENCH -> "Français"
        Language.GERMAN -> "Deutsch"
    }
}
@Composable
fun Interval.toReadableFormat(): String {
    return when(this) {
        Interval.MIN_15 -> "15 minutes"
        Interval.MIN_30 -> "30 minutes"
        Interval.HOUR_1 -> "1 hour"
        Interval.HOUR_2 -> "2 hours"
        Interval.HOUR_4 -> "4 hours"
        Interval.HOUR_8 -> "8 hours"
        Interval.HOUR_24 -> "24 hours"
    }
}