package com.project.ui.home

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {
    private val brazilLocale: Locale = Locale.forLanguageTag("pt-BR")

    fun formatMillisToDateString(millis: Long): String {
        val format = SimpleDateFormat("dd/MM/yyyy", brazilLocale).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return format.format(Date(millis))
    }

    fun parseDateStringToMillis(dateStr: String): Long? {
        val format = SimpleDateFormat("dd/MM/yyyy", brazilLocale).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }
        return try {
            format.parse(dateStr)?.time
        } catch (e: Exception) {
            null
        }
    }

    fun calculateAge(birthDateMillis: Long): Int {
        val utc = TimeZone.getTimeZone("UTC")
        val dob = Calendar.getInstance(utc, brazilLocale).apply { timeInMillis = birthDateMillis }
        val today = Calendar.getInstance(utc, brazilLocale)

        var age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
        if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) {
            age--
        }
        return if (age < 0) 0 else age
    }
}
