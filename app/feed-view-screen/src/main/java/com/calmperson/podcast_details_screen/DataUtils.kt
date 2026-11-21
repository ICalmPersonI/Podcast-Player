package com.calmperson.podcast_details_screen

import android.icu.text.SimpleDateFormat
import android.icu.util.TimeZone
import java.util.Date
import java.util.Locale
import kotlin.time.Duration

internal object DataUtils {
    fun formatTimestamp(
        duration: Duration,
        locale: Locale,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        return SimpleDateFormat("dd MMM yyyy", locale).apply {
            this.timeZone = timeZone
        }.format(Date(duration.inWholeMilliseconds))
    }
}