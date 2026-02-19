package com.example.receiptgeneration2.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReceiptDao {

    @Insert
    suspend fun insertReceipt(receipt: ReceiptEntity):Long

    @Query("SELECT * FROM receipts ORDER BY createdAt DESC")
    fun getAllReceipts(): Flow<List<ReceiptEntity>>

    @Query("SELECT * FROM receipts WHERE id = :id")
    suspend fun getReceiptById(id: Int): ReceiptEntity?

    @Delete
    suspend fun deleteReceipt(receipt: ReceiptEntity)

    @Update
    suspend fun updateReceipt(receipt: ReceiptEntity)

    @Query("SELECT * FROM receipts WHERE name LIKE '%' || :search || '%' ORDER BY id DESC")
    fun searchReceipts(search: String): Flow<List<ReceiptEntity>>



    @Query("""
    SELECT SUM(amountPaid) FROM receipts
    WHERE strftime('%m', createdAt / 1000, 'unixepoch') = :month
    AND strftime('%Y', createdAt / 1000, 'unixepoch') = :year
""")
    fun getMonthlyTotal(
        month: String,
        year: String
    ): Flow<Double?>



//    @Query("SELECT * FROM receipts WHERE receiptNo = :receiptNo")
//    suspend fun getReceiptByNumber(receiptNo: String): ReceiptEntity?

}
