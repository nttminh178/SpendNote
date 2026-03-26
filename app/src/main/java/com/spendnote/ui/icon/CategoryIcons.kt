package com.spendnote.ui.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryIcons {

    val icons: Map<String, ImageVector> = mapOf(
        "Restaurant" to Icons.Filled.Restaurant,
        "DirectionsCar" to Icons.Filled.DirectionsCar,
        "ShoppingBag" to Icons.Filled.ShoppingBag,
        "Receipt" to Icons.Filled.Receipt,
        "SportsEsports" to Icons.Filled.SportsEsports,
        "Favorite" to Icons.Filled.Favorite,
        "MenuBook" to Icons.Filled.MenuBook,
        "AccountBalance" to Icons.Filled.AccountBalance,
        "MoreHoriz" to Icons.Filled.MoreHoriz,
        "AttachMoney" to Icons.Filled.AttachMoney,
        "CardGiftcard" to Icons.Filled.CardGiftcard,
        "Coffee" to Icons.Filled.Coffee,
        "FitnessCenter" to Icons.Filled.FitnessCenter,
        "Flight" to Icons.Filled.Flight,
        "Home" to Icons.Filled.Home,
        "LocalHospital" to Icons.Filled.LocalHospital,
        "Pets" to Icons.Filled.Pets,
        "Phone" to Icons.Filled.Phone,
        "Savings" to Icons.Filled.Savings,
        "Work" to Icons.Filled.Work,
    )

    fun get(name: String): ImageVector = icons[name] ?: Icons.Filled.MoreHoriz

    val allNames: List<String> = icons.keys.toList()
}
