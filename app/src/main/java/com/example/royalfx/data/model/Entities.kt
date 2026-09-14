package com.example.royalfx.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val passwordHash: String,
    val role: String = "USER", // "USER" or "ADMIN"
    val accountStatus: String = "Active", // "Active", "Suspended", "Pending"
    val isDemoAccount: Boolean = false,
    val currency: String = "USD",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey val userId: String,
    val balance: Double = 0.0,
    val availableBalance: Double = 0.0,
    val lockedBalance: Double = 0.0,
    val tradingBalance: Double = 0.0,
    val currency: String = "USD"
)

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey val symbol: String,
    val name: String,
    val category: String, // "FOREX", "CRYPTO", "STOCKS"
    val price: Double,
    val change24h: Double,
    val changePercent24h: Double,
    val high24h: Double,
    val low24h: Double,
    val spread: Double,
    val status: String = "Active",
    val priceHistoryJson: String = ""
) {
    val spreadPips: Double get() = spread
}

@Entity(tableName = "trade_positions")
data class TradePositionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val symbol: String,
    val type: String, // "BUY", "SELL"
    val lotSize: Double,
    val leverage: Int,
    val entryPrice: Double,
    val currentPrice: Double,
    val exitPrice: Double? = null,
    val marginUsed: Double,
    val stopLoss: Double? = null,
    val takeProfit: Double? = null,
    val status: String = "OPEN", // "OPEN", "CLOSED", "PENDING"
    val pnl: Double = 0.0,
    val openedAt: Long = System.currentTimeMillis(),
    val closedAt: Long? = null
)

@Entity(tableName = "deposit_requests")
data class DepositRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userEmail: String,
    val userName: String,
    val amount: Double,
    val paymentMethodName: String,
    val referenceNumber: String,
    val proofNote: String = "",
    val status: String = "Pending", // "Pending", "Approved", "Rejected"
    val adminNote: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val processedAt: Long? = null
)

@Entity(tableName = "withdrawal_requests")
data class WithdrawalRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userEmail: String,
    val userName: String,
    val amount: Double,
    val withdrawalMethod: String,
    val destinationDetails: String,
    val status: String = "Pending", // "Pending", "Approved", "Rejected"
    val adminNote: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val processedAt: Long? = null
)

@Entity(tableName = "savings_plans")
data class SavingsPlanEntity(
    @PrimaryKey val id: String,
    val name: String,
    val demonstrationRate: Double,
    val minAmount: Double,
    val maxAmount: Double,
    val durationDays: Int,
    val description: String,
    val isActive: Boolean = true
)

@Entity(tableName = "user_investments")
data class UserInvestmentEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val planId: String,
    val planName: String,
    val amount: Double,
    val demonstrationRate: Double,
    val projectedReturn: Double,
    val totalProjectedAmount: Double,
    val status: String = "ACTIVE", // "ACTIVE", "COMPLETED", "CANCELLED"
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: String, // "Deposit", "Withdrawal", "Trade", "Investment", "Return", "Adjustment"
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val status: String = "Pending", // "Pending", "Approved", "Rejected", "Completed"
    val description: String,
    val referenceId: String = ""
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String, // or "ALL"
    val title: String,
    val message: String,
    val type: String, // "DEPOSIT", "WITHDRAWAL", "TRADE", "INVESTMENT", "SYSTEM"
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) {
    val createdAt: Long get() = timestamp
}

@Entity(tableName = "payment_methods")
data class PaymentMethodEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // "Bank Transfer", "Card", "Mobile Payment", "Crypto", "Wire"
    val description: String,
    val instructions: String,
    val referenceInfo: String,
    val status: String = "Active"
) {
    val type: String get() = category
    val accountNumber: String? get() = referenceInfo.ifBlank { null }
}

@Entity(tableName = "admin_audit_logs")
data class AdminAuditLogEntity(
    @PrimaryKey val id: String,
    val adminEmail: String,
    val action: String,
    val targetUserId: String? = null,
    val referenceId: String? = null,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "watchlists", primaryKeys = ["userId", "symbol"])
data class WatchlistEntity(
    val userId: String,
    val symbol: String,
    val addedAt: Long = System.currentTimeMillis()
)
