package com.spendnote.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spendnote.ui.components.PieChart
import com.spendnote.ui.components.PieSlice
import com.spendnote.ui.components.SummaryCard
import com.spendnote.ui.icon.CategoryIcons
import com.spendnote.ui.util.Period
import com.spendnote.ui.util.formatDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onAddTransaction: () -> Unit,
    onViewAllTransactions: () -> Unit,
    onEditTransaction: (Long) -> Unit,
    onManageCategories: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SpendNote") },
                actions = {
                    IconButton(onClick = onManageCategories) {
                        Icon(Icons.Filled.Category, contentDescription = "Categories")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTransaction) {
                Icon(Icons.Filled.Add, contentDescription = "Add transaction")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // Period selector chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Period.entries.forEach { period ->
                    FilterChip(
                        selected = state.selectedPeriod == period,
                        onClick = { viewModel.setPeriod(period) },
                        label = { Text(period.name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Period navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigatePeriod(false) }) {
                    Icon(Icons.Filled.ChevronLeft, "Previous")
                }
                Text(
                    text = state.periodLabel,
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(onClick = { viewModel.navigatePeriod(true) }) {
                    Icon(Icons.Filled.ChevronRight, "Next")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Summary card
            SummaryCard(
                periodLabel = state.periodLabel,
                totalExpense = state.totalExpense,
                totalIncome = state.totalIncome
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Pie chart
            if (state.categoryTotals.isNotEmpty()) {
                Text(
                    text = "Expenses by Category",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                PieChart(
                    slices = state.categoryTotals.map { cat ->
                        PieSlice(
                            label = cat.categoryName,
                            value = cat.total,
                            color = try {
                                Color(android.graphics.Color.parseColor(cat.colorHex))
                            } catch (_: Exception) {
                                Color.Gray
                            }
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Recent transactions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "View All",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onViewAllTransactions() }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (state.recentTransactions.isEmpty()) {
                Text(
                    text = "No transactions yet. Tap + to add one!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                state.recentTransactions.forEach { tx ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEditTransaction(tx.id) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = CategoryIcons.get(tx.categoryIconName ?: "MoreHoriz"),
                            contentDescription = null,
                            tint = try {
                                Color(android.graphics.Color.parseColor(tx.categoryColorHex ?: "#B0BEC5"))
                            } catch (_: Exception) {
                                Color.Gray
                            },
                            modifier = Modifier.size(32.dp)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp)
                        ) {
                            Text(
                                text = tx.note.ifEmpty { tx.categoryName ?: "Unknown" },
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = tx.dateMillis.formatDate(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                        Text(
                            text = if (tx.type == "INCOME") "+${String.format("%,.0f", tx.amount)}"
                            else "-${String.format("%,.0f", tx.amount)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (tx.type == "INCOME") MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.error
                        )
                    }
                    HorizontalDivider()
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
