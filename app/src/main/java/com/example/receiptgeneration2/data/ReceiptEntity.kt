package com.example.receiptgeneration2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "receipts")
data class ReceiptEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val voucherType: String, // "RECEIPT" or "PAYMENT"

    val name: String, // donor or payee

    val category: String, // donation, rent, salary, charity, etc

    val particulars: String,

    val period: String,

    val amountPaid: Double,

    val amountPaidDate: String,

    val paymentDate: String,

    val createdAt: Long = System.currentTimeMillis()
)

