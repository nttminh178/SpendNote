package com.spendnote.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spendnote.data.model.CategoryWithTotal
import com.spendnote.data.model.TransactionWithCategory
import com.spendnote.data.repository.SpendNoteRepository
import com.spendnote.ui.util.Period
import com.spendnote.ui.util.formatPeriodLabel
import com.spendnote.ui.util.getEndOfPeriod
import com.spendnote.ui.util.getStartOfPeriod
import com.spendnote.ui.util.toEndMillis
import com.spendnote.ui.util.toStartMillis
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class HomeUiState(
    val periodLabel: String = "",
    val totalExpense: Double = 0.0,
    val totalIncome: Double = 0.0,
    val categoryTotals: List<CategoryWithTotal> = emptyList(),
    val recentTransactions: List<TransactionWithCategory> = emptyList(),
    val selectedPeriod: Period = Period.MONTH,
    val currentDate: LocalDate = LocalDate.now()
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(private val repository: SpendNoteRepository) : ViewModel() {

    private val _period = MutableStateFlow(Period.MONTH)
    private val _currentDate = MutableStateFlow(LocalDate.now())

    private val dateRange = combine(_currentDate, _period) { date, period ->
        val start = getStartOfPeriod(date, period)
        val end = getEndOfPeriod(date, period)
        Triple(start, end, period)
    }

    val uiState: StateFlow<HomeUiState> = dateRange.flatMapLatest { (start, end, period) ->
        val startMillis = start.toStartMillis()
        val endMillis = end.toEndMillis()

        combine(
            repository.getTotalForRange(startMillis, endMillis, "EXPENSE"),
            repository.getTotalForRange(startMillis, endMillis, "INCOME"),
            repository.getCategoryTotals(startMillis, endMillis, "EXPENSE"),
            repository.getTransactionsForRange(startMillis, endMillis)
        ) { expense, income, catTotals, transactions ->
            HomeUiState(
                periodLabel = formatPeriodLabel(_currentDate.value, period),
                totalExpense = expense,
                totalIncome = income,
                categoryTotals = catTotals,
                recentTransactions = transactions.take(5),
                selectedPeriod = period,
                currentDate = _currentDate.value
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    fun setPeriod(period: Period) {
        _period.value = period
    }

    fun navigatePeriod(forward: Boolean) {
        val current = _currentDate.value
        _currentDate.value = when (_period.value) {
            Period.DAY -> if (forward) current.plusDays(1) else current.minusDays(1)
            Period.WEEK -> if (forward) current.plusWeeks(1) else current.minusWeeks(1)
            Period.MONTH -> if (forward) current.plusMonths(1) else current.minusMonths(1)
        }
    }
}
