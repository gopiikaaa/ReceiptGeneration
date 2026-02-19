package com.example.receiptgeneration2.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.receiptgeneration2.data.ReceiptEntity
import com.example.receiptgeneration2.utils.PdfGenerator
import com.example.receiptgeneration2.viewmodel.ReceiptViewModel

@Composable
fun ReceiptPreviewScreen(
    receiptId: Int,
    viewModel: ReceiptViewModel
) {

    var receipt by remember { mutableStateOf<ReceiptEntity?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val context = LocalContext.current

    LaunchedEffect(receiptId) {
        receipt = viewModel.getReceiptById(receiptId)
        isLoading = false
    }

    when {

        isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        receipt == null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Voucher not found")
            }
        }

        else -> {

            val data = receipt!!

            val formattedNumber =
                "SVK/2026/${String.format("%03d", data.id)}"

            val isReceipt = data.voucherType == "RECEIPT"

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                item {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, Color.Black)
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            // TRUST NAME
                            Text(
                                text = "SRI VELAYATT KALARI KUDUMBA CHARITABLE TRUST",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Pallikara, Nannammukk P.O.",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Malappuram Dist, Kerala - 679575",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // VOUCHER TYPE TITLE
                            Text(
                                text = if (isReceipt)
                                    "RECEIPT VOUCHER"
                                else
                                    "PAYMENT VOUCHER",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Divider()

                            Spacer(modifier = Modifier.height(10.dp))

                            // Voucher Info
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Voucher No: $formattedNumber")
                                Text("Date: ${data.amountPaidDate}")
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // RECEIVED FROM / PAID TO
                            Text(
                                text =
                                    if (isReceipt)
                                        "Received From: ${data.name}"
                                    else
                                        "Paid To: ${data.name}"
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Divider()

                            Spacer(modifier = Modifier.height(10.dp))

                            // Table Header
                            Row(modifier = Modifier.fillMaxWidth()) {

                                Text("SL No", modifier = Modifier.weight(1f))

                                Text(
                                    if (isReceipt)
                                        "Particulars"
                                    else
                                        "Category",
                                    modifier = Modifier.weight(2f)
                                )

                                Text(
                                    "Period",
                                    modifier = Modifier.weight(2f)
                                )

                                Text(
                                    "Amount",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Divider()

                            Spacer(modifier = Modifier.height(8.dp))

                            // Table Row
                            Row(modifier = Modifier.fillMaxWidth()) {

                                Text("1", modifier = Modifier.weight(1f))

                                Text(
                                    data.particulars,
                                    modifier = Modifier.weight(2f)
                                )

                                Text(
                                    data.period,
                                    modifier = Modifier.weight(2f)
                                )

                                Text(
                                    "₹${data.amountPaid}",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Divider()

                            Spacer(modifier = Modifier.height(10.dp))

                            // Total Section
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.End
                            ) {

                                Text(
                                    text =
                                        if (isReceipt)
                                            "Total Amount Received: ₹${data.amountPaid}"
                                        else
                                            "Total Amount Paid: ₹${data.amountPaid}",
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text("Date: ${data.amountPaidDate}")
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Divider()

                            Spacer(modifier = Modifier.height(24.dp))

                            // Signature Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {

                                Text("Sd/- Chairman")

                                Text("Sd/- Secretary")

                                Text("Sd/- Treasurer")
                            }

                            Spacer(modifier = Modifier.height(30.dp))

                            // PDF Button
                            Button(
                                onClick = {

                                    val uri =
                                        PdfGenerator.generateReceiptPdf(
                                            context,
                                            data
                                        )

                                    PdfGenerator.sharePdf(
                                        context,
                                        uri
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Generate & Share PDF")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}




//package com.example.receiptgeneration2.ui.screens
//
//import androidx.compose.foundation.BorderStroke
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import com.example.receiptgeneration2.data.ReceiptEntity
//import com.example.receiptgeneration2.utils.PdfGenerator
//import com.example.receiptgeneration2.viewmodel.ReceiptViewModel
//
//@Composable
//fun ReceiptPreviewScreen(
//    receiptId: Int,
//    viewModel: ReceiptViewModel
//) {
//
//    var receipt by remember { mutableStateOf<ReceiptEntity?>(null) }
//    var isLoading by remember { mutableStateOf(true) }
//
//    val context = LocalContext.current
//
//    LaunchedEffect(receiptId) {
//        receipt = viewModel.getReceiptById(receiptId)
//        isLoading = false
//    }
//
//    when {
//        isLoading -> {
//            Box(
//                modifier = Modifier.fillMaxSize(),
//                contentAlignment = Alignment.Center
//            ) {
//                CircularProgressIndicator()
//            }
//        }
//
//        receipt == null -> {
//            Box(
//                modifier = Modifier.fillMaxSize(),
//                contentAlignment = Alignment.Center
//            ) {
//                Text("Receipt not found")
//            }
//        }
//
//        else -> {
//
//            val data = receipt!!
//            val formattedNumber =
//                "SVK/2026/${String.format("%03d", data.id)}"
//
//            LazyColumn(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .padding(16.dp)
//            ) {
//
//                item {
//
//                    Card(
//                        modifier = Modifier.fillMaxWidth(),
//                        border = BorderStroke(1.dp, Color.Black)
//                    ) {
//
//                        Column(modifier = Modifier.padding(16.dp)) {
//
//                            // 🔷 TRUST HEADER (CENTERED)
//                            Text(
//                                text = "SRI VELAYATT KALARI KUDUMBA CHARITABLE TRUST",
//                                style = MaterialTheme.typography.titleMedium,
//                                fontWeight = FontWeight.Bold,
//                                modifier = Modifier.fillMaxWidth(),
//                                textAlign = TextAlign.Center
//                            )
//
//                            Spacer(modifier = Modifier.height(4.dp))
//
//                            Text(
//                                text = "Pallikara, Nannammukk P.O.",
//                                modifier = Modifier.fillMaxWidth(),
//                                textAlign = TextAlign.Center
//                            )
//
//                            Text(
//                                text = "Malappuram Dist, Kerala - 679575",
//                                modifier = Modifier.fillMaxWidth(),
//                                textAlign = TextAlign.Center
//                            )
//
//                            Spacer(modifier = Modifier.height(16.dp))
//                            Divider()
//                            Spacer(modifier = Modifier.height(10.dp))
//
//                            // 🔷 Receipt Info
//                            Row(
//                                modifier = Modifier.fillMaxWidth(),
//                                horizontalArrangement = Arrangement.SpaceBetween
//                            ) {
//                                Text("Receipt No: $formattedNumber")
//                                Text("Date: ${data.paymentDate}")
//                            }
//
//                            Spacer(modifier = Modifier.height(12.dp))
//
//                            Text("Received From: ${data.name}")
//
//                            Spacer(modifier = Modifier.height(16.dp))
//                            Divider()
//                            Spacer(modifier = Modifier.height(10.dp))
//
//                            // 🔷 Table Header
//                            Row(modifier = Modifier.fillMaxWidth()) {
//                                Text("SL No", modifier = Modifier.weight(1f))
//                                Text("Particulars", modifier = Modifier.weight(2f))
//                                Text("Period", modifier = Modifier.weight(2f))
//                                Text("Amount", modifier = Modifier.weight(1f))
//                            }
//
//                            Divider()
//                            Spacer(modifier = Modifier.height(8.dp))
//
//                            // 🔷 Table Row
//                            Row(modifier = Modifier.fillMaxWidth()) {
//                                Text("1", modifier = Modifier.weight(1f))
//                                Text(data.particulars, modifier = Modifier.weight(2f))
//                                Text(data.period, modifier = Modifier.weight(2f))
//                                Text("₹${data.amountPaid}", modifier = Modifier.weight(1f))
//                            }
//
//                            Spacer(modifier = Modifier.height(16.dp))
//                            Divider()
//                            Spacer(modifier = Modifier.height(10.dp))
//
//                            // 🔷 Amount Section (Simple)
//                            Column(
//                                modifier = Modifier.fillMaxWidth(),
//                                horizontalAlignment = Alignment.End
//                            ) {
//
//                                Text(
//                                    text = "Total Amount Paid: ₹${data.amountPaid}",
//                                    fontWeight = FontWeight.Bold
//                                )
//
//                                Spacer(modifier = Modifier.height(6.dp))
//
//                                Text("Amount Paid On: ${data.amountPaidDate}")
//                            }
//
//                            Spacer(modifier = Modifier.height(24.dp))
//                            Divider()
//                            Spacer(modifier = Modifier.height(24.dp))
//
//                            // 🔷 Signatures (Single Row)
//                            Row(
//                                modifier = Modifier.fillMaxWidth(),
//                                horizontalArrangement = Arrangement.SpaceEvenly
//                            ) {
//                                Text("Sd/- Chairman")
//                                Text("Sd/- Secretary")
//                                Text("Sd/- Treasurer")
//                            }
//
//                            Spacer(modifier = Modifier.height(30.dp))
//
//                            // 🔥 Generate PDF Button
//                            Button(
//                                onClick = {
//                                    val uri =
//                                        PdfGenerator.generateReceiptPdf(context, data)
//                                    PdfGenerator.sharePdf(context, uri)
//                                },
//                                modifier = Modifier.fillMaxWidth()
//                            ) {
//                                Text("Generate & Share PDF")
//                            }
//                        }
//                    }
//
//                    Spacer(modifier = Modifier.height(30.dp))
//                }
//            }
//        }
//    }
//}
//
//
//
////package com.example.receiptgeneration2.ui.screens
////
////import androidx.compose.foundation.BorderStroke
////import androidx.compose.foundation.layout.*
////import androidx.compose.foundation.lazy.LazyColumn
////import androidx.compose.material3.*
////import androidx.compose.runtime.*
////import androidx.compose.ui.Alignment
////import androidx.compose.ui.Modifier
////import androidx.compose.ui.graphics.Color
////import androidx.compose.ui.platform.LocalContext
////import androidx.compose.ui.text.font.FontWeight
////import androidx.compose.ui.unit.dp
////import com.example.receiptgeneration2.data.ReceiptEntity
////import com.example.receiptgeneration2.utils.PdfGenerator
////import com.example.receiptgeneration2.viewmodel.ReceiptViewModel
////
////
////@Composable
////fun ReceiptPreviewScreen(
////    receiptId: Int,
////    viewModel: ReceiptViewModel
////) {
////
////    var receipt by remember { mutableStateOf<ReceiptEntity?>(null) }
////    var isLoading by remember { mutableStateOf(true) }
////
////    val context = LocalContext.current
////
////    LaunchedEffect(receiptId) {
////        receipt = viewModel.getReceiptById(receiptId)
////        isLoading = false
////    }
////
////    when {
////        isLoading -> {
////            Box(
////                modifier = Modifier.fillMaxSize(),
////                contentAlignment = Alignment.Center
////            ) {
////                CircularProgressIndicator()
////            }
////        }
////
////        receipt == null -> {
////            Box(
////                modifier = Modifier.fillMaxSize(),
////                contentAlignment = Alignment.Center
////            ) {
////                Text("Receipt not found")
////            }
////        }
////
////        else -> {
////
////            val data = receipt!!
////            val totalSent = data.amount + data.previousBalance
////            val formattedNumber =
////                "SVK/2026/${String.format("%03d", data.id)}"
////
////            LazyColumn(
////                modifier = Modifier
////                    .fillMaxSize()
////                    .padding(16.dp)
////            ) {
////
////                item {
////
////                    Card(
////                        modifier = Modifier.fillMaxWidth(),
////                        border = BorderStroke(1.dp, Color.Black)
////                    ) {
////
////                        Column(modifier = Modifier.padding(16.dp)) {
////
////                            // 🔷 TRUST HEADER
////                            Text(
////                                text = "SRI VELAYATT KALARI KUDUMBA CHARITABLE TRUST",
////                                style = MaterialTheme.typography.titleMedium,
////                                fontWeight = FontWeight.Bold
////                            )
////
////                            Text("Pallikara, Nannammukk P.O.")
////                            Text("Malappuram Dist, Kerala - 679575")
////
////                            Spacer(modifier = Modifier.height(16.dp))
////                            Divider()
////                            Spacer(modifier = Modifier.height(10.dp))
////
////                            // 🔷 Receipt Info
////                            Row(
////                                modifier = Modifier.fillMaxWidth(),
////                                horizontalArrangement = Arrangement.SpaceBetween
////                            ) {
////                                Text("Receipt No: $formattedNumber")
////                                Text("Date: ${data.paymentDate}")
////                            }
////
////                            Spacer(modifier = Modifier.height(12.dp))
////
////                            Text("Name: ${data.name}")
////
////                            Spacer(modifier = Modifier.height(16.dp))
////                            Divider()
////                            Spacer(modifier = Modifier.height(10.dp))
////
////                            // 🔷 Table Header
////                            Row(modifier = Modifier.fillMaxWidth()) {
////                                Text("SL No", modifier = Modifier.weight(1f))
////                                Text("Particulars", modifier = Modifier.weight(2f))
////                                Text("Period", modifier = Modifier.weight(2f))
////                                Text("Amount", modifier = Modifier.weight(1f))
////                            }
////
////                            Divider()
////                            Spacer(modifier = Modifier.height(8.dp))
////
////                            // 🔷 Table Row
////                            Row(modifier = Modifier.fillMaxWidth()) {
////                                Text("1", modifier = Modifier.weight(1f))
////                                Text(data.particulars, modifier = Modifier.weight(2f))
////                                Text(data.period, modifier = Modifier.weight(2f))
////                                Text("₹${data.amount}", modifier = Modifier.weight(1f))
////                            }
////
////                            Spacer(modifier = Modifier.height(16.dp))
////                            Divider()
////                            Spacer(modifier = Modifier.height(10.dp))
////
////                            // 🔷 Amount Section
////                            Column(
////                                modifier = Modifier.fillMaxWidth(),
////                                horizontalAlignment = Alignment.End
////                            ) {
////                                Text("Total: ₹${data.amount}")
////                                Text("Previous Balance: ₹${data.previousBalance}")
////
////                                Spacer(modifier = Modifier.height(6.dp))
////
////                                Text(
////                                    text = "Total Amount Sent On: ₹$totalSent",
////                                    fontWeight = FontWeight.Bold
////                                )
////                            }
////
////                            Spacer(modifier = Modifier.height(24.dp))
////                            Divider()
////                            Spacer(modifier = Modifier.height(24.dp))
////
////                            // 🔷 Signature Section
////                            Row(
////                                modifier = Modifier.fillMaxWidth(),
////                                horizontalArrangement = Arrangement.SpaceBetween
////                            ) {
////
////                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
////                                    Text("Sd/-")
////                                    Text("Chairman")
////                                }
////
////                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
////                                    Text("Sd/-")
////                                    Text("Secretary")
////                                }
////
////                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
////                                    Text("Sd/-")
////                                    Text("Treasurer")
////                                }
////                            }
////
////                            Spacer(modifier = Modifier.height(30.dp))
////
////                            Button(
////                                onClick = {
////                                    val uri = PdfGenerator.generateReceiptPdf(context, data)
////                                    PdfGenerator.sharePdf(context, uri)
////
////                                },
////                                modifier = Modifier.fillMaxWidth()
////                            ) {
////                                Text("Generate & Share PDF")
////                            }
////                        }
////                    }
////
////                    Spacer(modifier = Modifier.height(30.dp))
////                }
////            }
////        }
////    }
////}
////
//////@Composable
//////fun ReceiptPreviewScreen(
//////    receiptId: Int,
//////    viewModel: ReceiptViewModel
//////) {
//////
//////    var receipt by remember { mutableStateOf<ReceiptEntity?>(null) }
//////    val context = LocalContext.current
//////
//////    // Load receipt by ID
//////    LaunchedEffect(receiptId) {
//////        receipt = viewModel.getReceiptById(receiptId)
//////    }
//////
//////    receipt?.let { data ->
//////
//////        val total = data.amount
//////        val totalSent = data.amount + data.previousBalance
//////
//////        LazyColumn(
//////            modifier = Modifier
//////                .fillMaxSize()
//////                .padding(16.dp)
//////        ) {
//////
//////            item {
//////
//////                Card(
//////                    modifier = Modifier.fillMaxWidth(),
//////                    border = BorderStroke(1.dp, Color.Black)
//////                ) {
//////
//////                    Column(modifier = Modifier.padding(16.dp)) {
//////
//////                        // 🔷 TRUST HEADER
//////                        Text(
//////                            text = "SRI VELAYATT KALARI KUDUMBA CHARITABLE TRUST",
//////                            style = MaterialTheme.typography.titleMedium,
//////                            fontWeight = FontWeight.Bold
//////                        )
//////
//////                        Text("Pallikara, Nannammukk P.O.")
//////                        Text("Malappuram Dist, Kerala - 679575")
//////
//////                        Spacer(modifier = Modifier.height(16.dp))
//////                        Divider(color = Color.Black)
//////                        Spacer(modifier = Modifier.height(10.dp))
//////
//////                        // 🔷 Receipt Info
//////                        Row(
//////                            modifier = Modifier.fillMaxWidth(),
//////                            horizontalArrangement = Arrangement.SpaceBetween
//////                        ) {
//////                            val formattedNumber =
//////                                "SVK/2026/${String.format("%03d", data.id)}"
//////
//////                            Text("Receipt No: $formattedNumber")
//////
//////                            Text("Date: ${data.paymentDate}")
//////                        }
//////
//////                        Spacer(modifier = Modifier.height(12.dp))
//////
//////                        // 🔷 Name
//////                        Text("Name: ${data.name}")
//////
//////                        Spacer(modifier = Modifier.height(16.dp))
//////                        Divider(color = Color.Black)
//////                        Spacer(modifier = Modifier.height(10.dp))
//////
//////                        // 🔷 Table Header
//////                        Row(modifier = Modifier.fillMaxWidth()) {
//////                            Text("SL No", modifier = Modifier.weight(1f))
//////                            Text("Particulars", modifier = Modifier.weight(2f))
//////                            Text("Period", modifier = Modifier.weight(2f))
//////                            Text("Amount", modifier = Modifier.weight(1f))
//////                        }
//////
//////                        Divider(color = Color.Black)
//////                        Spacer(modifier = Modifier.height(8.dp))
//////
//////                        // 🔷 Table Row
//////                        Row(modifier = Modifier.fillMaxWidth()) {
//////                            Text("1", modifier = Modifier.weight(1f))
//////                            Text(data.particulars, modifier = Modifier.weight(2f))
//////                            Text(data.period, modifier = Modifier.weight(2f))
//////                            Text("₹${data.amount}", modifier = Modifier.weight(1f))
//////                        }
//////
//////                        Spacer(modifier = Modifier.height(16.dp))
//////                        Divider(color = Color.Black)
//////                        Spacer(modifier = Modifier.height(10.dp))
//////
//////                        // 🔷 Amount Section
//////                        Column(
//////                            modifier = Modifier.fillMaxWidth(),
//////                            horizontalAlignment = Alignment.End
//////                        ) {
//////                            Text("Total: ₹${data.amount}")
//////                            Text("Previous Balance: ₹${data.previousBalance}")
//////
//////                            Spacer(modifier = Modifier.height(6.dp))
//////
//////                            Text(
//////                                text = "Total Amount Sent On: ₹$totalSent",
//////                                fontWeight = FontWeight.Bold
//////                            )
//////                        }
//////
//////                        Spacer(modifier = Modifier.height(24.dp))
//////                        Divider(color = Color.Black)
//////                        Spacer(modifier = Modifier.height(24.dp))
//////
//////                        // 🔷 Signature Section
//////                        Row(
//////                            modifier = Modifier.fillMaxWidth(),
//////                            horizontalArrangement = Arrangement.SpaceBetween
//////                        ) {
//////
//////                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//////                                Text("Sd/-")
//////                                Text("Chairman")
//////                            }
//////
//////                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//////                                Text("Sd/-")
//////                                Text("Secretary")
//////                            }
//////
//////                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//////                                Text("Sd/-")
//////                                Text("Treasurer")
//////                            }
//////                        }
//////
//////                        Spacer(modifier = Modifier.height(30.dp))
//////
//////                        // 🔥 Generate PDF Button
//////                        Button(
//////                            onClick = {
//////                                val file = PdfGenerator.generateReceiptPdf(context, data)
//////                                PdfGenerator.sharePdf(context, file)
//////                            },
//////                            modifier = Modifier.fillMaxWidth()
//////                        ) {
//////                            Text("Generate & Share PDF")
//////                        }
//////                    }
//////                }
//////
//////                Spacer(modifier = Modifier.height(30.dp))
//////            }
//////        }
//////    } ?: run {
//////        // If receipt not found
//////        Box(
//////            modifier = Modifier.fillMaxSize(),
//////            contentAlignment = Alignment.Center
//////        ) {
//////            Text("Receipt not found")
//////        }
//////    }
//////}
//////
////
////
////
////
////
//////package com.example.receiptgeneration2.ui.screens
//////
//////import androidx.compose.foundation.BorderStroke
//////import androidx.compose.foundation.layout.*
//////import androidx.compose.foundation.lazy.LazyColumn
//////import androidx.compose.material3.*
//////import androidx.compose.runtime.*
//////import androidx.compose.ui.Alignment
//////import androidx.compose.ui.Modifier
//////import androidx.compose.ui.graphics.Color
//////import androidx.compose.ui.platform.LocalContext
//////import androidx.compose.ui.text.font.FontWeight
//////import androidx.compose.ui.unit.dp
//////import com.example.receiptgeneration2.data.ReceiptEntity
//////import com.example.receiptgeneration2.utils.PdfGenerator
//////import com.example.receiptgeneration2.viewmodel.ReceiptViewModel
//////
//////@Composable
//////fun ReceiptPreviewScreen(
//////    receiptNo: String,
//////    viewModel: ReceiptViewModel
//////) {
//////
//////    var receipt by remember { mutableStateOf<ReceiptEntity?>(null) }
//////    val context = LocalContext.current
//////
//////    LaunchedEffect(Unit) {
//////        receipt = viewModel.getReceiptByNumber(receiptNo)
//////    }
//////
//////    receipt?.let { data ->
//////
//////        val total = data.amount
//////        val totalSent = data.amount + data.previousBalance
//////
//////        LazyColumn(
//////            modifier = Modifier
//////                .fillMaxSize()
//////                .padding(16.dp)
//////        ) {
//////
//////            item {
//////
//////                Card(
//////                    modifier = Modifier.fillMaxWidth(),
//////                    border = BorderStroke(1.dp, Color.Black)
//////                ) {
//////
//////                    Column(modifier = Modifier.padding(16.dp)) {
//////
//////                        // 🔷 TRUST HEADER
//////                        Text(
//////                            text = "SRI VELAYATT KALARI KUDUMBA CHARITABLE TRUST",
//////                            style = MaterialTheme.typography.titleMedium,
//////                            fontWeight = FontWeight.Bold
//////                        )
//////
//////                        Text("Pallikara, Nannammukk P.O.")
//////                        Text("Malappuram Dist, Kerala - 679575")
//////
//////                        Spacer(modifier = Modifier.height(16.dp))
//////                        Divider(color = Color.Black)
//////                        Spacer(modifier = Modifier.height(10.dp))
//////
//////                        // 🔷 Receipt Info
//////                        Row(
//////                            modifier = Modifier.fillMaxWidth(),
//////                            horizontalArrangement = Arrangement.SpaceBetween
//////                        ) {
//////                            Text("Receipt No: ${data.receiptNo}")
//////                            Text("Date: ${data.paymentDate}")
//////                        }
//////
//////                        Spacer(modifier = Modifier.height(12.dp))
//////
//////                        // 🔷 Name
//////                        Text("Name: ${data.name}")
//////
//////                        Spacer(modifier = Modifier.height(16.dp))
//////                        Divider(color = Color.Black)
//////                        Spacer(modifier = Modifier.height(10.dp))
//////
//////                        // 🔷 Table Header
//////                        Row(modifier = Modifier.fillMaxWidth()) {
//////                            Text("SL No", modifier = Modifier.weight(1f))
//////                            Text("Particulars", modifier = Modifier.weight(2f))
//////                            Text("Period", modifier = Modifier.weight(2f))
//////                            Text("Amount", modifier = Modifier.weight(1f))
//////                        }
//////
//////                        Divider(color = Color.Black)
//////                        Spacer(modifier = Modifier.height(8.dp))
//////
//////                        // 🔷 Table Row
//////                        Row(modifier = Modifier.fillMaxWidth()) {
//////                            Text("1", modifier = Modifier.weight(1f))
//////                            Text(data.particulars, modifier = Modifier.weight(2f))
//////                            Text(data.period, modifier = Modifier.weight(2f))
//////                            Text("₹${data.amount}", modifier = Modifier.weight(1f))
//////                        }
//////
//////                        Spacer(modifier = Modifier.height(16.dp))
//////                        Divider(color = Color.Black)
//////                        Spacer(modifier = Modifier.height(10.dp))
//////
//////                        // 🔷 Amount Section
//////                        Column(
//////                            modifier = Modifier.fillMaxWidth(),
//////                            horizontalAlignment = Alignment.End
//////                        ) {
//////                            Text("Total: ₹${data.amount}")
//////                            Text("Previous Balance: ₹${data.previousBalance}")
//////
//////                            Spacer(modifier = Modifier.height(6.dp))
//////
//////                            Text(
//////                                text = "Total Amount Sent On: ₹$totalSent",
//////                                fontWeight = FontWeight.Bold
//////                            )
//////                        }
//////
//////                        Spacer(modifier = Modifier.height(24.dp))
//////                        Divider(color = Color.Black)
//////                        Spacer(modifier = Modifier.height(24.dp))
//////
//////                        // 🔷 Signature Section
//////                        Row(
//////                            modifier = Modifier.fillMaxWidth(),
//////                            horizontalArrangement = Arrangement.SpaceBetween
//////                        ) {
//////
//////                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//////                                Text("Sd/-")
//////                                Text("Chairman")
//////                            }
//////
//////                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//////                                Text("Sd/-")
//////                                Text("Secretary")
//////                            }
//////
//////                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//////                                Text("Sd/-")
//////                                Text("Treasurer")
//////                            }
//////                        }
//////
//////                        Spacer(modifier = Modifier.height(30.dp))
//////
//////                        // 🔥 Generate PDF Button
//////                        Button(
//////                            onClick = {
//////                                val file = PdfGenerator.generateReceiptPdf(context, data)
//////                                PdfGenerator.sharePdf(context, file)
//////                            },
//////                            modifier = Modifier.fillMaxWidth()
//////                        ) {
//////                            Text("Generate & Share PDF")
//////                        }
//////                    }
//////                }
//////
//////                Spacer(modifier = Modifier.height(30.dp))
//////            }
//////        }
//////    }
//////}
