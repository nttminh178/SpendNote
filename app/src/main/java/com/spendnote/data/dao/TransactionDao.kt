package com.spendnote.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.spendnote.data.model.CategoryWithTotal
import com.spendnote.data.model.Transaction
import com.spendnote.data.model.TransactionWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("""
        SELECT t.id, t.amount, t.note, t.dateMillis, t.type, t.categoryId,
               c.name AS categoryName, c.colorHex AS categoryColorHex,
               c.iconName AS categoryIconName
        FROM transactions t
        LEFT JOIN category c ON t.categoryId = c.id
        ORDER BY t.dateMillis DESC
    """)
    fun getAllWithCategory(): Flow<List<TransactionWithCategory>>

    @Query("""
        SELECT t.id, t.amount, t.note, t.dateMillis, t.type, t.categoryId,
               c.name AS categoryName, c.colorHex AS categoryColorHex,
               c.iconName AS categoryIconName
        FROM transactions t
        LEFT JOIN category c ON t.categoryId = c.id
        WHERE t.dateMillis BETWEEN :startMillis AND :endMillis
        ORDER BY t.dateMillis DESC
    """)
    fun getForRange(startMillis: Long, endMillis: Long): Flow<List<TransactionWithCategory>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): Transaction?

    @Query("""
        SELECT c.id AS categoryId, c.name AS categoryName,
               c.colorHex, c.iconName, SUM(t.amount) AS total
        FROM transactions t INNER JOIN category c ON t.categoryId = c.id
        WHERE t.dateMillis BETWEEN :startMillis AND :endMillis
          AND t.type = :type
        GROUP BY c.id
        ORDER BY total DESC
    """)
    fun getCategoryTotals(
        startMillis: Long,
        endMillis: Long,
        type: String
    ): Flow<List<CategoryWithTotal>>

    @Query("""
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE dateMillis BETWEEN :startMillis AND :endMillis AND type = :type
    """)
    fun getTotalForRange(startMillis: Long, endMillis: Long, type: String): Flow<Double>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: Transaction): Long

    @Update
    suspend fun update(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)
}
