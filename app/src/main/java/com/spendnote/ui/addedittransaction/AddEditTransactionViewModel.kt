package com.spendnote.ui.addedittransaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spendnote.data.model.Category
import com.spendnote.data.model.Transaction
import com.spendnote.data.repository.SpendNoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

data class AddEditUiState(
    val amount: String = "",
    val note: String = "",
    val dateMillis: Long = System.currentTimeMillis(),
    val selectedCategoryId: Long? = null,
    val type: String = "EXPENSE",
    val isEditing: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

class AddEditTransactionViewModel(
    private val repository: SpendNoteRepository,
    private val transactionId: Long? = null
) : ViewModel() {

    private val _state = MutableStateFlow(AddEditUiState())
    val state: StateFlow<AddEditUiState> = _state.asStateFlow()

    val categories: StateFlow<List<Category>> = repository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        if (transactionId != null) {
            viewModelScope.launch {
                repository.getTransactionById(transactionId)?.let { tx ->
                    _state.value = AddEditUiState(
                        amount = tx.amount.toLong().toString(),
                        note = tx.note,
                        dateMillis = tx.dateMillis,
                        selectedCategoryId = tx.categoryId,
                        type = tx.type,
                        isEditing = true
                    )
                }
            }
        }
    }

    fun setAmount(value: String) {
        _state.value = _state.value.copy(amount = value.filter { it.isDigit() || it == '.' }, error = null)
    }

    fun setNote(value: String) {
        _state.value = _state.value.copy(note = value)
    }

    fun setDate(millis: Long) {
        _state.value = _state.value.copy(dateMillis = millis)
    }

    fun setCategory(id: Long) {
        _state.value = _state.value.copy(selectedCategoryId = id, error = null)
    }

    fun setType(type: String) {
        _state.value = _state.value.copy(type = type)
    }

    fun save() {
        val current = _state.value
        val amount = current.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _state.value = current.copy(error = "Please enter a valid amount")
            return
        }
        if (current.selectedCategoryId == null) {
            _state.value = current.copy(error = "Please select a category")
            return
        }

        viewModelScope.launch {
            val transaction = Transaction(
                id = transactionId ?: 0,
                amount = amount,
                note = current.note,
                dateMillis = current.dateMillis,
                categoryId = current.selectedCategoryId,
                type = current.type
            )
            if (current.isEditing) {
                repository.updateTransaction(transaction)
            } else {
                repository.insertTransaction(transaction)
            }
            _state.value = current.copy(isSaved = true)
        }
    }
}
