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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.royalfx.data.model.AssetEntity
import com.example.royalfx.data.model.TradePositionEntity
import com.example.royalfx.data.model.WalletEntity
import com.example.royalfx.data.model.WatchlistEntity
import com.example.royalfx.ui.components.RoyalTag
import com.example.royalfx.ui.components.RoyalTradingChart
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
fun TradingTerminalScreen(
    viewModel: RoyalFxViewModel,
    assets: List<AssetEntity>,
    wallet: WalletEntity?,
    openPositions: List<TradePositionEntity>,
    closedTrades: List<TradePositionEntity>,
    watchlist: List<WatchlistEntity>,
    initialSymbol: String? = null,
    isDemoMode: Boolean = false,
    onToggleDemoMode: () -> Unit = {}
) {
    var selectedSymbol by remember { mutableStateOf(initialSymbol ?: "EUR/USD") }
    val currentAsset = assets.find { it.symbol == selectedSymbol } ?: assets.firstOrNull()

    var orderType by remember { mutableStateOf("BUY") } // "BUY" or "SELL"
    var lotSize by remember { mutableDoubleStateOf(0.10) }
    var selectedLeverage by remember { mutableIntStateOf(50) }
    var stopLossInput by remember { mutableStateOf("") }
    var takeProfitInput by remember { mutableStateOf("") }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Open Positions, 1: Closed Trades
    var showConfirmDialog by remember { mutableStateOf(false) }

    val isStarred = watchlist.any { it.symbol == selectedSymbol }

    // Calculate required margin
    val assetPrice = currentAsset?.price ?: 1.0
    val marginRequired = (lotSize * assetPrice * 100.0) / selectedLeverage
    val availableBalance = wallet?.availableBalance ?: 0.0
    val hasSufficientMargin = availableBalance >= marginRequired

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalNavyDark)
            .testTag("trading_terminal_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // --- Asset Selector Chips Carousel ---
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(assets) { asset ->
                    val isSelected = asset.symbol == selectedSymbol
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) RoyalGold else RoyalNavyCard)
                            .border(
                                1.dp,
                                if (isSelected) RoyalGold else RoyalNavyBorder,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedSymbol = asset.symbol }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("asset_chip_${asset.symbol.replace("/", "_")}")
                    ) {
                        Text(
                            text = asset.symbol,
                            color = if (isSelected) Color.Black else TextPrimary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // --- Current Asset Price Header ---
        item {
            if (currentAsset != null) {
                val isPositive = currentAsset.changePercent24h >= 0
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RoyalNavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = currentAsset.symbol,
                                    color = TextPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                RoyalTag(text = currentAsset.category, color = RoyalCyan)
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = { viewModel.toggleWatchlist(currentAsset.symbol) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = "Watchlist",
                                        tint = if (isStarred) RoyalGold else TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${currentAsset.name} • Spread: ${currentAsset.spreadPips} pips",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "$%.4f".format(currentAsset.price),
                                color = TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isPositive) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                    contentDescription = null,
                                    tint = if (isPositive) RoyalProfitGreen else RoyalLossRed,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "%s%.2f%%".format(if (isPositive) "+" else "", currentAsset.changePercent24h),
                                    color = if (isPositive) RoyalProfitGreen else RoyalLossRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Interactive Chart ---
        item {
            if (currentAsset != null) {
                RoyalTradingChart(
                    symbol = currentAsset.symbol,
                    basePrice = currentAsset.price,
                    isPositive = currentAsset.changePercent24h >= 0
                )
            }
        }

        // --- Order Placement Terminal ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, RoyalNavyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "INSTANT EXECUTION",
                            color = RoyalGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDemoMode) RoyalGold.copy(alpha = 0.15f) else RoyalProfitGreen.copy(alpha = 0.15f))
                                .border(1.dp, if (isDemoMode) RoyalGold.copy(alpha = 0.4f) else RoyalProfitGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .clickable { onToggleDemoMode() }
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (isDemoMode) "DEMO ORDER (Virtual)" else "LIVE ORDER (Real Funds)",
                                color = if (isDemoMode) RoyalGold else RoyalProfitGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // BUY vs SELL Toggle Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { orderType = "BUY" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (orderType == "BUY") RoyalProfitGreen else RoyalNavyElevated,
                                contentColor = if (orderType == "BUY") Color.Black else TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("order_buy_button")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("BUY (Long)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("$%.4f".format(assetPrice), fontSize = 10.sp)
                            }
                        }

                        Button(
                            onClick = { orderType = "SELL" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (orderType == "SELL") RoyalLossRed else RoyalNavyElevated,
                                contentColor = if (orderType == "SELL") Color.White else TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("order_sell_button")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("SELL (Short)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("$%.4f".format(assetPrice), fontSize = 10.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Lot Size selector
                    Text("Lot Size / Position Scale:", color = TextSecondary, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0.01, 0.05, 0.10, 0.50, 1.00).forEach { size ->
                            val isSelected = lotSize == size
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) RoyalGold.copy(alpha = 0.2f) else RoyalNavyElevated)
                                    .border(
                                        1.dp,
                                        if (isSelected) RoyalGold else RoyalNavyBorder,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable { lotSize = size }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "%.2f".format(size),
                                    color = if (isSelected) RoyalGold else TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Leverage Selector
                    Text("Leverage Ratio:", color = TextSecondary, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(5, 10, 25, 50, 100).forEach { lev ->
                            val isSelected = selectedLeverage == lev
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) RoyalCyan.copy(alpha = 0.2f) else RoyalNavyElevated)
                                    .border(
                                        1.dp,
                                        if (isSelected) RoyalCyan else RoyalNavyBorder,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable { selectedLeverage = lev }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${lev}x",
                                    color = if (isSelected) RoyalCyan else TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Optional SL / TP Inputs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = stopLossInput,
                            onValueChange = { stopLossInput = it },
                            label = { Text("Stop Loss (opt)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalGold,
                                unfocusedBorderColor = RoyalNavyBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        OutlinedTextField(
                            value = takeProfitInput,
                            onValueChange = { takeProfitInput = it },
                            label = { Text("Take Profit (opt)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalGold,
                                unfocusedBorderColor = RoyalNavyBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Margin Requirement Summary
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(RoyalNavyDark.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Required Margin", color = TextSecondary, fontSize = 11.sp)
                            Text("$%.2f USD".format(marginRequired), color = RoyalGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Available Balance", color = TextSecondary, fontSize = 11.sp)
                            Text(
                                text = "$%.2f USD".format(availableBalance),
                                color = if (hasSufficientMargin) RoyalProfitGreen else RoyalLossRed,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Submit Order Button
                    Button(
                        onClick = { showConfirmDialog = true },
                        enabled = hasSufficientMargin,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (orderType == "BUY") RoyalProfitGreen else RoyalLossRed,
                            disabledContainerColor = RoyalNavyElevated
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("execute_order_btn")
                    ) {
                        Text(
                            text = if (hasSufficientMargin) "Execute $orderType $selectedSymbol" else "Insufficient Margin",
                            color = if (orderType == "BUY") Color.Black else Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (!hasSufficientMargin && !isDemoMode) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(RoyalGold.copy(alpha = 0.1f))
                                .border(1.dp, RoyalGold.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Live account has $0.00. Switch to Demo for $10k practice funds.",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = { onToggleDemoMode() },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Try Demo", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // --- Positions & History Tabs ---
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = RoyalNavyCard,
                contentColor = RoyalGold,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = RoyalGold
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            "Open Positions (${openPositions.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            "Closed History (${closedTrades.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }
        }

        // --- Positions List / Closed Trades List ---
        if (selectedTab == 0) {
            if (openPositions.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No active positions open. Place an order above to begin trading.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(openPositions) { pos ->
                    val posAsset = assets.find { it.symbol == pos.symbol }
                    val currentPrice = posAsset?.price ?: pos.currentPrice
                    val diff = if (pos.type == "BUY") currentPrice - pos.entryPrice else pos.entryPrice - currentPrice
                    val livePnl = (diff / pos.entryPrice) * pos.marginUsed * pos.leverage
                    val isProfit = livePnl >= 0

                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, RoyalNavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(pos.symbol, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    RoyalTag(
                                        text = pos.type,
                                        color = if (pos.type == "BUY") RoyalProfitGreen else RoyalLossRed
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${pos.lotSize} lots • ${pos.leverage}x", color = TextSecondary, fontSize = 11.sp)
                                }

                                Text(
                                    text = "%s$%.2f".format(if (isProfit) "+" else "", livePnl),
                                    color = if (isProfit) RoyalProfitGreen else RoyalLossRed,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Entry: $%.4f".format(pos.entryPrice), color = TextSecondary, fontSize = 11.sp)
                                Text("Current: $%.4f".format(currentPrice), color = TextSecondary, fontSize = 11.sp)
                                Text("Margin: $%.2f".format(pos.marginUsed), color = TextSecondary, fontSize = 11.sp)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = {
                                    viewModel.closePosition(
                                        positionId = pos.id,
                                        onSuccess = {},
                                        onError = { viewModel.showMessage(it) }
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalNavyElevated,
                                    contentColor = RoyalGold
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("close_pos_${pos.id}")
                            ) {
                                Text("Close Position (Market)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            if (closedTrades.isEmpty()) {
                item {
                    Text("No closed trades recorded yet.", color = TextSecondary, fontSize = 12.sp)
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
                                    text = "Entry: $%.4f -> Exit: $%.4f".format(trade.entryPrice, trade.exitPrice ?: trade.currentPrice),
                                    color = TextSecondary,
                                    fontSize = 10.sp
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "%s$%.2f".format(if (isProfit) "+" else "", trade.pnl ?: 0.0),
                                    color = if (isProfit) RoyalProfitGreen else RoyalLossRed,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("Settled", color = TextTertiary, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation Dialog
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = RoyalNavyCard,
            title = {
                Text(
                    text = "Confirm $orderType Order",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Symbol: $selectedSymbol", color = TextPrimary)
                    Text("Side: $orderType @ $%.4f".format(assetPrice), color = if (orderType == "BUY") RoyalProfitGreen else RoyalLossRed)
                    Text("Lots: $lotSize • Leverage: ${selectedLeverage}x", color = TextSecondary)
                    Text("Margin Required: $%.2f USD".format(marginRequired), color = RoyalGold, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        viewModel.placeTrade(
                            symbol = selectedSymbol,
                            type = orderType,
                            lotSize = lotSize,
                            leverage = selectedLeverage,
                            stopLoss = stopLossInput.toDoubleOrNull(),
                            takeProfit = takeProfitInput.toDoubleOrNull(),
                            onSuccess = {},
                            onError = { viewModel.showMessage(it) }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (orderType == "BUY") RoyalProfitGreen else RoyalLossRed
                    )
                ) {
                    Text("Confirm & Execute", color = if (orderType == "BUY") Color.Black else Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
