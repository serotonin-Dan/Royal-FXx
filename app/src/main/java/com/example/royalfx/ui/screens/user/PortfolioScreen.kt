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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.royalfx.data.model.AssetEntity
import com.example.royalfx.data.model.TradePositionEntity
import com.example.royalfx.data.model.UserInvestmentEntity
import com.example.royalfx.data.model.WalletEntity
import com.example.royalfx.ui.components.RoyalTag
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

@Composable
fun PortfolioScreen(
    wallet: WalletEntity?,
    openPositions: List<TradePositionEntity>,
    closedTrades: List<TradePositionEntity> = emptyList(),
    investments: List<UserInvestmentEntity>,
    assets: List<AssetEntity>,
    onNavigateToTrading: () -> Unit,
    onNavigateToSavings: () -> Unit
) {
    var selectedOrdersTab by remember { mutableIntStateOf(0) } // 0: Open Positions, 1: Pending Orders, 2: Closed History
    val totalBalance = wallet?.balance ?: 0.0
    val availableCash = wallet?.availableBalance ?: 0.0
    val lockedSavings = wallet?.lockedBalance ?: 0.0
    val tradingMargin = wallet?.tradingBalance ?: 0.0

    // Compute live floating P/L
    val floatingPnl = openPositions.sumOf { pos ->
        val currentAsset = assets.find { it.symbol == pos.symbol }
        val currentPrice = currentAsset?.price ?: pos.currentPrice
        val diff = if (pos.type == "BUY") currentPrice - pos.entryPrice else pos.entryPrice - currentPrice
        (diff / pos.entryPrice) * pos.marginUsed * pos.leverage
    }

    val totalValuation = totalBalance + floatingPnl
    val nonZeroTotal = totalValuation.coerceAtLeast(1.0)

    val cashPct = (availableCash / nonZeroTotal).coerceIn(0.0, 1.0)
    val tradesPct = (tradingMargin / nonZeroTotal).coerceIn(0.0, 1.0)
    val savingsPct = (lockedSavings / nonZeroTotal).coerceIn(0.0, 1.0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalNavyDark)
            .testTag("portfolio_screen_container"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Total Valuation Header ---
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
                            Brush.verticalGradient(listOf(RoyalNavyElevated.copy(alpha = 0.5f), RoyalNavyCard))
                        )
                        .padding(20.dp)
                ) {
                    Text(
                        text = "TOTAL NET ASSETS",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$%,.2f".format(totalValuation),
                        color = TextPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val isProfit = floatingPnl >= 0
                        Icon(
                            imageVector = if (isProfit) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                            contentDescription = null,
                            tint = if (isProfit) RoyalProfitGreen else RoyalLossRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Active Trading Return: %s$%,.2f".format(if (isProfit) "+" else "", floatingPnl),
                            color = if (isProfit) RoyalProfitGreen else RoyalLossRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Segmented Allocation Bar
                    Text(text = "CAPITAL ALLOCATION", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    ) {
                        if (cashPct > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(cashPct.toFloat().coerceAtLeast(0.01f))
                                    .fillMaxSize()
                                    .background(RoyalProfitGreen)
                            )
                        }
                        if (tradesPct > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(tradesPct.toFloat().coerceAtLeast(0.01f))
                                    .fillMaxSize()
                                    .background(RoyalCyan)
                            )
                        }
                        if (savingsPct > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(savingsPct.toFloat().coerceAtLeast(0.01f))
                                    .fillMaxSize()
                                    .background(RoyalGold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Legend
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AllocationLegendItem(label = "Liquid Cash", color = RoyalProfitGreen, value = "$%,.2f".format(availableCash))
                        AllocationLegendItem(label = "Trading Margin", color = RoyalCyan, value = "$%,.2f".format(tradingMargin))
                        AllocationLegendItem(label = "Savings Vaults", color = RoyalGold, value = "$%,.2f".format(lockedSavings))
                    }
                }
            }
        }

        // --- Orders & Positions Header with Sub-Tabs (Exness Orders Parity) ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ORDERS & POSITIONS",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Terminal",
                    color = RoyalGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onNavigateToTrading() }
                )
            }
        }

        val pendingOrders = openPositions.filter { it.status == "PENDING" }
        val activePositions = openPositions.filter { it.status == "OPEN" }

        item {
            TabRow(
                selectedTabIndex = selectedOrdersTab,
                containerColor = RoyalNavyCard,
                contentColor = RoyalGold,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedOrdersTab]),
                        color = RoyalGold
                    )
                }
            ) {
                Tab(
                    selected = selectedOrdersTab == 0,
                    onClick = { selectedOrdersTab = 0 },
                    text = {
                        Text(
                            text = "Open Positions (${activePositions.size})",
                            fontSize = 11.sp,
                            fontWeight = if (selectedOrdersTab == 0) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
                Tab(
                    selected = selectedOrdersTab == 1,
                    onClick = { selectedOrdersTab = 1 },
                    text = {
                        Text(
                            text = "Pending Orders (${pendingOrders.size})",
                            fontSize = 11.sp,
                            fontWeight = if (selectedOrdersTab == 1) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
                Tab(
                    selected = selectedOrdersTab == 2,
                    onClick = { selectedOrdersTab = 2 },
                    text = {
                        Text(
                            text = "Closed History (${closedTrades.size})",
                            fontSize = 11.sp,
                            fontWeight = if (selectedOrdersTab == 2) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        when (selectedOrdersTab) {
            0 -> { // Open Positions
                if (activePositions.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No open positions. Use the terminal to open leveraged trades.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(activePositions) { pos ->
                        val asset = assets.find { it.symbol == pos.symbol }
                        val currentPrice = asset?.price ?: pos.currentPrice
                        val diff = if (pos.type == "BUY") currentPrice - pos.entryPrice else pos.entryPrice - currentPrice
                        val pnl = (diff / pos.entryPrice) * pos.marginUsed * pos.leverage
                        val isProfit = pnl >= 0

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
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(pos.symbol, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        RoyalTag(text = pos.type, color = if (pos.type == "BUY") RoyalProfitGreen else RoyalLossRed)
                                    }
                                    Text(
                                        text = "Margin: $%.2f • Size: ${pos.lotSize} lots • ${pos.leverage}x".format(pos.marginUsed),
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "Entry: $%.4f • Current: $%.4f".format(pos.entryPrice, currentPrice),
                                        color = TextTertiary,
                                        fontSize = 10.sp
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "%s$%.2f".format(if (isProfit) "+" else "", pnl),
                                        color = if (isProfit) RoyalProfitGreen else RoyalLossRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text("Unrealized", color = TextTertiary, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
            1 -> { // Pending Orders
                if (pendingOrders.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No pending limit or stop orders waiting for execution.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(pendingOrders) { order ->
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
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(order.symbol, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        RoyalTag(text = "PENDING ${order.type}", color = RoyalGold)
                                    }
                                    Text(
                                        text = "Trigger Price: $%.4f • Size: ${order.lotSize} lots".format(order.entryPrice),
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Active Trigger",
                                        color = RoyalGold,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "Leverage ${order.leverage}x",
                                        color = TextTertiary,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
            2 -> { // Closed History
                if (closedTrades.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No closed trade history recorded yet.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(closedTrades) { trade ->
                        val isProfit = (trade.pnl ?: 0.0) >= 0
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
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(trade.symbol, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        RoyalTag(
                                            text = trade.type,
                                            color = if (trade.type == "BUY") RoyalProfitGreen else RoyalLossRed
                                        )
                                    }
                                    Text(
                                        text = "Entry: $%.4f → Exit: $%.4f".format(trade.entryPrice, trade.exitPrice ?: trade.currentPrice),
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "${trade.lotSize} lots • ${trade.leverage}x",
                                        color = TextTertiary,
                                        fontSize = 10.sp
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "%s$%.2f".format(if (isProfit) "+" else "", trade.pnl ?: 0.0),
                                        color = if (isProfit) RoyalProfitGreen else RoyalLossRed,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text("Realized P/L", color = TextTertiary, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Active Savings Plans ---
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTIVE SAVINGS VAULTS (${investments.filter { it.status == "ACTIVE" }.size})",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Vaults",
                    color = RoyalGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onNavigateToSavings() }
                )
            }
        }

        val activeInvestments = investments.filter { it.status == "ACTIVE" }
        if (activeInvestments.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No active savings contracts. Subscribe to structured plans to generate fixed returns.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(activeInvestments) { inv ->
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
                        Column {
                            Text(inv.planName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = "Principal: $%.2f • Yield: +${inv.demonstrationRate.toInt()}%%".format(inv.amount),
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "+$%.2f".format(inv.projectedReturn),
                                color = RoyalProfitGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text("Est. Payout $%.2f".format(inv.totalProjectedAmount), color = TextTertiary, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AllocationLegendItem(label: String, color: Color, value: String) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, color = TextSecondary, fontSize = 10.sp)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
