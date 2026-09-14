package com.example.royalfx.ui.screens.user

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.royalfx.data.model.NotificationEntity
import com.example.royalfx.data.model.TransactionEntity
import com.example.royalfx.data.model.UserEntity
import com.example.royalfx.data.model.WalletEntity
import com.example.royalfx.viewmodel.RoyalFxViewModel
import com.example.ui.theme.RoyalCyan
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalLossRed
import com.example.ui.theme.RoyalNavyBorder
import com.example.ui.theme.RoyalNavyCard
import com.example.ui.theme.RoyalNavyDark
import com.example.ui.theme.RoyalNavyElevated
import com.example.ui.theme.RoyalProfitGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionsScreen(
    transactions: List<TransactionEntity>,
    onBack: () -> Unit
) {
    var selectedFilterIndex by remember { mutableIntStateOf(0) }
    val filterTypes = listOf("ALL", "Deposit", "Withdrawal", "Trade", "Investment", "Return")

    val filtered = if (filterTypes[selectedFilterIndex] == "ALL") {
        transactions
    } else {
        transactions.filter { it.type == filterTypes[selectedFilterIndex] }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalNavyDark)
            .testTag("transactions_screen_container")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ledger & Transactions", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Back", color = RoyalGold, fontSize = 13.sp, modifier = Modifier.clickable { onBack() })
        }

        TabRow(
            selectedTabIndex = selectedFilterIndex,
            containerColor = RoyalNavyCard,
            contentColor = RoyalGold,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedFilterIndex]),
                    color = RoyalGold
                )
            }
        ) {
            filterTypes.forEachIndexed { index, title ->
                Tab(
                    selected = selectedFilterIndex == index,
                    onClick = { selectedFilterIndex = index },
                    text = { Text(title, fontSize = 11.sp, fontWeight = if (selectedFilterIndex == index) FontWeight.Bold else FontWeight.Normal) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Text("No transactions found under this category.", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
                }
            } else {
                items(filtered) { tx ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, RoyalNavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.description, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(2.dp))
                                val dateStr = SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.getDefault()).format(Date(tx.date))
                                Text(dateStr, color = TextTertiary, fontSize = 10.sp)
                                if (tx.referenceId != null) {
                                    Text("Ref: ${tx.referenceId}", color = RoyalCyan, fontSize = 10.sp)
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("$%,.2f".format(tx.amount), color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                val stColor = when (tx.status) {
                                    "Completed", "Approved" -> RoyalProfitGreen
                                    "Pending" -> RoyalGold
                                    else -> RoyalLossRed
                                }
                                Text(tx.status, color = stColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<NotificationEntity>,
    onMarkAllRead: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalNavyDark)
            .testTag("notifications_screen_container")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Activity & Alerts", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMarkAllRead, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.DoneAll, contentDescription = "Mark Read", tint = RoyalGold)
                }
                Text("Back", color = RoyalGold, fontSize = 13.sp, modifier = Modifier.clickable { onBack() })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (notifications.isEmpty()) {
                item {
                    Text("No notifications recorded.", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
                }
            } else {
                items(notifications) { notif ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (!notif.isRead) RoyalNavyElevated else RoyalNavyCard
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (!notif.isRead) RoyalGold.copy(alpha = 0.4f) else RoyalNavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            val icon = when (notif.type) {
                                "TRADE" -> Icons.Default.CandlestickChart
                                "DEPOSIT" -> Icons.Default.ArrowDownward
                                "WITHDRAWAL" -> Icons.Default.ArrowUpward
                                "INVESTMENT" -> Icons.Default.Savings
                                else -> Icons.Default.Info
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(RoyalGold.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(18.dp))
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(notif.title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(notif.message, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                val dateStr = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(notif.timestamp))
                                Text(dateStr, color = TextTertiary, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileSettingsScreen(
    user: UserEntity?,
    wallet: WalletEntity?,
    onSwitchToAdmin: () -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalNavyDark)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("User Profile & Account", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Back", color = RoyalGold, fontSize = 13.sp, modifier = Modifier.clickable { onBack() })
        }

        // Profile Identity Card
        Card(
            colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, RoyalNavyBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(RoyalGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (user?.fullName?.take(1) ?: "U"),
                            color = RoyalGold,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column {
                        Text(user?.fullName ?: "Royal FX Trader", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(user?.email ?: "trader@royalfx.com", color = TextSecondary, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Account: ${user?.id} • ${user?.accountStatus}",
                            color = RoyalCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Account Details
        Card(
            colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, RoyalNavyBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ACCOUNT SPECIFICATIONS", color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                ProfileDetailRow(label = "Base Currency", value = user?.currency ?: "USD")
                ProfileDetailRow(label = "Trading Environment", value = if (user?.isDemoAccount == true) "Real Demo Execution" else "Live Institutional")
                ProfileDetailRow(label = "Phone Number", value = user?.phoneNumber ?: "+1 (555) 019-2834")
                ProfileDetailRow(label = "Compliance Status", value = "Tier 2 Verified (KYC/AML Passed)")
                ProfileDetailRow(label = "Risk Classification", value = "Standard Margin Trading")
            }
        }

        // Admin Access Quick Action
        Card(
            colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, RoyalCyan.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSwitchToAdmin() }
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = RoyalCyan)
                    Column {
                        Text("Switch to Admin Portal", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Approve deposits, withdrawals, edit assets and audit logs", color = TextSecondary, fontSize = 11.sp)
                    }
                }
            }
        }

        // Sign Out Button
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = RoyalLossRed.copy(alpha = 0.2f), contentColor = RoyalLossRed),
            border = BorderStroke(1.dp, RoyalLossRed.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("profile_logout_btn")
        ) {
            Icon(Icons.Default.ExitToApp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out of Royal FX", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary, fontSize = 12.sp)
        Text(value, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
