package com.example.receiptgeneration2.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import com.example.receiptgeneration2.data.ReceiptEntity

object PdfGenerator {

    fun generateReceiptPdf(
        context: Context,
        receipt: ReceiptEntity
    ): Uri {

        val pdfDocument = PdfDocument()

        val pageWidth = 595
        val pageHeight = 842

        val pageInfo =
            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()

        val page = pdfDocument.startPage(pageInfo)

        val canvas = page.canvas

        // Paints
        val titlePaint = Paint().apply {
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val headingPaint = Paint().apply {
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val normalPaint = Paint().apply {
            textSize = 14f
            textAlign = Paint.Align.LEFT
        }

        val boldPaint = Paint().apply {
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }

        var y = 80f

        fun drawLeft(text: String, space: Float = 25f) {
            canvas.drawText(text, 40f, y, normalPaint)
            y += space
        }

        fun drawBoldLeft(text: String, space: Float = 25f) {
            canvas.drawText(text, 40f, y, boldPaint)
            y += space
        }

        val formattedNumber =
            "SVK/2026/${String.format("%03d", receipt.id)}"

        val isReceipt = receipt.voucherType == "RECEIPT"

        // TRUST NAME
        canvas.drawText(
            "SRI VELAYATT KALARI KUDUMBA CHARITABLE TRUST",
            pageWidth / 2f,
            y,
            titlePaint
        )

        y += 25f

        canvas.drawText(
            "Pallikara, Nannammukk P.O.",
            pageWidth / 2f,
            y,
            normalPaint.apply { textAlign = Paint.Align.CENTER }
        )

        y += 20f

        canvas.drawText(
            "Malappuram Dist, Kerala - 679575",
            pageWidth / 2f,
            y,
            normalPaint
        )

        y += 30f

        // VOUCHER TYPE TITLE
        canvas.drawText(
            if (isReceipt) "RECEIPT VOUCHER" else "PAYMENT VOUCHER",
            pageWidth / 2f,
            y,
            headingPaint
        )

        y += 40f

        normalPaint.textAlign = Paint.Align.LEFT

        // Voucher Info
        drawLeft("Voucher No: $formattedNumber")

        drawLeft("Date: ${receipt.amountPaidDate}")

        drawLeft(
            if (isReceipt)
                "Received From: ${receipt.name}"
            else
                "Paid To: ${receipt.name}"
        )

        y += 10f

        canvas.drawLine(40f, y, pageWidth - 40f, y, normalPaint)

        y += 25f

        // Table Header
        canvas.drawText("SL", 40f, y, boldPaint)
        canvas.drawText(
            if (isReceipt) "Particulars" else "Category",
            80f,
            y,
            boldPaint
        )
        canvas.drawText("Period", 300f, y, boldPaint)
        canvas.drawText("Amount", 450f, y, boldPaint)

        y += 15f

        canvas.drawLine(40f, y, pageWidth - 40f, y, normalPaint)

        y += 25f

        // Table Row
        canvas.drawText("1", 40f, y, normalPaint)

        canvas.drawText(receipt.particulars, 80f, y, normalPaint)

        canvas.drawText(receipt.period, 300f, y, normalPaint)

        canvas.drawText("₹${receipt.amountPaid}", 450f, y, normalPaint)

        y += 25f

        canvas.drawLine(40f, y, pageWidth - 40f, y, normalPaint)

        y += 40f

        // Total Section
        drawBoldLeft(
            if (isReceipt)
                "Total Amount Received: ₹${receipt.amountPaid}"
            else
                "Total Amount Paid: ₹${receipt.amountPaid}"
        )

        drawBoldLeft("Date: ${receipt.amountPaidDate}")

        y += 60f

        // Signature Row
        canvas.drawText("Sd/- Chairman", 60f, y, boldPaint)

        canvas.drawText(
            "Sd/- Secretary",
            pageWidth / 2f - 60f,
            y,
            boldPaint
        )

        canvas.drawText(
            "Sd/- Treasurer",
            pageWidth - 180f,
            y,
            boldPaint
        )

        pdfDocument.finishPage(page)

        // Save PDF
        val contentValues = ContentValues().apply {

            put(
                MediaStore.MediaColumns.DISPLAY_NAME,
                "${receipt.voucherType}_$formattedNumber.pdf"
            )

            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")

            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS
            )
        }

        val resolver = context.contentResolver

        val uri = resolver.insert(
            MediaStore.Files.getContentUri("external"),
            contentValues
        )!!

        resolver.openOutputStream(uri).use {

            pdfDocument.writeTo(it!!)
        }

        pdfDocument.close()

        return uri
    }

    fun sharePdf(context: Context, uri: Uri) {

        val intent = Intent(Intent.ACTION_SEND).apply {

            type = "application/pdf"

            putExtra(Intent.EXTRA_STREAM, uri)

            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(
            Intent.createChooser(intent, "Share Voucher")
        )
    }
}


//package com.example.receiptgeneration2.utils
//
//import android.content.ContentValues
//import android.content.Context
//import android.content.Intent
//import android.graphics.Paint
//import android.graphics.Typeface
//import android.graphics.pdf.PdfDocument
//import android.net.Uri
//import android.os.Environment
//import android.provider.MediaStore
//import com.example.receiptgeneration2.data.ReceiptEntity
//
//object PdfGenerator {
//
//    fun generateReceiptPdf(
//        context: Context,
//        receipt: ReceiptEntity
//    ): Uri {
//
//        val pdfDocument = PdfDocument()
//        val pageWidth = 595
//        val pageHeight = 842
//
//        val pageInfo =
//            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
//        val page = pdfDocument.startPage(pageInfo)
//        val canvas = page.canvas
//
//        val titlePaint = Paint().apply {
//            textSize = 18f
//            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
//            textAlign = Paint.Align.CENTER
//        }
//
//        val normalPaint = Paint().apply {
//            textSize = 14f
//            textAlign = Paint.Align.LEFT
//        }
//
//        val boldPaint = Paint().apply {
//            textSize = 14f
//            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
//            textAlign = Paint.Align.LEFT
//        }
//
//        var y = 80f
//
//        fun drawLeft(text: String, space: Float = 25f) {
//            canvas.drawText(text, 40f, y, normalPaint)
//            y += space
//        }
//
//        fun drawBoldLeft(text: String, space: Float = 25f) {
//            canvas.drawText(text, 40f, y, boldPaint)
//            y += space
//        }
//
//        // 🔷 CENTERED HEADER
//        canvas.drawText(
//            "SRI VELAYATT KALARI KUDUMBA CHARITABLE TRUST",
//            pageWidth / 2f,
//            y,
//            titlePaint
//        )
//        y += 25f
//
//        canvas.drawText(
//            "Pallikara, Nannammukk P.O.",
//            pageWidth / 2f,
//            y,
//            normalPaint.apply { textAlign = Paint.Align.CENTER }
//        )
//        y += 20f
//
//        canvas.drawText(
//            "Malappuram Dist, Kerala - 679575",
//            pageWidth / 2f,
//            y,
//            normalPaint
//        )
//        y += 40f
//
//        normalPaint.textAlign = Paint.Align.LEFT
//
//        // 🔷 Receipt Info
//        val formattedNumber =
//            "SVK/2026/${String.format("%03d", receipt.id)}"
//
//        drawLeft("Receipt No: $formattedNumber")
//        drawLeft("Date: ${receipt.paymentDate}")
//        drawLeft("Name: ${receipt.name}")
//
//        y += 20f
//
//        canvas.drawLine(40f, y, pageWidth - 40f, y, normalPaint)
//        y += 20f
//
//        // 🔷 Table Header
//        canvas.drawText("SL", 40f, y, boldPaint)
//        canvas.drawText("Particulars", 80f, y, boldPaint)
//        canvas.drawText("Period", 300f, y, boldPaint)
//        canvas.drawText("Amount", 450f, y, boldPaint)
//
//        y += 15f
//        canvas.drawLine(40f, y, pageWidth - 40f, y, normalPaint)
//        y += 25f
//
//        // 🔷 Table Row
//        canvas.drawText("1", 40f, y, normalPaint)
//        canvas.drawText(receipt.particulars, 80f, y, normalPaint)
//        canvas.drawText(receipt.period, 300f, y, normalPaint)
//        canvas.drawText("₹${receipt.amount}", 450f, y, normalPaint)
//
//        y += 25f
//        canvas.drawLine(40f, y, pageWidth - 40f, y, normalPaint)
//
//        y += 40f
//
//        // 🔷 Financial Section
//        drawBoldLeft("Monthly Installment: ₹${receipt.amount}")
//        drawBoldLeft("Dividend: ₹${receipt.dividend}")
//        drawBoldLeft("Previous Balance: ₹${receipt.previousBalance}")
//
//        y += 10f
//
//        drawBoldLeft("Amount Paid: ₹${receipt.amountPaid}")
//        drawBoldLeft("Amount Paid On: ${receipt.amountPaidDate}")
//
//        y += 60f
//
//        // 🔷 Signatures (Single Row Perfectly Spaced)
//        canvas.drawText("Sd/- Chairman", 60f, y, boldPaint)
//        canvas.drawText("Sd/- Secretary", pageWidth / 2f - 60f, y, boldPaint)
//        canvas.drawText("Sd/- Treasurer", pageWidth - 180f, y, boldPaint)
//
//        pdfDocument.finishPage(page)
//
//        // 🔥 Save to Downloads Folder
//        val contentValues = ContentValues().apply {
//            put(
//                MediaStore.MediaColumns.DISPLAY_NAME,
//                "Receipt_$formattedNumber.pdf"
//            )
//            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
//            put(
//                MediaStore.MediaColumns.RELATIVE_PATH,
//                Environment.DIRECTORY_DOWNLOADS
//            )
//        }
//
//        val resolver = context.contentResolver
//        val uri = resolver.insert(
//            MediaStore.Files.getContentUri("external"),
//            contentValues
//        )!!
//
//        resolver.openOutputStream(uri).use { outputStream ->
//            pdfDocument.writeTo(outputStream!!)
//        }
//
//        pdfDocument.close()
//
//        return uri
//    }
//
//    fun sharePdf(context: Context, uri: Uri) {
//
//        val intent = Intent(Intent.ACTION_SEND).apply {
//            type = "application/pdf"
//            putExtra(Intent.EXTRA_STREAM, uri)
//            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
//        }
//
//        context.startActivity(
//            Intent.createChooser(intent, "Share Receipt")
//        )
//    }
//}
