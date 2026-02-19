package com.example.receiptgeneration2.ui.screens

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.receiptgeneration2.data.ReceiptEntity
import com.example.receiptgeneration2.utils.ReceiptUtils
import com.example.receiptgeneration2.viewmodel.ReceiptViewModel
import kotlinx.coroutines.launch
import java.util.*

@Composable
fun VoucherFormScreen(
    viewModel: ReceiptViewModel,
    navController: NavController,
    voucherType: String,
    receiptId: Int? = null
) {

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var particulars by remember { mutableStateOf("") }
    var period by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }

    // IMPORTANT: preserve original createdAt when editing
    var originalCreatedAt by remember { mutableStateOf(System.currentTimeMillis()) }

    val snackbarHostState = remember { SnackbarHostState() }

    val calendar = Calendar.getInstance()

    // Date Picker
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->

            date = String.format(
                "%02d/%02d/%04d",
                day,
                month + 1,
                year
            )
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val isEditMode = receiptId != null

    val title =
        if (voucherType == "RECEIPT")
            if (isEditMode) "Edit Receipt Voucher"
            else "Receipt Voucher"
        else
            if (isEditMode) "Edit Payment Voucher"
            else "Payment Voucher"

    val nameLabel =
        if (voucherType == "RECEIPT")
            "Received From"
        else
            "Paid To"

    val categoryHint =
        if (voucherType == "RECEIPT")
            "Category (Donation, Fees)"
        else
            "Category (Rent, Salary, Charity)"

    // Load existing voucher when editing
    LaunchedEffect(receiptId) {

        if (receiptId != null) {

            val receipt =
                viewModel.getReceiptById(receiptId)

            receipt?.let {

                name = it.name
                category = it.category
                particulars = it.particulars
                period = it.period
                amount = it.amountPaid.toString()
                date = it.amountPaidDate

                // Preserve original timestamp
                originalCreatedAt = it.createdAt
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(padding)
        ) {

            item {

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Name
            item {

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(nameLabel) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Category
            item {

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(categoryHint) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Particulars
            item {

                OutlinedTextField(
                    value = particulars,
                    onValueChange = { particulars = it },
                    label = { Text("Particulars") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Period
            item {

                OutlinedTextField(
                    value = period,
                    onValueChange = { period = it },
                    label = { Text("Period (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Amount
            item {

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Date Picker Field
            item {

                OutlinedTextField(
                    value = date,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Date") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {

                        TextButton(
                            onClick = {
                                datePickerDialog.show()
                            }
                        ) {
                            Text("Select")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Save Button
            item {

                Button(
                    onClick = {

                        if (name.isBlank() ||
                            amount.isBlank() ||
                            date.isBlank()
                        ) {

                            Toast.makeText(
                                context,
                                "Please fill required fields",
                                Toast.LENGTH_SHORT
                            ).show()

                            return@Button
                        }

                        val voucher = ReceiptEntity(

                            id = receiptId ?: 0,

                            voucherType = voucherType,

                            name = name,

                            category = category,

                            particulars = particulars,

                            period = period,

                            amountPaid =
                                amount.toDoubleOrNull() ?: 0.0,

                            amountPaidDate = date,

                            paymentDate =
                                ReceiptUtils.getCurrentDate(),

                            // IMPORTANT FIX
                            createdAt =
                                if (isEditMode)
                                    originalCreatedAt
                                else
                                    System.currentTimeMillis()
                        )

                        coroutineScope.launch {

                            val id =
                                if (isEditMode) {

                                    viewModel.updateReceipt(voucher)

                                    receiptId!!.toLong()

                                } else {

                                    viewModel.insertReceipt(voucher)
                                }

                            snackbarHostState.showSnackbar(
                                if (isEditMode)
                                    "Voucher updated successfully"
                                else
                                    "Voucher saved successfully"
                            )

                            navController.navigate(
                                "preview/$id"
                            ) {
                                popUpTo("history")
                                launchSingleTop = true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        if (isEditMode)
                            "Update Voucher"
                        else
                            "Save Voucher"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // History Button
            item {

                Button(
                    onClick = {
                        navController.navigate("history")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("View History")
                }
            }
        }
    }
}





//package com.example.receiptgeneration2.ui.screens
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import androidx.navigation.NavController
//import com.example.receiptgeneration2.data.ReceiptEntity
//import com.example.receiptgeneration2.utils.ReceiptUtils
//import com.example.receiptgeneration2.viewmodel.ReceiptViewModel
//import kotlinx.coroutines.launch
//
//@Composable
//fun ReceiptFormScreen(
//    viewModel: ReceiptViewModel,
//    navController: NavController,
//    receiptId: Int? = null
//) {
//
//    val coroutineScope = rememberCoroutineScope()
//
//    var name by remember { mutableStateOf("") }
//    var particulars by remember { mutableStateOf("") }
//    var period by remember { mutableStateOf("") }
//    var amountPaid by remember { mutableStateOf("") }
//    var amountPaidDate by remember { mutableStateOf("") }
//
//    // 🔥 Load existing receipt if editing
//    LaunchedEffect(receiptId) {
//        if (receiptId != null) {
//            val receipt = viewModel.getReceiptById(receiptId)
//            receipt?.let {
//                name = it.name
//                particulars = it.particulars
//                period = it.period
//                amountPaid = it.amountPaid.toString()
//                amountPaidDate = it.amountPaidDate
//            }
//        }
//    }
//
//    LazyColumn(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(16.dp)
//    ) {
//
//        item {
//            Text(
//                text = if (receiptId == null)
//                    "Create Payment Receipt"
//                else
//                    "Edit Receipt",
//                style = MaterialTheme.typography.headlineMedium
//            )
//            Spacer(modifier = Modifier.height(16.dp))
//        }
//
//        item {
//            OutlinedTextField(
//                value = name,
//                onValueChange = { name = it },
//                label = { Text("Customer Name") },
//                modifier = Modifier.fillMaxWidth()
//            )
//        }
//
//        item {
//            OutlinedTextField(
//                value = particulars,
//                onValueChange = { particulars = it },
//                label = { Text("Particulars / Description") },
//                modifier = Modifier.fillMaxWidth()
//            )
//        }
//
//        item {
//            OutlinedTextField(
//                value = period,
//                onValueChange = { period = it },
//                label = { Text("Period (Optional)") },
//                modifier = Modifier.fillMaxWidth()
//            )
//        }
//
//        item {
//            OutlinedTextField(
//                value = amountPaid,
//                onValueChange = { amountPaid = it },
//                label = { Text("Amount Paid") },
//                modifier = Modifier.fillMaxWidth()
//            )
//        }
//
//        item {
//            OutlinedTextField(
//                value = amountPaidDate,
//                onValueChange = { amountPaidDate = it },
//                label = { Text("Amount Paid On (Date)") },
//                modifier = Modifier.fillMaxWidth()
//            )
//        }
//
//        item {
//
//            Spacer(modifier = Modifier.height(20.dp))
//
//            Button(
//                onClick = {
//
//                    val receipt = ReceiptEntity(
//                        id = receiptId ?: 0,
//                        paymentDate = ReceiptUtils.getCurrentDate(),
//                        name = name,
//                        particulars = particulars,
//                        period = period,
//                        amount = 0.0,              // not used
//                        dividend = 0.0,            // not used
//                        previousBalance = 0.0,     // not used
//                        amountPaid = amountPaid.toDoubleOrNull() ?: 0.0,
//                        amountPaidDate = amountPaidDate,
//                        terms = null
//                    )
//
//                    coroutineScope.launch {
//
//                        if (receiptId == null) {
//                            val id = viewModel.insertReceipt(receipt)
//                            navController.navigate("preview/$id")
//                        } else {
//                            viewModel.updateReceipt(receipt)
//                            navController.popBackStack()
//                        }
//                    }
//                },
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Text(if (receiptId == null) "Preview Receipt" else "Update Receipt")
//            }
//
//            Spacer(modifier = Modifier.height(10.dp))
//
//            Button(
//                onClick = { navController.navigate("history") },
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Text("View Receipt History")
//            }
//        }
//    }
//}
//
//
//
//
//
////package com.example.receiptgeneration2.ui.screens
////
////import androidx.compose.foundation.layout.*
////import androidx.compose.foundation.lazy.LazyColumn
////import androidx.compose.material3.*
////import androidx.compose.runtime.*
////import androidx.compose.ui.Modifier
////import androidx.compose.ui.unit.dp
////import androidx.navigation.NavController
////import com.example.receiptgeneration2.data.ReceiptEntity
////import com.example.receiptgeneration2.utils.ReceiptUtils
////import com.example.receiptgeneration2.viewmodel.ReceiptViewModel
////import kotlinx.coroutines.launch
////
////@Composable
////fun ReceiptFormScreen(
////    viewModel: ReceiptViewModel,
////    navController: NavController,
////    receiptId: Int? = null
////) {
////
////    val coroutineScope = rememberCoroutineScope()
////
////    var name by remember { mutableStateOf("") }
////    var particulars by remember { mutableStateOf("") }
////    var period by remember { mutableStateOf("") }
////    var amount by remember { mutableStateOf("") }
////    var dividend by remember { mutableStateOf("") }
////    var previousBalance by remember { mutableStateOf("") }
////    var amountPaid by remember { mutableStateOf("") }
////    var amountPaidDate by remember { mutableStateOf("") }
////    var terms by remember { mutableStateOf("") }
////
////    // 🔥 Load existing receipt if editing
////    LaunchedEffect(receiptId) {
////        if (receiptId != null) {
////            val receipt = viewModel.getReceiptById(receiptId)
////            receipt?.let {
////                name = it.name
////                particulars = it.particulars
////                period = it.period
////                amount = it.amount.toString()
////                dividend = it.dividend.toString()
////                previousBalance = it.previousBalance.toString()
////                amountPaid = it.amountPaid.toString()
////                amountPaidDate = it.amountPaidDate
////                terms = it.terms ?: ""
////            }
////        }
////    }
////
////    LazyColumn(
////        modifier = Modifier
////            .fillMaxSize()
////            .padding(16.dp)
////    ) {
////
////        item {
////            Text(
////                text = if (receiptId == null)
////                    "Create Chitti Receipt"
////                else
////                    "Edit Receipt",
////                style = MaterialTheme.typography.headlineMedium
////            )
////            Spacer(modifier = Modifier.height(16.dp))
////        }
////
////        item { OutlinedTextField(name, { name = it }, label = { Text("Name") }) }
////        item { OutlinedTextField(particulars, { particulars = it }, label = { Text("Particulars") }) }
////        item { OutlinedTextField(period, { period = it }, label = { Text("Period") }) }
////        item { OutlinedTextField(amount, { amount = it }, label = { Text("Monthly Installment") }) }
////        item { OutlinedTextField(dividend, { dividend = it }, label = { Text("Dividend") }) }
////        item { OutlinedTextField(previousBalance, { previousBalance = it }, label = { Text("Previous Balance") }) }
////        item { OutlinedTextField(amountPaid, { amountPaid = it }, label = { Text("Amount Paid") }) }
////        item { OutlinedTextField(amountPaidDate, { amountPaidDate = it }, label = { Text("Amount Paid On (Date)") }) }
////        item { OutlinedTextField(terms, { terms = it }, label = { Text("Terms (Optional)") }) }
////
////        item {
////
////            Spacer(modifier = Modifier.height(16.dp))
////
////            Button(
////                onClick = {
////
////                    val receipt = ReceiptEntity(
////                        id = receiptId ?: 0,
////                        paymentDate = ReceiptUtils.getCurrentDate(), // Auto current date
////                        name = name,
////                        particulars = particulars,
////                        period = period,
////                        amount = amount.toDoubleOrNull() ?: 0.0,
////                        dividend = dividend.toDoubleOrNull() ?: 0.0,
////                        previousBalance = previousBalance.toDoubleOrNull() ?: 0.0,
////                        amountPaid = amountPaid.toDoubleOrNull() ?: 0.0,
////                        amountPaidDate = amountPaidDate,
////                        terms = terms
////                    )
////
////                    coroutineScope.launch {
////
////                        if (receiptId == null) {
////                            val id = viewModel.insertReceipt(receipt)
////                            navController.navigate("preview/$id")
////                        } else {
////                            viewModel.updateReceipt(receipt)
////                            navController.popBackStack()
////                        }
////                    }
////                },
////                modifier = Modifier.fillMaxWidth()
////            ) {
////                Text(if (receiptId == null) "Preview Receipt" else "Update Receipt")
////            }
////
////            Spacer(modifier = Modifier.height(10.dp))
////
////            Button(
////                onClick = { navController.navigate("history") },
////                modifier = Modifier.fillMaxWidth()
////            ) {
////                Text("View Receipt History")
////            }
////        }
////    }
////}
////
////
//////@Composable
//////fun ReceiptFormScreen(
//////    viewModel: ReceiptViewModel,
//////    navController: NavController
//////) {
//////
//////    var name by remember { mutableStateOf("") }
//////    var particulars by remember { mutableStateOf("") }
//////    var period by remember { mutableStateOf("") }
//////    var amount by remember { mutableStateOf("") }
//////    var previousBalance by remember { mutableStateOf("") }
//////    var totalSentOn by remember { mutableStateOf("") }
//////    var terms by remember { mutableStateOf("") }
//////
//////    LazyColumn(
//////        modifier = Modifier
//////            .fillMaxSize()
//////            .padding(16.dp)
//////    ) {
//////
//////        item { Text("Create Chitti Receipt", style = MaterialTheme.typography.headlineMedium) }
//////
//////        item { OutlinedTextField(name, { name = it }, label = { Text("Name") }) }
//////        item { OutlinedTextField(particulars, { particulars = it }, label = { Text("Particulars") }) }
//////        item { OutlinedTextField(period, { period = it }, label = { Text("Period") }) }
//////        item { OutlinedTextField(amount, { amount = it }, label = { Text("Amount") }) }
//////        item { OutlinedTextField(previousBalance, { previousBalance = it }, label = { Text("Previous Balance") }) }
//////        item { OutlinedTextField(totalSentOn, { totalSentOn = it }, label = { Text("Total Sent On") }) }
//////        item { OutlinedTextField(terms, { terms = it }, label = { Text("Terms (Optional)") }) }
//////
//////        item {
//////            Button(onClick = {
//////
//////                val receipt = ReceiptEntity(
//////                   // receiptNo = ReceiptUtils.generateReceiptNumber(),
//////                    paymentDate = ReceiptUtils.getCurrentDate(),
//////                    name = name,
//////                    particulars = particulars,
//////                    period = period,
//////                    amount = amount.toDoubleOrNull() ?: 0.0,
//////                    previousBalance = previousBalance.toDoubleOrNull() ?: 0.0,
//////                    totalSentOn = totalSentOn,
//////                    terms = terms
//////                )
//////
//////                viewModelScope.launch {
//////                    val id = viewModel.insertReceipt(receipt)
//////                    navController.navigate("preview/$id")
//////                }
////////                viewModel.insertReceipt(receipt)
////////                navController.navigate("preview/${receipt.receiptNo}")
//////
//////            }) {
//////                Text("Preview Receipt")
//////            }
//////            Spacer(modifier = Modifier.height(10.dp))
//////
//////            Button(
//////                onClick = {
//////                    navController.navigate("history")
//////                },
//////                modifier = Modifier.fillMaxWidth()
//////            ) {
//////                Text("View Receipt History")
//////            }
//////
//////        }
//////    }
//////}
