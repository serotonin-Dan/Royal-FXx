package com.example.royalfx.data.repository

import com.example.royalfx.data.dao.RoyalFxDao
import com.example.royalfx.data.database.DatabaseInitializer
import com.example.royalfx.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

class RoyalFxRepository(private val dao: RoyalFxDao) {

    suspend fun ensureDatabaseSeeded() {
        val user = dao.getUserByEmail("alex.morgan@royalfx.com")
        if (user == null) {
            DatabaseInitializer.populateInitialData(dao)
        }
    }

    // --- Authentication ---
    suspend fun login(email: String, password: String): Result<UserEntity> {
        val trimmedEmail = email.trim().lowercase()
        val user = dao.getUserByEmail(trimmedEmail)
            ?: return Result.failure(Exception("Account not found with email: $email"))

        if (user.passwordHash != password.trim()) {
            return Result.failure(Exception("Invalid password. Please check your credentials."))
        }

        if (user.accountStatus == "Suspended") {
            return Result.failure(Exception("This account is suspended. Please contact Royal FX compliance."))
        }

        return Result.success(user)
    }

    suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<UserEntity> {
        val trimmedEmail = email.trim().lowercase()
        val existing = dao.getUserByEmail(trimmedEmail)
        if (existing != null) {
            return Result.failure(Exception("An account already exists with this email address."))
        }

        val userId = "user_" + UUID.randomUUID().toString().take(8)
        val newUser = UserEntity(
            id = userId,
            fullName = fullName.trim(),
            email = trimmedEmail,
            phoneNumber = phone.trim(),
            passwordHash = password.trim(),
            role = "USER",
            accountStatus = "Active",
            isDemoAccount = false,
            currency = "USD"
        )
        dao.insertUser(newUser)

        // Real Live Trading Account starts at $0.00 - No free gift on live account
        val liveWallet = WalletEntity(
            userId = userId,
            balance = 0.0,
            availableBalance = 0.0,
            lockedBalance = 0.0,
            tradingBalance = 0.0,
            currency = "USD"
        )
        dao.insertOrUpdateWallet(liveWallet)

        // Separate Demo Trading Account with $10,000 virtual paper funds for practice
        val demoWallet = WalletEntity(
            userId = "${userId}_demo",
            balance = 10000.0,
            availableBalance = 10000.0,
            lockedBalance = 0.0,
            tradingBalance = 0.0,
            currency = "USD"
        )
        dao.insertOrUpdateWallet(demoWallet)

        dao.insertNotification(
            NotificationEntity(
                id = "NOTIF-" + UUID.randomUUID().toString().take(6).uppercase(),
                userId = userId,
                title = "Live Account Activated ($0.00)",
                message = "Welcome to Royal FX! Your live account is now active with an opening balance of $0.00. Fund your account to start live trading, or switch to Demo mode to practice with $10,000 virtual funds.",
                type = "SYSTEM"
            )
        )

        return Result.success(newUser)
    }

    suspend fun resetDemoWallet(userId: String, targetAmount: Double = 10000.0) {
        val demoId = if (userId.endsWith("_demo")) userId else "${userId}_demo"
        val existing = dao.getWallet(demoId)
        val updated = (existing ?: WalletEntity(userId = demoId)).copy(
            balance = targetAmount,
            availableBalance = targetAmount,
            lockedBalance = 0.0,
            tradingBalance = 0.0,
            currency = "USD"
        )
        dao.insertOrUpdateWallet(updated)
        dao.insertTransaction(
            TransactionEntity(
                id = "TX-DEMO-" + UUID.randomUUID().toString().take(6).uppercase(),
                userId = demoId,
                type = "Adjustment",
                amount = targetAmount,
                status = "Completed",
                description = "Demo Virtual Balance Refill ($%,.2f USD)".format(targetAmount),
                referenceId = "DEMO-RESET"
            )
        )
    }

    suspend fun ensureDemoWalletExists(userId: String) {
        val demoId = if (userId.endsWith("_demo")) userId else "${userId}_demo"
        val existing = dao.getWallet(demoId)
        if (existing == null) {
            dao.insertOrUpdateWallet(
                WalletEntity(
                    userId = demoId,
                    balance = 10000.0,
                    availableBalance = 10000.0,
                    lockedBalance = 0.0,
                    tradingBalance = 0.0,
                    currency = "USD"
                )
            )
        }
    }

    suspend fun resetPassword(email: String, newPass: String): Result<Boolean> {
        val trimmedEmail = email.trim().lowercase()
        val user = dao.getUserByEmail(trimmedEmail)
            ?: return Result.failure(Exception("No account registered with $email"))
        val updated = user.copy(passwordHash = newPass.trim())
        dao.updateUser(updated)
        return Result.success(true)
    }

    suspend fun getUser(id: String): UserEntity? = dao.getUserById(id)
    fun getAllUsersFlow(): Flow<List<UserEntity>> = dao.getAllUsersFlow()
    fun getWalletFlow(userId: String): Flow<WalletEntity?> = dao.getWalletFlow(userId)

    // --- Assets ---
    fun getAllAssetsFlow(): Flow<List<AssetEntity>> = dao.getAllAssetsFlow()
    fun getAssetsByCategoryFlow(category: String): Flow<List<AssetEntity>> = dao.getAssetsByCategoryFlow(category)
    fun getAssetBySymbolFlow(symbol: String): Flow<AssetEntity?> = dao.getAssetBySymbolFlow(symbol)

    suspend fun simulateLiveTick() {
        val assets = dao.getAllAssetsFlow().firstOrNull() ?: return
        if (assets.isEmpty()) return

        val updated = assets.map { asset ->
            val volatility = when (asset.category) {
                "CRYPTO" -> 0.008
                "FOREX" -> 0.0008
                else -> 0.003
            }
            val deltaPercent = (Random.nextDouble(-1.0, 1.0) * volatility)
            val newPrice = (asset.price * (1.0 + deltaPercent))
            val roundedPrice = when {
                newPrice > 1000 -> (newPrice * 100).roundToInt() / 100.0
                newPrice > 1 -> (newPrice * 1000).roundToInt() / 1000.0
                else -> (newPrice * 10000).roundToInt() / 10000.0
            }
            val change = roundedPrice - (asset.price - asset.change24h)
            val changePercent = if (asset.price != 0.0) (change / asset.price) * 100 else 0.0
            asset.copy(
                price = roundedPrice,
                change24h = (change * 1000).roundToInt() / 1000.0,
                changePercent24h = (changePercent * 100).roundToInt() / 100.0
            )
        }
        dao.insertAssets(updated)
    }

    // --- Trading Operations ---
    fun getOpenPositionsFlow(userId: String): Flow<List<TradePositionEntity>> = dao.getOpenPositionsFlow(userId)
    fun getClosedTradesFlow(userId: String): Flow<List<TradePositionEntity>> = dao.getClosedTradesFlow(userId)
    fun getAllTradesFlow(): Flow<List<TradePositionEntity>> = dao.getAllTradesFlow()

    suspend fun placeTrade(
        userId: String,
        symbol: String,
        type: String, // "BUY" or "SELL"
        lotSize: Double,
        leverage: Int,
        stopLoss: Double?,
        takeProfit: Double?
    ): Result<TradePositionEntity> {
        val asset = dao.getAssetBySymbol(symbol)
            ?: return Result.failure(Exception("Asset $symbol not found"))
        val wallet = dao.getWallet(userId)
            ?: return Result.failure(Exception("Wallet not initialized"))

        val notionalValue = lotSize * asset.price * 100.0 // standardized contract scale
        val marginRequired = notionalValue / leverage

        if (wallet.availableBalance < marginRequired) {
            return Result.failure(
                Exception(
                    "Insufficient margin. Required: $%.2f, Available: $%.2f".format(marginRequired, wallet.availableBalance)
                )
            )
        }

        // Deduct margin from available balance, add to trading balance
        val updatedWallet = wallet.copy(
            availableBalance = wallet.availableBalance - marginRequired,
            tradingBalance = wallet.tradingBalance + marginRequired
        )
        dao.insertOrUpdateWallet(updatedWallet)

        val positionId = "POS-" + UUID.randomUUID().toString().take(7).uppercase()
        val position = TradePositionEntity(
            id = positionId,
            userId = userId,
            symbol = symbol,
            type = type,
            lotSize = lotSize,
            leverage = leverage,
            entryPrice = asset.price,
            currentPrice = asset.price,
            marginUsed = marginRequired,
            stopLoss = stopLoss,
            takeProfit = takeProfit,
            status = "OPEN",
            pnl = 0.0,
            openedAt = System.currentTimeMillis()
        )
        dao.insertTradePosition(position)

        // Log transaction
        dao.insertTransaction(
            TransactionEntity(
                id = "TX-" + UUID.randomUUID().toString().take(7).uppercase(),
                userId = userId,
                type = "Trade",
                amount = marginRequired,
                status = "Completed",
                description = "Open $type position $symbol ($lotSize lots @ $%.4f x${leverage})".format(asset.price),
                referenceId = positionId
            )
        )

        dao.insertNotification(
            NotificationEntity(
                id = "NOTIF-" + UUID.randomUUID().toString().take(6).uppercase(),
                userId = userId,
                title = "Trade Executed",
                message = "Opened $type $symbol @ $%.4f with margin $%.2f".format(asset.price, marginRequired),
                type = "TRADE"
            )
        )

        return Result.success(position)
    }

    suspend fun closePosition(positionId: String): Result<Double> {
        val position = dao.getTradePositionById(positionId)
            ?: return Result.failure(Exception("Position not found"))
        if (position.status != "OPEN") {
            return Result.failure(Exception("Position is already closed"))
        }

        val asset = dao.getAssetBySymbol(position.symbol)
        val currentMarketPrice = asset?.price ?: position.currentPrice

        // Calculate P/L based on BUY/SELL and Leverage
        val priceDiff = if (position.type == "BUY") {
            currentMarketPrice - position.entryPrice
        } else {
            position.entryPrice - currentMarketPrice
        }
        val pnl = (priceDiff / position.entryPrice) * position.marginUsed * position.leverage

        val closedPosition = position.copy(
            status = "CLOSED",
            exitPrice = currentMarketPrice,
            currentPrice = currentMarketPrice,
            pnl = pnl,
            closedAt = System.currentTimeMillis()
        )
        dao.updateTradePosition(closedPosition)

        // Update user wallet: release margin, add P/L to total & available balance
        val wallet = dao.getWallet(position.userId)
        if (wallet != null) {
            val updatedWallet = wallet.copy(
                balance = wallet.balance + pnl,
                availableBalance = wallet.availableBalance + position.marginUsed + pnl,
                tradingBalance = (wallet.tradingBalance - position.marginUsed).coerceAtLeast(0.0)
            )
            dao.insertOrUpdateWallet(updatedWallet)
        }

        // Record Transaction
        dao.insertTransaction(
            TransactionEntity(
                id = "TX-" + UUID.randomUUID().toString().take(7).uppercase(),
                userId = position.userId,
                type = "Trade",
                amount = pnl,
                status = "Completed",
                description = "Closed ${position.type} ${position.symbol} @ $%.4f (P/L: %s$%.2f)".format(
                    currentMarketPrice,
                    if (pnl >= 0) "+" else "",
                    pnl
                ),
                referenceId = positionId
            )
        )

        // Notification
        dao.insertNotification(
            NotificationEntity(
                id = "NOTIF-" + UUID.randomUUID().toString().take(6).uppercase(),
                userId = position.userId,
                title = if (pnl >= 0) "Trade Closed with Profit" else "Trade Closed with Loss",
                message = "${position.symbol} position closed. Net P/L: %s$%.2f".format(
                    if (pnl >= 0) "+" else "",
                    pnl
                ),
                type = "TRADE"
            )
        )

        return Result.success(pnl)
    }

    // --- Deposits ---
    fun getUserDepositsFlow(userId: String): Flow<List<DepositRequestEntity>> = dao.getUserDepositsFlow(userId)
    fun getAllDepositsFlow(): Flow<List<DepositRequestEntity>> = dao.getAllDepositsFlow()
    fun getPendingDepositsFlow(): Flow<List<DepositRequestEntity>> = dao.getPendingDepositsFlow()

    suspend fun submitDeposit(
        userId: String,
        amount: Double,
        paymentMethodName: String,
        proofNote: String
    ): Result<DepositRequestEntity> {
        val user = dao.getUserById(userId)
            ?: return Result.failure(Exception("User not found"))
        if (amount <= 0) {
            return Result.failure(Exception("Deposit amount must be greater than zero"))
        }

        val depositId = "DEP-" + UUID.randomUUID().toString().take(7).uppercase()
        val refNumber = "RFX-REF-" + Random.nextInt(100000, 999999)

        val deposit = DepositRequestEntity(
            id = depositId,
            userId = userId,
            userEmail = user.email,
            userName = user.fullName,
            amount = amount,
            paymentMethodName = paymentMethodName,
            referenceNumber = refNumber,
            proofNote = proofNote,
            status = "Pending",
            createdAt = System.currentTimeMillis()
        )
        dao.insertDeposit(deposit)

        // Transaction pending
        dao.insertTransaction(
            TransactionEntity(
                id = "TX-" + UUID.randomUUID().toString().take(7).uppercase(),
                userId = userId,
                type = "Deposit",
                amount = amount,
                status = "Pending",
                description = "Deposit via $paymentMethodName (Ref: $refNumber)",
                referenceId = depositId
            )
        )

        dao.insertNotification(
            NotificationEntity(
                id = "NOTIF-" + UUID.randomUUID().toString().take(6).uppercase(),
                userId = userId,
                title = "Deposit Pending Review",
                message = "Your deposit request for $%.2f via %s is being verified by Royal FX clearing.".format(amount, paymentMethodName),
                type = "DEPOSIT"
            )
        )

        return Result.success(deposit)
    }

    suspend fun approveDeposit(depositId: String, adminEmail: String, note: String? = null): Result<Boolean> {
        val deposit = dao.getDepositById(depositId)
            ?: return Result.failure(Exception("Deposit request not found"))
        if (deposit.status != "Pending") {
            return Result.failure(Exception("Deposit is already ${deposit.status}"))
        }

        val updated = deposit.copy(
            status = "Approved",
            adminNote = note ?: "Approved by Royal FX Treasury",
            processedAt = System.currentTimeMillis()
        )
        dao.updateDeposit(updated)

        // Credit user wallet
        val wallet = dao.getWallet(deposit.userId) ?: WalletEntity(userId = deposit.userId)
        val newBalance = wallet.balance + deposit.amount
        val newAvailable = wallet.availableBalance + deposit.amount
        dao.insertOrUpdateWallet(
            wallet.copy(
                balance = newBalance,
                availableBalance = newAvailable
            )
        )

        // Record completed transaction
        dao.insertTransaction(
            TransactionEntity(
                id = "TX-" + UUID.randomUUID().toString().take(7).uppercase(),
                userId = deposit.userId,
                type = "Deposit",
                amount = deposit.amount,
                status = "Completed",
                description = "Deposit Approved: $%.2f via %s".format(deposit.amount, deposit.paymentMethodName),
                referenceId = depositId
            )
        )

        // Notify user
        dao.insertNotification(
            NotificationEntity(
                id = "NOTIF-" + UUID.randomUUID().toString().take(6).uppercase(),
                userId = deposit.userId,
                title = "Deposit Approved",
                message = "Your deposit of $%.2f has been approved and added to your balance.".format(deposit.amount),
                type = "DEPOSIT"
            )
        )

        // Audit Log
        dao.insertAuditLog(
            AdminAuditLogEntity(
                id = "LOG-" + UUID.randomUUID().toString().take(6).uppercase(),
                adminEmail = adminEmail,
                action = "Deposit Approved",
                targetUserId = deposit.userId,
                referenceId = depositId,
                details = "Approved deposit of $%.2f for %s".format(deposit.amount, deposit.userEmail)
            )
        )

        return Result.success(true)
    }

    suspend fun rejectDeposit(depositId: String, adminEmail: String, note: String): Result<Boolean> {
        val deposit = dao.getDepositById(depositId)
            ?: return Result.failure(Exception("Deposit request not found"))

        val updated = deposit.copy(
            status = "Rejected",
            adminNote = note,
            processedAt = System.currentTimeMillis()
        )
        dao.updateDeposit(updated)

        dao.insertTransaction(
            TransactionEntity(
                id = "TX-" + UUID.randomUUID().toString().take(7).uppercase(),
                userId = deposit.userId,
                type = "Deposit",
                amount = deposit.amount,
                status = "Rejected",
                description = "Deposit Rejected: $note",
                referenceId = depositId
            )
        )

        dao.insertNotification(
            NotificationEntity(
                id = "NOTIF-" + UUID.randomUUID().toString().take(6).uppercase(),
                userId = deposit.userId,
                title = "Deposit Rejected",
                message = "Your deposit of $%.2f was rejected. Reason: %s".format(deposit.amount, note),
                type = "DEPOSIT"
            )
        )

        dao.insertAuditLog(
            AdminAuditLogEntity(
                id = "LOG-" + UUID.randomUUID().toString().take(6).uppercase(),
                adminEmail = adminEmail,
                action = "Deposit Rejected",
                targetUserId = deposit.userId,
                referenceId = depositId,
                details = "Rejected deposit $depositId. Reason: $note"
            )
        )

        return Result.success(true)
    }

    // --- Withdrawals ---
    fun getUserWithdrawalsFlow(userId: String): Flow<List<WithdrawalRequestEntity>> = dao.getUserWithdrawalsFlow(userId)
    fun getAllWithdrawalsFlow(): Flow<List<WithdrawalRequestEntity>> = dao.getAllWithdrawalsFlow()
    fun getPendingWithdrawalsFlow(): Flow<List<WithdrawalRequestEntity>> = dao.getPendingWithdrawalsFlow()

    suspend fun submitWithdrawal(
        userId: String,
        amount: Double,
        method: String,
        destinationDetails: String
    ): Result<WithdrawalRequestEntity> {
        val user = dao.getUserById(userId)
            ?: return Result.failure(Exception("User not found"))
        val wallet = dao.getWallet(userId)
            ?: return Result.failure(Exception("Wallet not found"))

        if (amount <= 0) {
            return Result.failure(Exception("Withdrawal amount must be greater than zero"))
        }

        if (wallet.availableBalance < amount) {
            return Result.failure(
                Exception(
                    "Insufficient available balance. Available: $%.2f, Requested: $%.2f".format(wallet.availableBalance, amount)
                )
            )
        }

        // Place on hold from available balance
        dao.insertOrUpdateWallet(
            wallet.copy(
                availableBalance = wallet.availableBalance - amount
            )
        )

        val withdrawalId = "WTH-" + UUID.randomUUID().toString().take(7).uppercase()
        val withdrawal = WithdrawalRequestEntity(
            id = withdrawalId,
            userId = userId,
            userEmail = user.email,
            userName = user.fullName,
            amount = amount,
            withdrawalMethod = method,
            destinationDetails = destinationDetails,
            status = "Pending",
            createdAt = System.currentTimeMillis()
        )
        dao.insertWithdrawal(withdrawal)

        dao.insertTransaction(
            TransactionEntity(
                id = "TX-" + UUID.randomUUID().toString().take(7).uppercase(),
                userId = userId,
                type = "Withdrawal",
                amount = amount,
                status = "Pending",
                description = "Withdrawal via $method to $destinationDetails",
                referenceId = withdrawalId
            )
        )

        dao.insertNotification(
            NotificationEntity(
                id = "NOTIF-" + UUID.randomUUID().toString().take(6).uppercase(),
                userId = userId,
                title = "Withdrawal Request Received",
                message = "Your withdrawal request of $%.2f has been received and is in compliance queue.".format(amount),
                type = "WITHDRAWAL"
            )
        )

        return Result.success(withdrawal)
    }

    suspend fun approveWithdrawal(withdrawalId: String, adminEmail: String, note: String? = null): Result<Boolean> {
        val withdrawal = dao.getWithdrawalById(withdrawalId)
            ?: return Result.failure(Exception("Withdrawal request not found"))
        if (withdrawal.status != "Pending") {
            return Result.failure(Exception("Withdrawal is already ${withdrawal.status}"))
        }

        val updated = withdrawal.copy(
            status = "Approved",
            adminNote = note ?: "Approved by Compliance",
            processedAt = System.currentTimeMillis()
        )
        dao.updateWithdrawal(updated)

        // Deduct from total balance (already taken out of available balance upon request)
        val wallet = dao.getWallet(withdrawal.userId)
        if (wallet != null) {
            dao.insertOrUpdateWallet(
                wallet.copy(
                    balance = (wallet.balance - withdrawal.amount).coerceAtLeast(0.0)
                )
            )
        }

        dao.insertTransaction(
            TransactionEntity(
                id = "TX-" + UUID.randomUUID().toString().take(7).uppercase(),
                userId = withdrawal.userId,
                type = "Withdrawal",
                amount = withdrawal.amount,
                status = "Completed",
                description = "Withdrawal Dispatched: $%.2f via %s".format(withdrawal.amount, withdrawal.withdrawalMethod),
                referenceId = withdrawalId
            )
        )

        dao.insertNotification(
            NotificationEntity(
                id = "NOTIF-" + UUID.randomUUID().toString().take(6).uppercase(),
                userId = withdrawal.userId,
                title = "Withdrawal Completed",
                message = "Your withdrawal of $%.2f has been approved and dispatched.".format(withdrawal.amount),
                type = "WITHDRAWAL"
            )
        )

        dao.insertAuditLog(
            AdminAuditLogEntity(
                id = "LOG-" + UUID.randomUUID().toString().take(6).uppercase(),
                adminEmail = adminEmail,
                action = "Withdrawal Approved",
                targetUserId = withdrawal.userId,
                referenceId = withdrawalId,
                details = "Approved withdrawal $withdrawalId for $%.2f".format(withdrawal.amount)
            )
        )

        return Result.success(true)
    }

    suspend fun rejectWithdrawal(withdrawalId: String, adminEmail: String, note: String): Result<Boolean> {
        val withdrawal = dao.getWithdrawalById(withdrawalId)
            ?: return Result.failure(Exception("Withdrawal request not found"))

        val updated = withdrawal.copy(
            status = "Rejected",
            adminNote = note,
            processedAt = System.currentTimeMillis()
        )
        dao.updateWithdrawal(updated)

        // Refund the on-hold amount back to available balance
        val wallet = dao.getWallet(withdrawal.userId)
        if (wallet != null) {
            dao.insertOrUpdateWallet(
                wallet.copy(
                    availableBalance = wallet.availableBalance + withdrawal.amount
                )
            )
        }

        dao.insertTransaction(
            TransactionEntity(
                id = "TX-" + UUID.randomUUID().toString().take(7).uppercase(),
                userId = withdrawal.userId,
                type = "Withdrawal",
                amount = withdrawal.amount,
                status = "Rejected",
                description = "Withdrawal Rejected: $note",
                referenceId = withdrawalId
            )
        )

        dao.insertNotification(
            NotificationEntity(
                id = "NOTIF-" + UUID.randomUUID().toString().take(6).uppercase(),
                userId = withdrawal.userId,
                title = "Withdrawal Rejected",
                message = "Your withdrawal of $%.2f was rejected. Reason: %s (Funds restored to available balance)".format(withdrawal.amount, note),
                type = "WITHDRAWAL"
            )
        )

        dao.insertAuditLog(
            AdminAuditLogEntity(
                id = "LOG-" + UUID.randomUUID().toString().take(6).uppercase(),
                adminEmail = adminEmail,
                action = "Withdrawal Rejected",
                targetUserId = withdrawal.userId,
                referenceId = withdrawalId,
                details = "Rejected withdrawal $withdrawalId. Reason: $note"
            )
        )

        return Result.success(true)
    }

    // --- Savings / Investments ---
    fun getAllSavingsPlansFlow(): Flow<List<SavingsPlanEntity>> = dao.getAllSavingsPlansFlow()
    fun getActiveSavingsPlansFlow(): Flow<List<SavingsPlanEntity>> = dao.getActiveSavingsPlansFlow()
    fun getUserInvestmentsFlow(userId: String): Flow<List<UserInvestmentEntity>> = dao.getUserInvestmentsFlow(userId)
    fun getAllInvestmentsFlow(): Flow<List<UserInvestmentEntity>> = dao.getAllInvestmentsFlow()

    suspend fun createInvestment(
        userId: String,
        plan: SavingsPlanEntity,
        amount: Double
    ): Result<UserInvestmentEntity> {
        val wallet = dao.getWallet(userId)
            ?: return Result.failure(Exception("Wallet not found"))

        if (amount < plan.minAmount || amount > plan.maxAmount) {
            return Result.failure(
                Exception(
                    "Amount must be between $%.2f and $%.2f for %s".format(plan.minAmount, plan.maxAmount, plan.name)
                )
            )
        }

        if (wallet.availableBalance < amount) {
            return Result.failure(
                Exception("Insufficient available balance. Available: $%.2f, Required: $%.2f".format(wallet.availableBalance, amount))
            )
        }

        val projectedReturn = amount * (plan.demonstrationRate / 100.0)
        val totalProjected = amount + projectedReturn

        // Lock funds
        dao.insertOrUpdateWallet(
            wallet.copy(
                availableBalance = wallet.availableBalance - amount,
                lockedBalance = wallet.lockedBalance + amount
            )
        )

        val investmentId = "INV-" + UUID.randomUUID().toString().take(7).uppercase()
        val now = System.currentTimeMillis()
        val durationMillis = plan.durationDays * 24L * 3600L * 1000L

        val investment = UserInvestmentEntity(
            id = investmentId,
            userId = userId,
            planId = plan.id,
            planName = plan.name,
            amount = amount,
            demonstrationRate = plan.demonstrationRate,
            projectedReturn = projectedReturn,
            totalProjectedAmount = totalProjected,
            status = "ACTIVE",
            startDate = now,
            endDate = now + durationMillis
        )
        dao.insertInvestment(investment)

        dao.insertTransaction(
            TransactionEntity(
                id = "TX-" + UUID.randomUUID().toString().take(7).uppercase(),
                userId = userId,
                type = "Investment",
                amount = amount,
                status = "Completed",
                description = "Subscribed to ${plan.name} (${plan.demonstrationRate.toInt()}%% yield, ${plan.durationDays}d)",
                referenceId = investmentId
            )
        )

        dao.insertNotification(
            NotificationEntity(
                id = "NOTIF-" + UUID.randomUUID().toString().take(6).uppercase(),
                userId = userId,
                title = "Investment Activated",
                message = "Successfully placed $%.2f in %s. Projected return: $%.2f".format(amount, plan.name, projectedReturn),
                type = "INVESTMENT"
            )
        )

        return Result.success(investment)
    }

    suspend fun claimInvestmentYield(investment: UserInvestmentEntity): Result<Double> {
        if (investment.status != "ACTIVE") {
            return Result.failure(Exception("Investment is already settled"))
        }

        val updated = investment.copy(status = "COMPLETED")
        dao.updateInvestment(updated)

        // Release locked funds and add return to balance
        val wallet = dao.getWallet(investment.userId)
        if (wallet != null) {
            dao.insertOrUpdateWallet(
                wallet.copy(
                    balance = wallet.balance + investment.projectedReturn,
                    availableBalance = wallet.availableBalance + investment.totalProjectedAmount,
                    lockedBalance = (wallet.lockedBalance - investment.amount).coerceAtLeast(0.0)
                )
            )
        }

        dao.insertTransaction(
            TransactionEntity(
                id = "TX-" + UUID.randomUUID().toString().take(7).uppercase(),
                userId = investment.userId,
                type = "Return",
                amount = investment.totalProjectedAmount,
                status = "Completed",
                description = "Settled ${investment.planName}: Capital + Return ($%.2f yield)".format(investment.projectedReturn),
                referenceId = investment.id
            )
        )

        dao.insertNotification(
            NotificationEntity(
                id = "NOTIF-" + UUID.randomUUID().toString().take(6).uppercase(),
                userId = investment.userId,
                title = "Investment Yield Settled",
                message = "Your ${investment.planName} returned $%.2f ($%.2f profit) to your wallet.".format(
                    investment.totalProjectedAmount,
                    investment.projectedReturn
                ),
                type = "INVESTMENT"
            )
        )

        return Result.success(investment.projectedReturn)
    }

    // --- Transactions & Notifications ---
    fun getUserTransactionsFlow(userId: String): Flow<List<TransactionEntity>> = dao.getUserTransactionsFlow(userId)
    fun getAllTransactionsFlow(): Flow<List<TransactionEntity>> = dao.getAllTransactionsFlow()

    fun getUserNotificationsFlow(userId: String): Flow<List<NotificationEntity>> = dao.getUserNotificationsFlow(userId)
    fun getUnreadNotificationsCountFlow(userId: String): Flow<Int> = dao.getUnreadNotificationsCountFlow(userId)
    suspend fun markAllNotificationsAsRead(userId: String) = dao.markAllNotificationsAsRead(userId)

    // --- Payment Methods ---
    fun getAllPaymentMethodsFlow(): Flow<List<PaymentMethodEntity>> = dao.getAllPaymentMethodsFlow()
    fun getActivePaymentMethodsFlow(): Flow<List<PaymentMethodEntity>> = dao.getActivePaymentMethodsFlow()
    suspend fun savePaymentMethod(method: PaymentMethodEntity) = dao.insertPaymentMethod(method)

    // --- Audit Logs ---
    fun getAllAuditLogsFlow(): Flow<List<AdminAuditLogEntity>> = dao.getAllAuditLogsFlow()
    suspend fun addAuditLog(log: AdminAuditLogEntity) = dao.insertAuditLog(log)

    // --- Watchlist ---
    fun getUserWatchlistFlow(userId: String): Flow<List<WatchlistEntity>> = dao.getUserWatchlistFlow(userId)
    suspend fun toggleWatchlist(userId: String, symbol: String) {
        val list = dao.getUserWatchlistFlow(userId).firstOrNull() ?: emptyList()
        val exists = list.any { it.symbol == symbol }
        if (exists) {
            dao.removeWatchlistItem(userId, symbol)
        } else {
            dao.insertWatchlistItem(WatchlistEntity(userId, symbol))
        }
    }

    // --- Admin Management ---
    suspend fun updateUserStatus(userId: String, newStatus: String, adminEmail: String) {
        val user = dao.getUserById(userId) ?: return
        dao.updateUser(user.copy(accountStatus = newStatus))
        dao.insertAuditLog(
            AdminAuditLogEntity(
                id = "LOG-" + UUID.randomUUID().toString().take(6).uppercase(),
                adminEmail = adminEmail,
                action = "User Status Updated",
                targetUserId = userId,
                referenceId = userId,
                details = "Changed account status of ${user.email} to $newStatus"
            )
        )
    }

    suspend fun saveAsset(asset: AssetEntity, adminEmail: String) {
        dao.insertAsset(asset)
        dao.insertAuditLog(
            AdminAuditLogEntity(
                id = "LOG-" + UUID.randomUUID().toString().take(6).uppercase(),
                adminEmail = adminEmail,
                action = "Asset Updated",
                targetUserId = null,
                referenceId = asset.symbol,
                details = "Updated asset ${asset.symbol} price: $%.4f".format(asset.price)
            )
        )
    }

    suspend fun saveSavingsPlan(plan: SavingsPlanEntity, adminEmail: String) {
        dao.insertSavingsPlan(plan)
        dao.insertAuditLog(
            AdminAuditLogEntity(
                id = "LOG-" + UUID.randomUUID().toString().take(6).uppercase(),
                adminEmail = adminEmail,
                action = "Savings Plan Modified",
                targetUserId = null,
                referenceId = plan.id,
                details = "Modified plan ${plan.name} (${plan.demonstrationRate}%% rate)"
            )
        )
    }

    suspend fun broadcastNotification(title: String, message: String, targetUserId: String, adminEmail: String) {
        val notifId = "NOTIF-BC-" + UUID.randomUUID().toString().take(6).uppercase()
        dao.insertNotification(
            NotificationEntity(
                id = notifId,
                userId = targetUserId,
                title = title,
                message = message,
                type = "SYSTEM"
            )
        )
        dao.insertAuditLog(
            AdminAuditLogEntity(
                id = "LOG-" + UUID.randomUUID().toString().take(6).uppercase(),
                adminEmail = adminEmail,
                action = "Notification Broadcast",
                targetUserId = targetUserId,
                referenceId = notifId,
                details = "Sent message: '$title' to $targetUserId"
            )
        )
    }
}
