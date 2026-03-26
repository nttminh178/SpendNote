package com.spendnote.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.spendnote.SpendNoteApplication
import com.spendnote.ui.addedittransaction.AddEditTransactionScreen
import com.spendnote.ui.addedittransaction.AddEditTransactionViewModel
import com.spendnote.ui.categories.CategoriesScreen
import com.spendnote.ui.categories.CategoriesViewModel
import com.spendnote.ui.home.HomeScreen
import com.spendnote.ui.home.HomeViewModel
import com.spendnote.ui.transactions.TransactionsScreen
import com.spendnote.ui.transactions.TransactionsViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras

@Composable
fun SpendNoteNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as SpendNoteApplication

    NavHost(navController = navController, startDestination = Screen.Home.route) {

        composable(Screen.Home.route) {
            val vm: HomeViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(
                        modelClass: Class<T>,
                        extras: CreationExtras
                    ): T = HomeViewModel(app.repository) as T
                }
            )
            HomeScreen(
                viewModel = vm,
                onAddTransaction = { navController.navigate(Screen.AddTransaction.route) },
                onViewAllTransactions = { navController.navigate(Screen.Transactions.route) },
                onEditTransaction = { id ->
                    navController.navigate(Screen.EditTransaction.createRoute(id))
                },
                onManageCategories = { navController.navigate(Screen.Categories.route) }
            )
        }

        composable(Screen.Transactions.route) {
            val vm: TransactionsViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(
                        modelClass: Class<T>,
                        extras: CreationExtras
                    ): T = TransactionsViewModel(app.repository) as T
                }
            )
            TransactionsScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onEditTransaction = { id ->
                    navController.navigate(Screen.EditTransaction.createRoute(id))
                }
            )
        }

        composable(Screen.AddTransaction.route) {
            val vm: AddEditTransactionViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(
                        modelClass: Class<T>,
                        extras: CreationExtras
                    ): T = AddEditTransactionViewModel(app.repository) as T
                }
            )
            AddEditTransactionScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditTransaction.route,
            arguments = listOf(navArgument("transactionId") { type = NavType.LongType })
        ) { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getLong("transactionId") ?: return@composable
            val vm: AddEditTransactionViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(
                        modelClass: Class<T>,
                        extras: CreationExtras
                    ): T = AddEditTransactionViewModel(app.repository, transactionId) as T
                }
            )
            AddEditTransactionScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Categories.route) {
            val vm: CategoriesViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(
                        modelClass: Class<T>,
                        extras: CreationExtras
                    ): T = CategoriesViewModel(app.repository) as T
                }
            )
            CategoriesScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
