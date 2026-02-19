package com.example.receiptgeneration2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.receiptgeneration2.data.ReceiptDatabase
import com.example.receiptgeneration2.data.ReceiptEntity
import kotlinx.coroutines.launch

class ReceiptViewModel(application: Application) :
    AndroidViewModel(application) {

    private val database = ReceiptDatabase.getDatabase(application)
    private val dao = database.receiptDao()

    // 🔹 Get All Receipts
    val allReceipts = dao.getAllReceipts().asLiveData()

    // 🔹 Insert Receipt
    suspend fun insertReceipt(receipt: ReceiptEntity): Long {
        return dao.insertReceipt(receipt)
    }

    // 🔹 Get Receipt by ID
    suspend fun getReceiptById(id: Int): ReceiptEntity? {
        return dao.getReceiptById(id)
    }

    // 🔹 Delete Receipt (Safe call)
    fun deleteReceipt(receipt: ReceiptEntity) {
        viewModelScope.launch {
            dao.deleteReceipt(receipt)
        }
    }

    // 🔹 Update Receipt (Safe call)
    fun updateReceipt(receipt: ReceiptEntity) {
        viewModelScope.launch {
            dao.updateReceipt(receipt)
        }
    }

    // 🔹 Search Receipts by Name
    fun searchReceipts(search: String) =
        dao.searchReceipts(search).asLiveData()

    // 🔥 Monthly Total Collection
    fun getMonthlyTotal(month: String, year: String) =
        dao.getMonthlyTotal(month, year).asLiveData()
}






//package com.example.receiptgeneration2.viewmodel
//
//import android.app.Application
//import androidx.lifecycle.AndroidViewModel
//import androidx.lifecycle.asLiveData
//import androidx.lifecycle.viewModelScope
//import com.example.receiptgeneration2.data.ReceiptDatabase
//import com.example.receiptgeneration2.data.ReceiptEntity
//import kotlinx.coroutines.launch
//
//class ReceiptViewModel(application: Application) :
//    AndroidViewModel(application) {
//
//    private val database = ReceiptDatabase.getDatabase(application)
//    private val dao = database.receiptDao()
//
//    val allReceipts = dao.getAllReceipts().asLiveData()
//
//    // 🔥 Insert
//    suspend fun insertReceipt(receipt: ReceiptEntity): Long {
//        return dao.insertReceipt(receipt)
//    }
//
//    // 🔥 Get by ID
//    suspend fun getReceiptById(id: Int): ReceiptEntity? {
//        return dao.getReceiptById(id)
//    }
//
//    // 🔥 Safe delete (NOT suspend)
//    fun deleteReceipt(receipt: ReceiptEntity) {
//        viewModelScope.launch {
//            dao.deleteReceipt(receipt)
//        }
//    }
//
//    // 🔥 Safe update (NOT suspend)
//    fun updateReceipt(receipt: ReceiptEntity) {
//        viewModelScope.launch {
//            dao.updateReceipt(receipt)
//        }
//    }
//
//    // 🔥 Optional: Search
//    fun searchReceipts(search: String) =
//        dao.searchReceipts(search).asLiveData()
//}
//
//
//
//
////package com.example.receiptgeneration2.viewmodel
////
////import android.app.Application
////import androidx.lifecycle.AndroidViewModel
////import androidx.lifecycle.asLiveData
////import androidx.lifecycle.viewModelScope
////import com.example.receiptgeneration2.data.ReceiptDatabase
////import com.example.receiptgeneration2.data.ReceiptEntity
////import kotlinx.coroutines.launch
////
////class ReceiptViewModel(application: Application) :
////    AndroidViewModel(application) {
////
////    private val database = ReceiptDatabase.getDatabase(application)
////    private val dao = database.receiptDao()
////
////    val allReceipts = dao.getAllReceipts().asLiveData()
////
//////    fun insertReceipt(receipt: ReceiptEntity) {
//////        viewModelScope.launch {
//////            dao.insertReceipt(receipt)
//////        }
//////    }
////
////    suspend fun insertReceipt(receipt: ReceiptEntity): Long {
////        return dao.insertReceipt(receipt)
////    }
////
////
////    suspend fun getReceiptById(id: Int): ReceiptEntity? {
////        return dao.getReceiptById(id)
////    }
////
////    suspend fun deleteReceipt(receipt: ReceiptEntity) {
////        dao.deleteReceipt(receipt)
////    }
////
////    suspend fun updateReceipt(receipt: ReceiptEntity) {
////        dao.updateReceipt(receipt)
////    }
////
//////    suspend fun getReceiptByNumber(receiptNo: String): ReceiptEntity? {
//////        return dao.getReceiptByNumber(receiptNo)
//////    }
////
////}
////
