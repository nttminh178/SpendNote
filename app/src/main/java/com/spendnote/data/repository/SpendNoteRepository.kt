package com.spendnote.data.repository

import com.spendnote.data.dao.CategoryDao
import com.spendnote.data.dao.TransactionDao
import com.spendnote.data.model.Category
import com.spendnote.data.model.CategoryWithTotal
import com.spendnote.data.model.Transaction
import com.spendnote.data.model.TransactionWithCategory
import kotlinx.coroutines.flow.Flow

class SpendNoteRepository(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao
) {
    // Categories
    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAll()
    suspend fun getCategoryById(id: Long): Category? = categoryDao.getById(id)
    suspend fun insertCategory(category: Category): Long = categoryDao.insert(category)
    suspend fun updateCategory(category: Category) = categoryDao.update(category)
    suspend fun deleteCategory(category: Category) = categoryDao.delete(category)

    // Transactions
    fun getAllTransactions(): Flow<List<TransactionWithCategory>> =
        transactionDao.getAllWithCategory()

    fun getTransactionsForRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<TransactionWithCategory>> =
        transactionDao.getForRange(startMillis, endMillis)

    suspend fun getTransactionById(id: Long): Transaction? = transactionDao.getById(id)

    suspend fun insertTransaction(transaction: Transaction): Long =
        transactionDao.insert(transaction)

    suspend fun updateTransaction(transaction: Transaction) =
        transactionDao.update(transaction)

    suspend fun deleteTransactionById(id: Long) = transactionDao.deleteById(id)

    // Summaries
    fun getCategoryTotals(
        startMillis: Long,
        endMillis: Long,
        type: String
    ): Flow<List<CategoryWithTotal>> =
        transactionDao.getCategoryTotals(startMillis, endMillis, type)

    fun getTotalForRange(
        startMillis: Long,
        endMillis: Long,
        type: String
    ): Flow<Double> =
        transactionDao.getTotalForRange(startMillis, endMillis, type)
}
