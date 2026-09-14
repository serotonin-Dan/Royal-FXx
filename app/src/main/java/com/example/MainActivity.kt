package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.royalfx.ui.components.RoyalBottomNavigationBar
import com.example.royalfx.ui.components.RoyalTopAppBar
import com.example.royalfx.ui.screens.admin.AdminDashboardScreen
import com.example.royalfx.ui.screens.auth.ForgotPasswordScreen
import com.example.royalfx.ui.screens.auth.LoginScreen
import com.example.royalfx.ui.screens.auth.RegisterScreen
import com.example.royalfx.ui.screens.public_web.LandingScreen
import com.example.royalfx.ui.screens.user.DepositScreen
import com.example.royalfx.ui.screens.user.InvestmentsScreen
import com.example.royalfx.ui.screens.user.MarketsScreen
import com.example.royalfx.ui.screens.user.NotificationsScreen
import com.example.royalfx.ui.screens.user.PortfolioScreen
import com.example.royalfx.ui.screens.user.ProfileSettingsScreen
import com.example.royalfx.ui.screens.user.TradingTerminalScreen
import com.example.royalfx.ui.screens.user.TransactionsScreen
import com.example.royalfx.ui.screens.user.UserDashboardScreen
import com.example.royalfx.ui.screens.user.WalletScreen
import com.example.royalfx.ui.screens.user.WithdrawScreen
import com.example.royalfx.viewmodel.RoyalFxViewModel
import com.example.ui.theme.RoyalFxTheme
import com.example.ui.theme.RoyalNavyDark
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoyalFxTheme {
                RoyalFxApp()
            }
        }
    }
}

@Composable
fun RoyalFxApp(
    viewModel: RoyalFxViewModel = viewModel()
) {
    val currentRoute by viewModel.currentRoute.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isAdminMode by viewModel.isAdminMode.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()

    val wallet by viewModel.userWallet.collectAsState()
    val allAssets by viewModel.allAssets.collectAsState()
    val forexAssets by viewModel.forexAssets.collectAsState()
    val cryptoAssets by viewModel.cryptoAssets.collectAsState()
    val savingsPlans by viewModel.savingsPlans.collectAsState()
    val paymentMethods by viewModel.paymentMethods.collectAsState()
    val openPositions by viewModel.openPositions.collectAsState()
    val closedTrades by viewModel.closedTrades.collectAsState()
    val userDeposits by viewModel.userDeposits.collectAsState()
    val userWithdrawals by viewModel.userWithdrawals.collectAsState()
    val userInvestments by viewModel.userInvestments.collectAsState()
    val userTransactions by viewModel.userTransactions.collectAsState()
    val userNotifications by viewModel.userNotifications.collectAsState()
    val unreadNotificationsCount by viewModel.unreadNotificationsCount.collectAsState()
    val watchlist by viewModel.watchlist.collectAsState()

    // Admin states
    val allUsers by viewModel.allUsers.collectAsState()
    val allDeposits by viewModel.allDeposits.collectAsState()
    val pendingDeposits by viewModel.pendingDeposits.collectAsState()
    val allWithdrawals by viewModel.allWithdrawals.collectAsState()
    val pendingWithdrawals by viewModel.pendingWithdrawals.collectAsState()
    val allTrades by viewModel.allTrades.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedTradingSymbol by remember { mutableStateOf("EUR/USD") }

    // Display transient UI messages in snackbar
    LaunchedEffect(uiMessage) {
        uiMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearUiMessage()
        }
    }

    // Handle back button on sub-screens
    BackHandler(enabled = currentRoute != "landing" && currentRoute != "dashboard") {
        when (currentRoute) {
            "deposit", "withdraw", "savings", "transactions", "notifications", "profile" -> viewModel.navigateTo("dashboard")
            "login", "register", "forgot_password" -> viewModel.navigateTo("landing")
            "admin_dashboard" -> viewModel.navigateTo(if (currentUser != null) "dashboard" else "landing")
            else -> viewModel.navigateTo("dashboard")
        }
    }

    val isPublicRoute = currentRoute in listOf("landing", "login", "register", "forgot_password")
    val isBottomNavRoute = currentRoute in listOf("dashboard", "markets", "trading", "portfolio", "wallet")

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalNavyDark)
            .testTag("royalfx_main_scaffold"),
        topBar = {
            if (!isPublicRoute) {
                RoyalTopAppBar(
                    title = if (isAdminMode) "Royal FX Admin" else "Royal FX",
                    unreadNotificationsCount = unreadNotificationsCount,
                    isAdmin = isAdminMode,
                    onNotificationsClick = { viewModel.navigateTo("notifications") },
                    onAdminToggleClick = { viewModel.toggleAdminMode() },
                    onProfileClick = { viewModel.navigateTo("profile") }
                )
            }
        },
        bottomBar = {
            if (isBottomNavRoute) {
                RoyalBottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { route -> viewModel.navigateTo(route) }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = currentRoute, label = "screen_transition") { route ->
                when (route) {
                    "landing" -> LandingScreen(
                        forexAssets = forexAssets,
                        cryptoAssets = cryptoAssets,
                        savingsPlans = savingsPlans,
                        onExploreMarkets = {
                            if (currentUser != null) viewModel.navigateTo("markets") else viewModel.navigateTo("login")
                        },
                        onLoginClick = { viewModel.navigateTo("login") },
                        onRegisterClick = { viewModel.navigateTo("register") },
                        onLaunchDemo = {
                            if (currentUser != null) viewModel.navigateTo("trading") else viewModel.navigateTo("login")
                        },
                        onAdminClick = {
                            viewModel.toggleAdminMode()
                        }
                    )

                    "login" -> LoginScreen(
                        viewModel = viewModel,
                        onNavigateToRegister = { viewModel.navigateTo("register") },
                        onNavigateToForgotPassword = { viewModel.navigateTo("forgot_password") },
                        onBackToLanding = { viewModel.navigateTo("landing") }
                    )

                    "register" -> RegisterScreen(
                        viewModel = viewModel,
                        onNavigateToLogin = { viewModel.navigateTo("login") },
                        onBackToLanding = { viewModel.navigateTo("landing") }
                    )

                    "forgot_password" -> ForgotPasswordScreen(
                        viewModel = viewModel,
                        onNavigateToLogin = { viewModel.navigateTo("login") }
                    )

                    "dashboard" -> UserDashboardScreen(
                        user = currentUser,
                        wallet = wallet,
                        assets = allAssets,
                        openPositions = openPositions,
                        investments = userInvestments,
                        recentTransactions = userTransactions,
                        onNavigate = { dest -> viewModel.navigateTo(dest) }
                    )

                    "markets" -> MarketsScreen(
                        assets = allAssets,
                        watchlist = watchlist,
                        onToggleWatchlist = { symbol -> viewModel.toggleWatchlist(symbol) },
                        onSelectAssetForTrading = { symbol ->
                            selectedTradingSymbol = symbol
                            viewModel.navigateTo("trading")
                        }
                    )

                    "trading" -> TradingTerminalScreen(
                        viewModel = viewModel,
                        assets = allAssets,
                        wallet = wallet,
                        openPositions = openPositions,
                        closedTrades = closedTrades,
                        watchlist = watchlist,
                        initialSymbol = selectedTradingSymbol
                    )

                    "portfolio" -> PortfolioScreen(
                        wallet = wallet,
                        openPositions = openPositions,
                        investments = userInvestments,
                        assets = allAssets,
                        onNavigateToTrading = { viewModel.navigateTo("trading") },
                        onNavigateToSavings = { viewModel.navigateTo("savings") }
                    )

                    "wallet" -> WalletScreen(
                        wallet = wallet,
                        deposits = userDeposits,
                        withdrawals = userWithdrawals,
                        transactions = userTransactions,
                        onNavigateToDeposit = { viewModel.navigateTo("deposit") },
                        onNavigateToWithdraw = { viewModel.navigateTo("withdraw") }
                    )

                    "deposit" -> DepositScreen(
                        viewModel = viewModel,
                        paymentMethods = paymentMethods,
                        onDepositSubmitted = { viewModel.navigateTo("wallet") },
                        onBack = { viewModel.navigateTo("wallet") }
                    )

                    "withdraw" -> WithdrawScreen(
                        viewModel = viewModel,
                        wallet = wallet,
                        onWithdrawalSubmitted = { viewModel.navigateTo("wallet") },
                        onBack = { viewModel.navigateTo("wallet") }
                    )

                    "savings" -> InvestmentsScreen(
                        viewModel = viewModel,
                        plans = savingsPlans,
                        userInvestments = userInvestments,
                        wallet = wallet
                    )

                    "transactions" -> TransactionsScreen(
                        transactions = userTransactions,
                        onBack = { viewModel.navigateTo("wallet") }
                    )

                    "notifications" -> NotificationsScreen(
                        notifications = userNotifications,
                        onMarkAllRead = { viewModel.markAllNotificationsAsRead() },
                        onBack = { viewModel.navigateTo("dashboard") }
                    )

                    "profile" -> ProfileSettingsScreen(
                        user = currentUser,
                        wallet = wallet,
                        onSwitchToAdmin = { viewModel.toggleAdminMode() },
                        onLogout = { viewModel.logout() },
                        onBack = { viewModel.navigateTo("dashboard") }
                    )

                    "admin_dashboard" -> AdminDashboardScreen(
                        viewModel = viewModel,
                        users = allUsers,
                        allDeposits = allDeposits,
                        pendingDeposits = pendingDeposits,
                        allWithdrawals = allWithdrawals,
                        pendingWithdrawals = pendingWithdrawals,
                        trades = allTrades,
                        assets = allAssets,
                        savingsPlans = savingsPlans,
                        auditLogs = auditLogs,
                        onReturnToUserApp = { viewModel.toggleAdminMode() }
                    )
                }
            }
        }
    }
}
