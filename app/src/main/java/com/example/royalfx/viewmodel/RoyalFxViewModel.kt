package com.example.royalfx.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.royalfx.data.database.RoyalFxDatabase
import com.example.royalfx.data.model.*
import com.example.royalfx.data.repository.RoyalFxRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class RoyalFxViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RoyalFxRepository

    // Current Session
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // Navigation and UI state
    private val _currentRoute = MutableStateFlow("landing")
    val currentRoute: StateFlow<String> = _currentRoute.asStateFlow()

    private val _isAdminMode = MutableStateFlow(false)
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    init {
        val database = RoyalFxDatabase.getDatabase(application, viewModelScope)
        repository = RoyalFxRepository(database.royalFxDao())

        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureDatabaseSeeded()
            // By default log into the realistic demo account so the user can explore immediately
            val demoUser = repository.getUser("user_demo_01")
            _currentUser.value = demoUser

            // Start live market price ticker loop
            startMarketPriceTicker()
        }
    }

    private fun startMarketPriceTicker() {
        viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                delay(3000)
                try {
                    repository.simulateLiveTick()
                } catch (e: Exception) {
                    // ignore ticker errors
                }
            }
        }
    }

    // --- User-specific Flows ---
    val userWallet: StateFlow<WalletEntity?> = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getWalletFlow(user.id) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val openPositions: StateFlow<List<TradePositionEntity>> = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getOpenPositionsFlow(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val closedTrades: StateFlow<List<TradePositionEntity>> = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getClosedTradesFlow(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userDeposits: StateFlow<List<DepositRequestEntity>> = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getUserDepositsFlow(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userWithdrawals: StateFlow<List<WithdrawalRequestEntity>> = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getUserWithdrawalsFlow(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userInvestments: StateFlow<List<UserInvestmentEntity>> = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getUserInvestmentsFlow(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userTransactions: StateFlow<List<TransactionEntity>> = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getUserTransactionsFlow(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userNotifications: StateFlow<List<NotificationEntity>> = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getUserNotificationsFlow(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationsCount: StateFlow<Int> = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getUnreadNotificationsCountFlow(user.id) else flowOf(0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val watchlist: StateFlow<List<WatchlistEntity>> = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getUserWatchlistFlow(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Global Flows ---
    val allAssets: StateFlow<List<AssetEntity>> = repository.getAllAssetsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val forexAssets: StateFlow<List<AssetEntity>> = repository.getAssetsByCategoryFlow("FOREX")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cryptoAssets: StateFlow<List<AssetEntity>> = repository.getAssetsByCategoryFlow("CRYPTO")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stockAssets: StateFlow<List<AssetEntity>> = repository.getAssetsByCategoryFlow("STOCKS")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savingsPlans: StateFlow<List<SavingsPlanEntity>> = repository.getActiveSavingsPlansFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val paymentMethods: StateFlow<List<PaymentMethodEntity>> = repository.getActivePaymentMethodsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Admin Flows ---
    val allUsers: StateFlow<List<UserEntity>> = repository.getAllUsersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDeposits: StateFlow<List<DepositRequestEntity>> = repository.getAllDepositsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingDeposits: StateFlow<List<DepositRequestEntity>> = repository.getPendingDepositsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWithdrawals: StateFlow<List<WithdrawalRequestEntity>> = repository.getAllWithdrawalsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingWithdrawals: StateFlow<List<WithdrawalRequestEntity>> = repository.getPendingWithdrawalsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTrades: StateFlow<List<TradePositionEntity>> = repository.getAllTradesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allInvestments: StateFlow<List<UserInvestmentEntity>> = repository.getAllInvestmentsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AdminAuditLogEntity>> = repository.getAllAuditLogsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Session & Navigation Control ---
    fun navigateTo(route: String) {
        _currentRoute.value = route
    }

    fun toggleAdminMode() {
        val next = !_isAdminMode.value
        _isAdminMode.value = next
        if (next) {
            _currentRoute.value = "admin_dashboard"
        } else {
            _currentRoute.value = if (_currentUser.value != null) "dashboard" else "landing"
        }
    }

    fun clearUiMessage() {
        _uiMessage.value = null
    }

    fun showMessage(msg: String) {
        _uiMessage.value = msg
    }

    // --- Authentication Actions ---
    fun login(email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = repository.login(email, pass)
            result.onSuccess { user ->
                _currentUser.value = user
                launch(Dispatchers.Main) {
                    if (user.role == "ADMIN") {
                        _isAdminMode.value = true
                        _currentRoute.value = "admin_dashboard"
                    } else {
                        _isAdminMode.value = false
                        _currentRoute.value = "dashboard"
                    }
                    onSuccess()
                }
            }.onFailure { err ->
                launch(Dispatchers.Main) {
                    onError(err.message ?: "Authentication failed")
                }
            }
        }
    }

    fun register(
        fullName: String,
        email: String,
        phone: String,
        pass: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = repository.register(fullName, email, phone, pass)
            result.onSuccess { user ->
                _currentUser.value = user
                launch(Dispatchers.Main) {
                    _currentRoute.value = "dashboard"
                    onSuccess()
                }
            }.onFailure { err ->
                launch(Dispatchers.Main) {
                    onError(err.message ?: "Registration failed")
                }
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _isAdminMode.value = false
        _currentRoute.value = "landing"
    }

    fun resetPassword(email: String, newPass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = repository.resetPassword(email, newPass)
            launch(Dispatchers.Main) {
                result.onSuccess { onSuccess() }.onFailure { onError(it.message ?: "Reset failed") }
            }
        }
    }

    // --- Trading Actions ---
    fun placeTrade(
        symbol: String,
        type: String,
        lotSize: Double,
        leverage: Int,
        stopLoss: Double?,
        takeProfit: Double?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = _currentUser.value ?: return onError("Please sign in first")
        viewModelScope.launch(Dispatchers.IO) {
            val res = repository.placeTrade(user.id, symbol, type, lotSize, leverage, stopLoss, takeProfit)
            launch(Dispatchers.Main) {
                res.onSuccess {
                    showMessage("Order executed: $type $symbol ($lotSize lots)")
                    onSuccess()
                }.onFailure { onError(it.message ?: "Trade failed") }
            }
        }
    }

    fun closePosition(positionId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val res = repository.closePosition(positionId)
            launch(Dispatchers.Main) {
                res.onSuccess { pnl ->
                    showMessage("Position closed. P/L: %s$%.2f".format(if (pnl >= 0) "+" else "", pnl))
                    onSuccess()
                }.onFailure { onError(it.message ?: "Failed to close") }
            }
        }
    }

    // --- Deposits ---
    fun submitDeposit(
        amount: Double,
        methodName: String,
        proofNote: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = _currentUser.value ?: return onError("Please sign in first")
        viewModelScope.launch(Dispatchers.IO) {
            val res = repository.submitDeposit(user.id, amount, methodName, proofNote)
            launch(Dispatchers.Main) {
                res.onSuccess {
                    showMessage("Deposit of $%.2f submitted! Pending admin approval.".format(amount))
                    onSuccess()
                }.onFailure { onError(it.message ?: "Failed to submit deposit") }
            }
        }
    }

    // --- Withdrawals ---
    fun submitWithdrawal(
        amount: Double,
        method: String,
        destDetails: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = _currentUser.value ?: return onError("Please sign in first")
        viewModelScope.launch(Dispatchers.IO) {
            val res = repository.submitWithdrawal(user.id, amount, method, destDetails)
            launch(Dispatchers.Main) {
                res.onSuccess {
                    showMessage("Withdrawal of $%.2f requested! Placed in verification queue.".format(amount))
                    onSuccess()
                }.onFailure { onError(it.message ?: "Failed to request withdrawal") }
            }
        }
    }

    // --- Savings / Investments ---
    fun createInvestment(
        plan: SavingsPlanEntity,
        amount: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = _currentUser.value ?: return onError("Please sign in first")
        viewModelScope.launch(Dispatchers.IO) {
            val res = repository.createInvestment(user.id, plan, amount)
            launch(Dispatchers.Main) {
                res.onSuccess {
                    showMessage("Investment in ${plan.name} active! Capital locked for ${plan.durationDays} days.")
                    onSuccess()
                }.onFailure { onError(it.message ?: "Failed to create investment") }
            }
        }
    }

    fun claimInvestment(investment: UserInvestmentEntity, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val res = repository.claimInvestmentYield(investment)
            launch(Dispatchers.Main) {
                res.onSuccess { yield ->
                    showMessage("Yield of $%.2f claimed and added to wallet balance!".format(yield))
                    onSuccess()
                }.onFailure { onError(it.message ?: "Failed to claim investment") }
            }
        }
    }

    // --- Watchlist ---
    fun toggleWatchlist(symbol: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleWatchlist(user.id, symbol)
        }
    }

    // --- Notifications ---
    fun markAllNotificationsAsRead() {
        val user = _currentUser.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.markAllNotificationsAsRead(user.id)
        }
    }

    // --- Admin Operations ---
    fun adminApproveDeposit(depositId: String, note: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val adminEmail = _currentUser.value?.email ?: "admin@royalfx.com"
            repository.approveDeposit(depositId, adminEmail, note)
            launch(Dispatchers.Main) {
                showMessage("Deposit $depositId approved and user balance updated.")
            }
        }
    }

    fun adminRejectDeposit(depositId: String, note: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val adminEmail = _currentUser.value?.email ?: "admin@royalfx.com"
            repository.rejectDeposit(depositId, adminEmail, note)
            launch(Dispatchers.Main) {
                showMessage("Deposit $depositId rejected.")
            }
        }
    }

    fun adminApproveWithdrawal(withdrawalId: String, note: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val adminEmail = _currentUser.value?.email ?: "admin@royalfx.com"
            repository.approveWithdrawal(withdrawalId, adminEmail, note)
            launch(Dispatchers.Main) {
                showMessage("Withdrawal $withdrawalId approved and cleared.")
            }
        }
    }

    fun adminRejectWithdrawal(withdrawalId: String, note: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val adminEmail = _currentUser.value?.email ?: "admin@royalfx.com"
            repository.rejectWithdrawal(withdrawalId, adminEmail, note)
            launch(Dispatchers.Main) {
                showMessage("Withdrawal $withdrawalId rejected and funds restored.")
            }
        }
    }

    fun adminUpdateUserStatus(userId: String, newStatus: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val adminEmail = _currentUser.value?.email ?: "admin@royalfx.com"
            repository.updateUserStatus(userId, newStatus, adminEmail)
            launch(Dispatchers.Main) {
                showMessage("User account status updated to $newStatus.")
            }
        }
    }

    fun adminSaveAsset(asset: AssetEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val adminEmail = _currentUser.value?.email ?: "admin@royalfx.com"
            repository.saveAsset(asset, adminEmail)
            launch(Dispatchers.Main) {
                showMessage("Asset ${asset.symbol} updated.")
            }
        }
    }

    fun adminSaveSavingsPlan(plan: SavingsPlanEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val adminEmail = _currentUser.value?.email ?: "admin@royalfx.com"
            repository.saveSavingsPlan(plan, adminEmail)
            launch(Dispatchers.Main) {
                showMessage("Savings Plan ${plan.name} updated.")
            }
        }
    }

    fun adminBroadcastNotification(title: String, message: String, targetUserId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val adminEmail = _currentUser.value?.email ?: "admin@royalfx.com"
            repository.broadcastNotification(title, message, targetUserId, adminEmail)
            launch(Dispatchers.Main) {
                showMessage("Notification broadcast sent.")
            }
        }
    }
}
