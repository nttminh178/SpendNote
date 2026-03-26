package com.spendnote.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spendnote.data.model.TransactionWithCategory
import com.spendnote.data.repository.SpendNoteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.spendnote.ui.util.toLocalDate
import java.time.LocalDate

data class TransactionGroup(
    val date: LocalDate,
    val transactions: List<TransactionWithCategory>
)

class TransactionsViewModel(private val repository: SpendNoteRepository) : ViewModel() {

    val groups: StateFlow<List<TransactionGroup>> = repository.getAllTransactions()
        .map { transactions ->
            transactions
                .groupBy { it.dateMillis.toLocalDate() }
                .map { (date, txs) -> TransactionGroup(date, txs) }
                .sortedByDescending { it.date }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransactionById(id)
        }
    }
}
