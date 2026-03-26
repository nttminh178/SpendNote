package com.spendnote

import android.app.Application
import com.spendnote.data.AppDatabase
import com.spendnote.data.repository.SpendNoteRepository

class SpendNoteApplication : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    val repository: SpendNoteRepository by lazy {
        SpendNoteRepository(
            categoryDao = database.categoryDao(),
            transactionDao = database.transactionDao()
        )
    }
}
