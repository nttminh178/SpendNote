package com.spendnote.data.model

data class CategoryWithTotal(
    val categoryId: Long,
    val categoryName: String,
    val colorHex: String,
    val iconName: String,
    val total: Double
)
