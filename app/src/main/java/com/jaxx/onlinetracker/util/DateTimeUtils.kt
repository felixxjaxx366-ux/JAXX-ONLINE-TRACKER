package com.jaxx.onlinetracker.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateTimeUtils {

    private val ptLocale: Locale = Locale.Builder()
        .setLanguage("pt")
        .setRegion("PT")
        .build()

    fun formatDateTime(millis: Long): String =
        SimpleDateFormat("dd/MM/yyyy · HH:mm", ptLocale).format(Date(millis))

    fun formatTime(millis: Long): String =
        SimpleDateFormat("HH:mm", ptLocale).format(Date(millis))

    fun formatDateHeader(millis: Long): String =
        SimpleDateFormat("EEEE, dd 'de' MMMM 'de' yyyy", ptLocale).format(Date(millis))

    fun formatDayKey(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

    fun formatShortDayLabel(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return SimpleDateFormat("EEE", ptLocale).format(cal.time).replace(".", "")
    }

    fun startOfDaysAgo(daysAgo: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -daysAgo)
        }
        return cal.timeInMillis
    }

    fun dayKeyDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return formatDayKey(cal.timeInMillis)
    }
}
