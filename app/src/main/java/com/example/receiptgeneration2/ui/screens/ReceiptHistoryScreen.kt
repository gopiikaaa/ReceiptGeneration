package com.example.receiptgeneration2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.receiptgeneration2.data.ReceiptEntity
import com.example.receiptgeneration2.viewmodel.ReceiptViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ReceiptHistoryScreen(
    viewModel: ReceiptViewModel,
    navController: NavController
) {

    val allReceipts by viewModel.allReceipts.observeAsState(emptyList())

    var search by remember { mutableStateOf("") }

    var receiptToDelete by remember {
        mutableStateOf<ReceiptEntity?>(null)
    }

    val calendar = Calendar.getInstance()

    var selectedMonth by remember {
        mutableStateOf(calendar.get(Calendar.MONTH))
    }

    var selectedYear by remember {
        mutableStateOf(calendar.get(Calendar.YEAR))
    }

    var selectedTab by remember { mutableStateOf("ALL") }

    val monthNames = listOf(
        "January","February","March","April","May","June",
        "July","August","September","October","November","December"
    )

    var expanded by remember { mutableStateOf(false) }

    // Monthly filter
    val monthlyReceipts = allReceipts.filter {

        val cal = Calendar.getInstance()
        cal.timeInMillis = it.createdAt

        cal.get(Calendar.MONTH) == selectedMonth &&
                cal.get(Calendar.YEAR) == selectedYear
    }

    // Profit Loss Calculation
    val totalIncome =
        monthlyReceipts
            .filter { it.voucherType == "RECEIPT" }
            .sumOf { it.amountPaid }

    val totalExpense =
        monthlyReceipts
            .filter { it.voucherType == "PAYMENT" }
            .sumOf { it.amountPaid }

    val profitLoss = totalIncome - totalExpense


    // Filter by tab + search
    val filteredReceipts = allReceipts.filter {

        val typeMatch =
            selectedTab == "ALL" ||
                    it.voucherType == selectedTab

        val searchMatch =
            it.name.contains(search, true)

        typeMatch && searchMatch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            "Voucher History",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))


        // Month Selector
        Box {

            OutlinedButton(
                onClick = { expanded = true }
            ) {

                Text("${monthNames[selectedMonth]} $selectedYear")
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {

                monthNames.forEachIndexed { index, name ->

                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {

                            selectedMonth = index
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))


        // Profit Loss Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE3F2FD)
            )
        ) {

            Column(modifier = Modifier.padding(16.dp)) {

                Text(
                    "Income : ₹$totalIncome",
                    color = Color(0xFF2E7D32)
                )

                Text(
                    "Expense : ₹$totalExpense",
                    color = Color(0xFFC62828)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    if (profitLoss >= 0)
                        "Profit : ₹$profitLoss"
                    else
                        "Loss : ₹${-profitLoss}",

                    color =
                        if (profitLoss >= 0)
                            Color(0xFF2E7D32)
                        else
                            Color(0xFFC62828),

                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))


        // Tabs
        TabRow(
            selectedTabIndex =
                when(selectedTab) {
                    "ALL" -> 0
                    "RECEIPT" -> 1
                    else -> 2
                }
        ) {

            Tab(
                selected = selectedTab == "ALL",
                onClick = { selectedTab = "ALL" },
                text = { Text("All") }
            )

            Tab(
                selected = selectedTab == "RECEIPT",
                onClick = { selectedTab = "RECEIPT" },
                text = { Text("Income") }
            )

            Tab(
                selected = selectedTab == "PAYMENT",
                onClick = { selectedTab = "PAYMENT" },
                text = { Text("Expense") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))


        // Search
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search") }
        )

        Spacer(modifier = Modifier.height(12.dp))


        // List
        LazyColumn {

            items(filteredReceipts) { receipt ->

                val number =
                    "SVK/2026/${String.format("%03d", receipt.id)}"

                val date =
                    SimpleDateFormat(
                        "dd MMM yyyy",
                        Locale.getDefault()
                    ).format(Date(receipt.createdAt))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text("Voucher No : $number")

                        Text("Name : ${receipt.name}")

                        Text("Date : $date")

                        Text("Type : ${receipt.voucherType}")

                        Text("Amount : ₹${receipt.amountPaid}")

                        Spacer(modifier = Modifier.height(8.dp))


                        Row {

                            // View
                            Button(
                                onClick = {
                                    navController.navigate(
                                        "preview/${receipt.id}"
                                    )
                                }
                            ) {
                                Text("View")
                            }

                            Spacer(modifier = Modifier.width(8.dp))


                            // Edit
                            Button(
                                onClick = {

                                    navController.navigate(
                                        if(receipt.voucherType == "RECEIPT")
                                            "receiptForm/${receipt.id}"
                                        else
                                            "paymentForm/${receipt.id}"
                                    )
                                }
                            ) {
                                Text("Edit")
                            }

                            Spacer(modifier = Modifier.width(8.dp))


                            // Delete
                            Button(
                                onClick = {
                                    receiptToDelete = receipt
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Red
                                )
                            ) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }
    }


    // Delete Dialog
    if (receiptToDelete != null) {

        AlertDialog(

            onDismissRequest = {
                receiptToDelete = null
            },

            title = { Text("Delete Voucher") },

            text = { Text("Are you sure?") },

            confirmButton = {

                TextButton(
                    onClick = {

                        viewModel.deleteReceipt(
                            receiptToDelete!!
                        )

                        receiptToDelete = null
                    }
                ) {
                    Text("Yes")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        receiptToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}



//package com.example.receiptgeneration2.ui.screens
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.runtime.livedata.observeAsState
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.unit.dp
//import androidx.navigation.NavController
//import com.example.receiptgeneration2.data.ReceiptEntity
//import com.example.receiptgeneration2.viewmodel.ReceiptViewModel
//import java.util.*
//
//@Composable
//fun ReceiptHistoryScreen(
//    viewModel: ReceiptViewModel,
//    navController: NavController
//) {
//
//    val allReceipts by viewModel.allReceipts.observeAsState(emptyList())
//
//    var search by remember { mutableStateOf("") }
//    var receiptToDelete by remember { mutableStateOf<ReceiptEntity?>(null) }
//
//    // 🔥 Month + Year Selector
//    val currentCalendar = Calendar.getInstance()
//
//    var selectedMonth by remember {
//        mutableStateOf(currentCalendar.get(Calendar.MONTH))
//    }
//
//    var selectedYear by remember {
//        mutableStateOf(currentCalendar.get(Calendar.YEAR))
//    }
//
//    val monthNames = listOf(
//        "January","February","March","April","May","June",
//        "July","August","September","October","November","December"
//    )
//
//    var expanded by remember { mutableStateOf(false) }
//
//    // 🔍 Search Filter
//    val filteredReceipts = allReceipts.filter {
//        it.name.contains(search, ignoreCase = true)
//    }
//
//    // ✅ Monthly Total (Using createdAt — CORRECT METHOD)
//    val monthlyTotal = remember(allReceipts, selectedMonth, selectedYear) {
//
//        allReceipts.filter { receipt ->
//
//            val cal = Calendar.getInstance()
//            cal.timeInMillis = receipt.createdAt
//
//            cal.get(Calendar.MONTH) == selectedMonth &&
//                    cal.get(Calendar.YEAR) == selectedYear
//
//        }.sumOf { it.amountPaid }
//    }
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(16.dp)
//    ) {
//
//        Text(
//            text = "Receipt History",
//            style = MaterialTheme.typography.headlineMedium
//        )
//
//        Spacer(modifier = Modifier.height(12.dp))
//
//        // 🔥 Month Dropdown
//        Box {
//            OutlinedButton(onClick = { expanded = true }) {
//                Text("Month: ${monthNames[selectedMonth]} $selectedYear")
//            }
//
//            DropdownMenu(
//                expanded = expanded,
//                onDismissRequest = { expanded = false }
//            ) {
//                monthNames.forEachIndexed { index, month ->
//                    DropdownMenuItem(
//                        text = { Text(month) },
//                        onClick = {
//                            selectedMonth = index
//                            expanded = false
//                        }
//                    )
//                }
//            }
//        }
//
//        Spacer(modifier = Modifier.height(12.dp))
//
//        // 🔥 Monthly Summary Card
//        Card(
//            modifier = Modifier.fillMaxWidth(),
//            colors = CardDefaults.cardColors(
//                containerColor = Color(0xFFE8F5E9)
//            )
//        ) {
//            Column(modifier = Modifier.padding(16.dp)) {
//
//                Text(
//                    text = "Total Collection (${monthNames[selectedMonth]})",
//                    style = MaterialTheme.typography.titleMedium
//                )
//
//                Spacer(modifier = Modifier.height(4.dp))
//
//                Text(
//                    text = "₹$monthlyTotal",
//                    style = MaterialTheme.typography.headlineSmall,
//                    color = Color(0xFF2E7D32)
//                )
//            }
//        }
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        // 🔍 Search
//        OutlinedTextField(
//            value = search,
//            onValueChange = { search = it },
//            label = { Text("Search by Name") },
//            modifier = Modifier.fillMaxWidth()
//        )
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        if (filteredReceipts.isEmpty()) {
//            Text("No receipts found")
//        }
//
//        LazyColumn {
//
//            items(filteredReceipts) { receipt ->
//
//                val formattedNumber =
//                    "SVK/2026/${String.format("%03d", receipt.id)}"
//
//                Card(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(bottom = 12.dp),
//                    elevation = CardDefaults.cardElevation(6.dp)
//                ) {
//
//                    Column(modifier = Modifier.padding(16.dp)) {
//
//                        Text("Receipt No: $formattedNumber")
//                        Text("Name: ${receipt.name}")
//                        Text("Paid Date: ${receipt.amountPaidDate}")
//                        Text("Amount Paid: ₹${receipt.amountPaid}")
//
//                        Spacer(modifier = Modifier.height(12.dp))
//
//                        Row(
//                            horizontalArrangement = Arrangement.SpaceBetween,
//                            modifier = Modifier.fillMaxWidth()
//                        ) {
//
//                            // 👁 View
//                            Button(
//                                onClick = {
//                                    navController.navigate("preview/${receipt.id}")
//                                }
//                            ) {
//                                Text("View")
//                            }
//
//                            // ✏ Edit
//                            Button(
//                                onClick = {
//                                    navController.navigate("form/${receipt.id}")
//                                }
//                            ) {
//                                Text("Edit")
//                            }
//
//                            // 🗑 Delete
//                            Button(
//                                onClick = {
//                                    receiptToDelete = receipt
//                                },
//                                colors = ButtonDefaults.buttonColors(
//                                    containerColor = Color.Red
//                                )
//                            ) {
//                                Text("Delete")
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }
//
//    // 🔥 Delete Confirmation Dialog
//    if (receiptToDelete != null) {
//
//        AlertDialog(
//            onDismissRequest = { receiptToDelete = null },
//            title = { Text("Delete Receipt") },
//            text = { Text("Are you sure you want to delete this receipt?") },
//            confirmButton = {
//                TextButton(
//                    onClick = {
//                        viewModel.deleteReceipt(receiptToDelete!!)
//                    }
//                ) {
//                    Text("Yes")
//                }
//            },
//            dismissButton = {
//                TextButton(
//                    onClick = { receiptToDelete = null }
//                ) {
//                    Text("Cancel")
//                }
//            }
//        )
//    }
//}
