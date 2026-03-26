package com.spendnote.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.spendnote.data.dao.CategoryDao
import com.spendnote.data.dao.TransactionDao
import com.spendnote.data.model.Category
import com.spendnote.data.model.Transaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Category::class, Transaction::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "spendnote.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            getInstance(context).categoryDao().insertAll(defaultCategories())
                        }
                    }
                })
                .build()
        }

        private fun defaultCategories(): List<Category> = listOf(
            Category(name = "Food & Drink", iconName = "Restaurant", colorHex = "#FF6B6B"),
            Category(name = "Transport", iconName = "DirectionsCar", colorHex = "#4ECDC4"),
            Category(name = "Shopping", iconName = "ShoppingBag", colorHex = "#45B7D1"),
            Category(name = "Bills", iconName = "Receipt", colorHex = "#96CEB4"),
            Category(name = "Entertainment", iconName = "SportsEsports", colorHex = "#FFEAA7"),
            Category(name = "Health", iconName = "Favorite", colorHex = "#DDA0DD"),
            Category(name = "Education", iconName = "MenuBook", colorHex = "#98D8C8"),
            Category(name = "Salary", iconName = "AccountBalance", colorHex = "#7ED321"),
            Category(name = "Other", iconName = "MoreHoriz", colorHex = "#B0BEC5"),
        )
    }
}
