@file:Suppress("PackageName")

package com.example.KSHLatio.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateHelper {

    fun getCurrentDate(): String {
        return SimpleDateFormat("EEE, dd MMM yyyy", Locale("id", "ID")).format(Date())
    }

    fun getCurrentTime(): String {
        return SimpleDateFormat("HH.mm 'WIB'", Locale("id", "ID")).format(Date())
    }
}