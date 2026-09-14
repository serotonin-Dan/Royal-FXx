package com.example.royalfx.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.royalfx.data.dao.RoyalFxDao
import com.example.royalfx.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        WalletEntity::class,
        AssetEntity::class,
        TradePositionEntity::class,
        DepositRequestEntity::class,
        WithdrawalRequestEntity::class,
        SavingsPlanEntity::class,
        UserInvestmentEntity::class,
        TransactionEntity::class,
        NotificationEntity::class,
        PaymentMethodEntity::class,
        AdminAuditLogEntity::class,
        WatchlistEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RoyalFxDatabase : RoomDatabase() {

    abstract fun royalFxDao(): RoyalFxDao

    companion object {
        @Volatile
        private var INSTANCE: RoyalFxDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)): RoyalFxDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RoyalFxDatabase::class.java,
                    "royal_fx_database"
                )
                .addCallback(RoyalFxDatabaseCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class RoyalFxDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch {
                        DatabaseInitializer.populateInitialData(database.royalFxDao())
                    }
                }
            }
        }
    }
}
