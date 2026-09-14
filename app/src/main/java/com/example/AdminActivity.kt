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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.royalfx.ui.screens.admin.AdminDashboardScreen
import com.example.royalfx.ui.screens.admin.AdminLoginScreen
import com.example.royalfx.viewmodel.RoyalFxViewModel
import com.example.ui.theme.RoyalFxTheme
import com.example.ui.theme.RoyalNavyDark

class AdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoyalFxTheme {
                AdminApp(onCloseApp = { finish() })
            }
        }
    }
}

@Composable
fun AdminApp(
    onCloseApp: () -> Unit,
    viewModel: RoyalFxViewModel = viewModel()
) {
    var isAuthenticated by remember { mutableStateOf(false) }
    var authenticatedAdminEmail by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val uiMessage by viewModel.uiMessage.collectAsState()

    // Collect data needed for administrative oversight
    val allUsers by viewModel.allUsers.collectAsState()
    val allDeposits by viewModel.allDeposits.collectAsState()
    val pendingDeposits by viewModel.pendingDeposits.collectAsState()
    val allWithdrawals by viewModel.allWithdrawals.collectAsState()
    val pendingWithdrawals by viewModel.pendingWithdrawals.collectAsState()
    val allTrades by viewModel.allTrades.collectAsState()
    val allAssets by viewModel.allAssets.collectAsState()
    val savingsPlans by viewModel.savingsPlans.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()

    LaunchedEffect(uiMessage) {
        uiMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearUiMessage()
        }
    }

    BackHandler {
        if (isAuthenticated) {
            isAuthenticated = false
            authenticatedAdminEmail = ""
        } else {
            onCloseApp()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalNavyDark)
            .testTag("admin_activity_scaffold"),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = isAuthenticated, label = "admin_auth_transition") { authenticated ->
                if (!authenticated) {
                    AdminLoginScreen(
                        onLoginSuccess = { email ->
                            authenticatedAdminEmail = email
                            isAuthenticated = true
                        }
                    )
                } else {
                    AdminDashboardScreen(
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
                        onLogout = {
                            isAuthenticated = false
                            authenticatedAdminEmail = ""
                        }
                    )
                }
            }
        }
    }
}
