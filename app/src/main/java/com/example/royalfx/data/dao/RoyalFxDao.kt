package com.example.royalfx.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.royalfx.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RoyalFxDao {

    // Users
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    // Wallets
    @Query("SELECT * FROM wallets WHERE userId = :userId LIMIT 1")
    fun getWalletFlow(userId: String): Flow<WalletEntity?>

    @Query("SELECT * FROM wallets WHERE userId = :userId LIMIT 1")
    suspend fun getWallet(userId: String): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateWallet(wallet: WalletEntity)

    // Assets
    @Query("SELECT * FROM assets ORDER BY symbol ASC")
    fun getAllAssetsFlow(): Flow<List<AssetEntity>>

    @Query("SELECT * FROM assets WHERE category = :category ORDER BY symbol ASC")
    fun getAssetsByCategoryFlow(category: String): Flow<List<AssetEntity>>

    @Query("SELECT * FROM assets WHERE symbol = :symbol LIMIT 1")
    suspend fun getAssetBySymbol(symbol: String): AssetEntity?

    @Query("SELECT * FROM assets WHERE symbol = :symbol LIMIT 1")
    fun getAssetBySymbolFlow(symbol: String): Flow<AssetEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAsset(asset: AssetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssets(assets: List<AssetEntity>)

    @Update
    suspend fun updateAsset(asset: AssetEntity)

    @Query("DELETE FROM assets WHERE symbol = :symbol")
    suspend fun deleteAsset(symbol: String)

    // Trade Positions
    @Query("SELECT * FROM trade_positions WHERE userId = :userId AND status = 'OPEN' ORDER BY openedAt DESC")
    fun getOpenPositionsFlow(userId: String): Flow<List<TradePositionEntity>>

    @Query("SELECT * FROM trade_positions WHERE userId = :userId AND status = 'CLOSED' ORDER BY closedAt DESC")
    fun getClosedTradesFlow(userId: String): Flow<List<TradePositionEntity>>

    @Query("SELECT * FROM trade_positions ORDER BY openedAt DESC")
    fun getAllTradesFlow(): Flow<List<TradePositionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTradePosition(position: TradePositionEntity)

    @Update
    suspend fun updateTradePosition(position: TradePositionEntity)

    @Query("SELECT * FROM trade_positions WHERE id = :id LIMIT 1")
    suspend fun getTradePositionById(id: String): TradePositionEntity?

    // Deposits
    @Query("SELECT * FROM deposit_requests WHERE userId = :userId ORDER BY createdAt DESC")
    fun getUserDepositsFlow(userId: String): Flow<List<DepositRequestEntity>>

    @Query("SELECT * FROM deposit_requests ORDER BY createdAt DESC")
    fun getAllDepositsFlow(): Flow<List<DepositRequestEntity>>

    @Query("SELECT * FROM deposit_requests WHERE status = 'Pending' ORDER BY createdAt DESC")
    fun getPendingDepositsFlow(): Flow<List<DepositRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeposit(deposit: DepositRequestEntity)

    @Update
    suspend fun updateDeposit(deposit: DepositRequestEntity)

    @Query("SELECT * FROM deposit_requests WHERE id = :id LIMIT 1")
    suspend fun getDepositById(id: String): DepositRequestEntity?

    // Withdrawals
    @Query("SELECT * FROM withdrawal_requests WHERE userId = :userId ORDER BY createdAt DESC")
    fun getUserWithdrawalsFlow(userId: String): Flow<List<WithdrawalRequestEntity>>

    @Query("SELECT * FROM withdrawal_requests ORDER BY createdAt DESC")
    fun getAllWithdrawalsFlow(): Flow<List<WithdrawalRequestEntity>>

    @Query("SELECT * FROM withdrawal_requests WHERE status = 'Pending' ORDER BY createdAt DESC")
    fun getPendingWithdrawalsFlow(): Flow<List<WithdrawalRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWithdrawal(withdrawal: WithdrawalRequestEntity)

    @Update
    suspend fun updateWithdrawal(withdrawal: WithdrawalRequestEntity)

    @Query("SELECT * FROM withdrawal_requests WHERE id = :id LIMIT 1")
    suspend fun getWithdrawalById(id: String): WithdrawalRequestEntity?

    // Savings Plans
    @Query("SELECT * FROM savings_plans ORDER BY demonstrationRate ASC")
    fun getAllSavingsPlansFlow(): Flow<List<SavingsPlanEntity>>

    @Query("SELECT * FROM savings_plans WHERE isActive = 1 ORDER BY demonstrationRate ASC")
    fun getActiveSavingsPlansFlow(): Flow<List<SavingsPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsPlan(plan: SavingsPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsPlans(plans: List<SavingsPlanEntity>)

    @Update
    suspend fun updateSavingsPlan(plan: SavingsPlanEntity)

    // User Investments
    @Query("SELECT * FROM user_investments WHERE userId = :userId ORDER BY startDate DESC")
    fun getUserInvestmentsFlow(userId: String): Flow<List<UserInvestmentEntity>>

    @Query("SELECT * FROM user_investments ORDER BY startDate DESC")
    fun getAllInvestmentsFlow(): Flow<List<UserInvestmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvestment(investment: UserInvestmentEntity)

    @Update
    suspend fun updateInvestment(investment: UserInvestmentEntity)

    // Transactions
    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY date DESC")
    fun getUserTransactionsFlow(userId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactionsFlow(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    // Notifications
    @Query("SELECT * FROM notifications WHERE userId = :userId OR userId = 'ALL' ORDER BY timestamp DESC")
    fun getUserNotificationsFlow(userId: String): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE (userId = :userId OR userId = 'ALL') AND isRead = 0")
    fun getUnreadNotificationsCountFlow(userId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId OR userId = 'ALL'")
    suspend fun markAllNotificationsAsRead(userId: String)

    // Payment Methods
    @Query("SELECT * FROM payment_methods ORDER BY id ASC")
    fun getAllPaymentMethodsFlow(): Flow<List<PaymentMethodEntity>>

    @Query("SELECT * FROM payment_methods WHERE status = 'Active' ORDER BY id ASC")
    fun getActivePaymentMethodsFlow(): Flow<List<PaymentMethodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentMethod(method: PaymentMethodEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentMethods(methods: List<PaymentMethodEntity>)

    @Update
    suspend fun updatePaymentMethod(method: PaymentMethodEntity)

    // Audit Logs
    @Query("SELECT * FROM admin_audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogsFlow(): Flow<List<AdminAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AdminAuditLogEntity)

    // Watchlist
    @Query("SELECT * FROM watchlists WHERE userId = :userId")
    fun getUserWatchlistFlow(userId: String): Flow<List<WatchlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlistItem(item: WatchlistEntity)

    @Query("DELETE FROM watchlists WHERE userId = :userId AND symbol = :symbol")
    suspend fun removeWatchlistItem(userId: String, symbol: String)
}
