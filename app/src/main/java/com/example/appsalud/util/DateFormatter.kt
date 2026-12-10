package com.example.appsalud.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("es", "MX"))

    fun format(timestamp: Long): String = formatter.format(Date(timestamp))
}
