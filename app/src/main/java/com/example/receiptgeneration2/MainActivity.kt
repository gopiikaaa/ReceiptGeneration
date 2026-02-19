package com.example.receiptgeneration2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.receiptgeneration2.ui.screens.ReceiptHistoryScreen
import com.example.receiptgeneration2.ui.screens.ReceiptPreviewScreen
import com.example.receiptgeneration2.ui.screens.VoucherFormScreen
import com.example.receiptgeneration2.viewmodel.ReceiptViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContent {

            val navController = rememberNavController()
            val viewModel: ReceiptViewModel = viewModel()

            NavHost(
                navController = navController,
                startDestination = "home"
            ) {

                // HOME
                composable("home") {
                    HomeScreen(navController)
                }

                // RECEIPT FORM (CREATE + EDIT)
                composable(
                    route = "receiptForm/{id}",
                    arguments = listOf(
                        navArgument("id") {
                            type = NavType.IntType
                            defaultValue = -1
                        }
                    )
                ) { backStackEntry ->

                    val id =
                        backStackEntry.arguments?.getInt("id")

                    VoucherFormScreen(
                        viewModel = viewModel,
                        navController = navController,
                        voucherType = "RECEIPT",
                        receiptId = if (id == -1) null else id
                    )
                }

                // PAYMENT FORM (CREATE + EDIT)
                composable(
                    route = "paymentForm/{id}",
                    arguments = listOf(
                        navArgument("id") {
                            type = NavType.IntType
                            defaultValue = -1
                        }
                    )
                ) { backStackEntry ->

                    val id =
                        backStackEntry.arguments?.getInt("id")

                    VoucherFormScreen(
                        viewModel = viewModel,
                        navController = navController,
                        voucherType = "PAYMENT",
                        receiptId = if (id == -1) null else id
                    )
                }

                // PREVIEW
                composable(
                    route = "preview/{receiptId}",
                    arguments = listOf(
                        navArgument("receiptId") {
                            type = NavType.IntType
                        }
                    )
                ) {

                    val id =
                        it.arguments?.getInt("receiptId") ?: 0

                    ReceiptPreviewScreen(
                        receiptId = id,
                        viewModel = viewModel
                    )
                }

                // HISTORY
                composable("history") {

                    ReceiptHistoryScreen(
                        viewModel = viewModel,
                        navController = navController
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(navController: NavHostController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Button(
            onClick = {
                navController.navigate("receiptForm/-1")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Receipt Voucher")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                navController.navigate("paymentForm/-1")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Payment Voucher")
        }

        Spacer(modifier = Modifier.height(16.dp))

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




//package com.example.receiptgeneration2
//
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.lifecycle.viewmodel.compose.viewModel
//import androidx.navigation.compose.NavHost
//import androidx.navigation.compose.composable
//import androidx.navigation.compose.rememberNavController
//import com.example.receiptgeneration2.ui.screens.ReceiptPreviewScreen
////import com.example.receiptgeneration2.ui.screens.ReceiptPreviewScreen
////import com.example.receiptgeneration2.ui.screens.ReceiptHistoryScreen
//import com.example.receiptgeneration2.ui.screens.VoucherFormScreen
//import com.example.receiptgeneration2.viewmodel.ReceiptViewModel
//
//class MainActivity : ComponentActivity() {
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        setContent {
//
//            val navController = rememberNavController()
//            val viewModel: ReceiptViewModel = viewModel()
//
//            NavHost(
//                navController = navController,
//                startDestination = "paymentForm"
//            ) {
//
//                composable("receiptForm") {
//
//                    VoucherFormScreen(
//                        viewModel,
//                        navController,
//                        voucherType = "RECEIPT"
//                    )
//                }
//
//                composable("paymentForm") {
//
//                    VoucherFormScreen(
//                        viewModel,
//                        navController,
//                        voucherType = "PAYMENT"
//                    )
//                }
//
//
//                composable("preview/{receiptId}") { backStackEntry ->
//                    val id = backStackEntry.arguments
//                        ?.getString("receiptId")
//                        ?.toIntOrNull() ?: 0
//
//                    ReceiptPreviewScreen(
//                        receiptId = id,
//                        viewModel = viewModel
//                    )
//                }
////
////                composable("history") {
////                    ReceiptHistoryScreen(viewModel, navController)
////                }
//            }
//        }
//    }
//}
//
//
////            NavHost(
////                navController = navController,
////                startDestination = "form"
////            ) {
////
////                // 🔹 Form Screen
////                composable("form") {
////                    ReceiptFormScreen(
////                        viewModel = viewModel,
////                        navController = navController
////                    )
////                }
////
////                // 🔹 Preview Screen
////                composable("preview/{receiptId}") { backStackEntry ->
////
////                    val receiptId =
////                        backStackEntry.arguments
////                            ?.getString("receiptId")
////                            ?.toIntOrNull() ?: 0
////
////                    ReceiptPreviewScreen(
////                        receiptId = receiptId,
////                        viewModel = viewModel
////                    )
////                }
////
////                // 🔹 History Screen
////                composable("history") {
////                    ReceiptHistoryScreen(
////                        viewModel = viewModel,
////                        navController = navController
////                    )
////                }
////            }
////        }
////    }
////}
