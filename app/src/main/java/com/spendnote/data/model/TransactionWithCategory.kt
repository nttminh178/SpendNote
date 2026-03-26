package com.spendnote.data.model

data class TransactionWithCategory(
    val id: Long,
    val amount: Double,
    val note: String,
    val dateMillis: Long,
    val type: String,
    val categoryId: Long?,
    val categoryName: String?,
    val categoryColorHex: String?,
    val categoryIconName: String?
)
