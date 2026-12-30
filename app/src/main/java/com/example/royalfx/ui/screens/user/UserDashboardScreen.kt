package com.example.royalfx.ui.screens.user

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.royalfx.data.model.AssetEntity
import com.example.royalfx.data.model.TradePositionEntity
import com.example.royalfx.data.model.TransactionEntity
import com.example.royalfx.data.model.UserEntity
import com.example.royalfx.data.model.UserInvestmentEntity
import com.example.royalfx.data.model.WalletEntity
import com.example.royalfx.ui.components.MarketTickerCard
import com.example.royalfx.ui.components.RoyalMetricCard
import com.example.royalfx.ui.components.RoyalTag
import com.example.ui.theme.RoyalCyan
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldDark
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
fun UserDashboardScreen(
    user: UserEntity?,
    wallet: WalletEntity?,
    assets: List<AssetEntity>,
    openPositions: List<TradePositionEntity>,
    investments: List<UserInvestmentEntity>,
    recentTransactions: List<TransactionEntity>,
    isDemoMode: Boolean = false,
    onToggleDemoMode: () -> Unit = {},
    onResetDemoFunds: () -> Unit = {},
    onNavigate: (String) -> Unit
) {
    val totalBalance = wallet?.balance ?: 0.0
    val availableBalance = wallet?.availableBalance ?: 0.0
    val lockedInvested = wallet?.lockedBalance ?: 0.0
    val tradingMargin = wallet?.tradingBalance ?: 0.0

    // Compute live floating P/L from open positions
    val floatingPnl = openPositions.sumOf { pos ->
        val currentAsset = assets.find { it.symbol == pos.symbol }
        val currentPrice = currentAsset?.price ?: pos.currentPrice
        val diff = if (pos.type == "BUY") currentPrice - pos.entryPrice else pos.entryPrice - currentPrice
        (diff / pos.entryPrice) * pos.marginUsed * pos.leverage
    }

    val totalPortfolioValuation = totalBalance + floatingPnl

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalNavyDark)
            .testTag("user_dashboard_container"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Demo Execution Badge & Welcome ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hello, ${user?.fullName ?: "Trader"}",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Account ID: ${user?.id ?: "RFX-TRADER"}",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isDemoMode) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(RoyalNavyCard)
                                .border(1.dp, RoyalNavyBorder, RoundedCornerShape(20.dp))
                                .clickable { onResetDemoFunds() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Refill $10k",
                                color = RoyalCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isDemoMode) RoyalGold.copy(alpha = 0.15f) else RoyalProfitGreen.copy(alpha = 0.15f))
                            .border(
                                1.dp,
                                if (isDemoMode) RoyalGold.copy(alpha = 0.5f) else RoyalProfitGreen.copy(alpha = 0.5f),
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { onToggleDemoMode() }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("dashboard_mode_toggle")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isDemoMode) RoyalGold else RoyalProfitGreen)
                            )
                            Text(
                                text = if (isDemoMode) "DEMO ACCOUNT" else "LIVE ACCOUNT",
                                color = if (isDemoMode) RoyalGold else RoyalProfitGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // --- Exness-Style Accounts Card ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RoyalNavyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(RoyalNavyElevated.copy(alpha = 0.6f), RoyalNavyCard)
                            )
                        )
                        .padding(18.dp)
                ) {
                    // Header: Account #7192834, Real/Demo badge, MT5 tag, Leverage 1:500
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "#${user?.id?.takeLast(7) ?: "7192834"}",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            // Real / Demo badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isDemoMode) RoyalGold.copy(alpha = 0.2f) else RoyalProfitGreen.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isDemoMode) "Demo" else "Real",
                                    color = if (isDemoMode) RoyalGold else RoyalProfitGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            // MT5 tag
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(RoyalNavyBorder)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "MT5",
                                    color = RoyalCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Leverage 1:500 badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(RoyalNavyDark)
                                .border(1.dp, RoyalNavyBorder, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "1:500",
                                color = TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "TOTAL BALANCE",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$%,.2f".format(totalPortfolioValuation),
                        color = TextPrimary,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Free Margin readout
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Free Margin: ",
                                color = TextTertiary,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "$%,.2f".format(availableBalance),
                                color = RoyalProfitGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Unrealized P/L
                        val isPnlPos = floatingPnl >= 0
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isPnlPos) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = if (isPnlPos) RoyalProfitGreen else RoyalLossRed,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "%s$%,.2f".format(if (isPnlPos) "+" else "", floatingPnl),
                                color = if (isPnlPos) RoyalProfitGreen else RoyalLossRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Horizontal quick-action chips (Deposit, Withdraw, Trade, Invest)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExnessQuickChip(
                            label = "Deposit",
                            icon = Icons.Default.ArrowDownward,
                            color = RoyalGold,
                            onClick = { onNavigate("deposit") },
                            modifier = Modifier.weight(1f)
                        )
                        ExnessQuickChip(
                            label = "Withdraw",
                            icon = Icons.Default.ArrowUpward,
                            color = TextPrimary,
                            onClick = { onNavigate("withdraw") },
                            modifier = Modifier.weight(1f)
                        )
                        ExnessQuickChip(
                            label = "Trade",
                            icon = Icons.Default.CandlestickChart,
                            color = RoyalCyan,
                            onClick = { onNavigate("trading") },
                            modifier = Modifier.weight(1f)
                        )
                        ExnessQuickChip(
                            label = "Invest",
                            icon = Icons.Default.Savings,
                            color = RoyalProfitGreen,
                            onClick = { onNavigate("savings") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (!isDemoMode && totalBalance == 0.0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(RoyalGold.copy(alpha = 0.1f))
                                .border(1.dp, RoyalGold.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Live Account Balance: $0.00",
                                        color = RoyalGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Deposit capital to trade live, or switch to Demo for $10,000 practice funds.",
                                        color = TextSecondary,
                                        fontSize = 10.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { onToggleDemoMode() },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Switch to Demo", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Open Trades & Investments Summary Cards ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoyalMetricCard(
                    title = "Active Trades",
                    value = "${openPositions.size}",
                    subtitle = if (openPositions.isNotEmpty()) "Tap to manage" else "No active trades",
                    isPositive = if (floatingPnl >= 0) true else false,
                    icon = Icons.Default.CandlestickChart,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate("trading") }
                )

                RoyalMetricCard(
                    title = "Savings Plans",
                    value = "${investments.filter { it.status == "ACTIVE" }.size}",
                    subtitle = "$%,.0f locked".format(lockedInvested),
                    isPositive = true,
                    icon = Icons.Default.Savings,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate("savings") }
                )
            }
        }

        // --- Watchlist / Market Preview ---
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HOT MARKETS",
                        color = RoyalGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "View All",
                        color = RoyalCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onNavigate("markets") }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(assets.take(6)) { asset ->
                        MarketTickerCard(asset = asset)
                    }
                }
            }
        }

        // --- Active Open Positions Section ---
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "OPEN POSITIONS (${openPositions.size})",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    if (openPositions.isNotEmpty()) {
                        Text(
                            text = "Terminal",
                            color = RoyalGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { onNavigate("trading") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (openPositions.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, RoyalNavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No open positions", color = TextSecondary, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onNavigate("trading") },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("Open Trading Terminal", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    openPositions.take(3).forEach { pos ->
                        val currentAsset = assets.find { it.symbol == pos.symbol }
                        val currentPrice = currentAsset?.price ?: pos.currentPrice
                        val diff = if (pos.type == "BUY") currentPrice - pos.entryPrice else pos.entryPrice - currentPrice
                        val livePnl = (diff / pos.entryPrice) * pos.marginUsed * pos.leverage
                        val isProfit = livePnl >= 0

                        Card(
                            colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, RoyalNavyBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { onNavigate("trading") }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(pos.symbol, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        RoyalTag(
                                            text = pos.type,
                                            color = if (pos.type == "BUY") RoyalProfitGreen else RoyalLossRed
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${pos.leverage}x", color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Entry: $%.4f • Now: $%.4f".format(pos.entryPrice, currentPrice),
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "%s$%.2f".format(if (isProfit) "+" else "", livePnl),
                                        color = if (isProfit) RoyalProfitGreen else RoyalLossRed,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Margin: $%.2f".format(pos.marginUsed),
                                        color = TextTertiary,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Recent Transactions ---
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RECENT TRANSACTIONS",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "See All",
                        color = RoyalGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onNavigate("transactions") }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (recentTransactions.isEmpty()) {
                    Text("No transactions recorded yet.", color = TextSecondary, fontSize = 12.sp)
                } else {
                    recentTransactions.take(4).forEach { tx ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, RoyalNavyBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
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
                                    val dateStr = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(tx.date))
                                    Text(dateStr, color = TextTertiary, fontSize = 10.sp)
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "$%,.2f".format(tx.amount),
                                        color = TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val statusColor = when (tx.status) {
                                        "Completed", "Approved" -> RoyalProfitGreen
                                        "Pending" -> RoyalGold
                                        else -> RoyalLossRed
                                    }
                                    Text(tx.status, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubBalanceItem(label: String, value: String, color: Color) {
    Column {
        Text(text = label, color = TextSecondary, fontSize = 10.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ExnessQuickChip(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(RoyalNavyCard)
            .border(1.dp, RoyalNavyBorder, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 6.dp)
            .testTag("quick_action_${label.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
