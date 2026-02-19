package com.example.receiptgeneration2.utils


import java.text.SimpleDateFormat
import java.util.*

object ReceiptUtils {

    fun generateReceiptNumber(): String {
        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val date = dateFormat.format(Date())
        val random = (100..999).random()
        return "RCPT-$date-$random"
    }

    fun getCurrentDate(): String {
        val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return format.format(Date())
    }
}
