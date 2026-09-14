package com.example.royalfx.ui.screens.admin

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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.ShowChart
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
import com.example.royalfx.data.model.AdminAuditLogEntity
import com.example.royalfx.data.model.AssetEntity
import com.example.royalfx.data.model.DepositRequestEntity
import com.example.royalfx.data.model.SavingsPlanEntity
import com.example.royalfx.data.model.TradePositionEntity
import com.example.royalfx.data.model.UserEntity
import com.example.royalfx.data.model.WithdrawalRequestEntity
import com.example.royalfx.ui.components.RoyalMetricCard
import com.example.royalfx.ui.components.RoyalTag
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
fun AdminDashboardScreen(
    viewModel: RoyalFxViewModel,
    users: List<UserEntity>,
    allDeposits: List<DepositRequestEntity>,
    pendingDeposits: List<DepositRequestEntity>,
    allWithdrawals: List<WithdrawalRequestEntity>,
    pendingWithdrawals: List<WithdrawalRequestEntity>,
    trades: List<TradePositionEntity>,
    assets: List<AssetEntity>,
    savingsPlans: List<SavingsPlanEntity>,
    auditLogs: List<AdminAuditLogEntity>,
    onLogout: () -> Unit = {}
) {
    var selectedSectionIndex by remember { mutableIntStateOf(0) }
    val sections = listOf("Deposits (${pendingDeposits.size})", "Withdrawals (${pendingWithdrawals.size})", "Users (${users.size})", "Markets (${assets.size})", "Savings", "Audit Logs")

    // Modals
    var depositToReject by remember { mutableStateOf<DepositRequestEntity?>(null) }
    var rejectionReasonInput by remember { mutableStateOf("") }

    var withdrawalToReject by remember { mutableStateOf<WithdrawalRequestEntity?>(null) }
    var withdrawalRejectionReasonInput by remember { mutableStateOf("") }

    var userToMessage by remember { mutableStateOf<UserEntity?>(null) }
    var broadcastTitleInput by remember { mutableStateOf("") }
    var broadcastMessageInput by remember { mutableStateOf("") }

    var assetToEdit by remember { mutableStateOf<AssetEntity?>(null) }
    var editPriceInput by remember { mutableStateOf("") }
    var editSpreadInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalNavyDark)
            .testTag("admin_dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // --- Admin Top Bar ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(RoyalCyan.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = RoyalCyan)
                    }
                    Column {
                        Text("Royal FX Operations", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("Treasury & Compliance Control Panel", color = RoyalCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalLossRed.copy(alpha = 0.2f)),
                    border = BorderStroke(1.dp, RoyalLossRed.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("admin_logout_btn")
                ) {
                    Text("Lock & Sign Out", color = RoyalLossRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- KPI Cards Grid ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoyalMetricCard(
                    title = "Pending Deposits",
                    value = "${pendingDeposits.size}",
                    subtitle = "$%,.0f queue".format(pendingDeposits.sumOf { it.amount }),
                    isPositive = pendingDeposits.isEmpty(),
                    icon = Icons.Default.ArrowDownward,
                    modifier = Modifier.weight(1f)
                )

                RoyalMetricCard(
                    title = "Pending Withdrawals",
                    value = "${pendingWithdrawals.size}",
                    subtitle = "$%,.0f queue".format(pendingWithdrawals.sumOf { it.amount }),
                    isPositive = pendingWithdrawals.isEmpty(),
                    icon = Icons.Default.ArrowUpward,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoyalMetricCard(
                    title = "Registered Users",
                    value = "${users.size}",
                    subtitle = "${users.count { it.accountStatus == "Active" }} Active",
                    isPositive = true,
                    icon = Icons.Default.Group,
                    modifier = Modifier.weight(1f)
                )

                RoyalMetricCard(
                    title = "Active Trades",
                    value = "${trades.count { it.status == "OPEN" }}",
                    subtitle = "${trades.size} total volume",
                    isPositive = true,
                    icon = Icons.Default.CandlestickChart,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // --- Admin Sections Navigation ---
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sections.size) { idx ->
                    val isSelected = selectedSectionIndex == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) RoyalCyan else RoyalNavyCard)
                            .border(1.dp, if (isSelected) RoyalCyan else RoyalNavyBorder, RoundedCornerShape(8.dp))
                            .clickable { selectedSectionIndex = idx }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("admin_sec_tab_$idx")
                    ) {
                        Text(
                            text = sections[idx],
                            color = if (isSelected) Color.Black else TextPrimary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Section 0: Deposits Management
        if (selectedSectionIndex == 0) {
            item {
                Text("DEPOSIT CLEARING QUEUE", color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            if (allDeposits.isEmpty()) {
                item { Text("No deposit requests submitted yet.", color = TextSecondary, fontSize = 12.sp) }
            } else {
                items(allDeposits) { dep ->
                    val isPending = dep.status == "Pending"
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isPending) RoyalNavyElevated else RoyalNavyCard
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isPending) RoyalGold.copy(alpha = 0.5f) else RoyalNavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(dep.userName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(dep.userEmail, color = TextSecondary, fontSize = 11.sp)
                                }
                                Text(
                                    text = "$%,.2f USD".format(dep.amount),
                                    color = RoyalGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Rail: ${dep.paymentMethodName} • Ref: ${dep.referenceNumber}", color = TextSecondary, fontSize = 11.sp)
                            if (!dep.proofNote.isNullOrBlank()) {
                                Text("Proof: ${dep.proofNote}", color = RoyalCyan, fontSize = 11.sp)
                            }
                            if (!dep.adminNote.isNullOrBlank()) {
                                Text("Admin Note: ${dep.adminNote}", color = TextTertiary, fontSize = 10.sp)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (isPending) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { viewModel.adminApproveDeposit(dep.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalProfitGreen),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_approve_dep_${dep.id}")
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Approve & Credit", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }

                                    OutlinedButton(
                                        onClick = { depositToReject = dep },
                                        border = BorderStroke(1.dp, RoyalLossRed),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_reject_dep_${dep.id}")
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = RoyalLossRed, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reject", color = RoyalLossRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val dateStr = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(dep.createdAt))
                                    Text(dateStr, color = TextTertiary, fontSize = 10.sp)
                                    Text(
                                        text = dep.status,
                                        color = if (dep.status == "Approved") RoyalProfitGreen else RoyalLossRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 1: Withdrawals Management
        if (selectedSectionIndex == 1) {
            item {
                Text("WITHDRAWAL COMPLIANCE QUEUE", color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            if (allWithdrawals.isEmpty()) {
                item { Text("No withdrawal requests recorded.", color = TextSecondary, fontSize = 12.sp) }
            } else {
                items(allWithdrawals) { wth ->
                    val isPending = wth.status == "Pending"
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isPending) RoyalNavyElevated else RoyalNavyCard
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isPending) RoyalCyan.copy(alpha = 0.5f) else RoyalNavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(wth.userName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(wth.userEmail, color = TextSecondary, fontSize = 11.sp)
                                }
                                Text(
                                    text = "$%,.2f USD".format(wth.amount),
                                    color = TextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Rail: ${wth.withdrawalMethod}", color = TextSecondary, fontSize = 11.sp)
                            Text("Destination: ${wth.destinationDetails}", color = RoyalGold, fontSize = 11.sp)

                            Spacer(modifier = Modifier.height(10.dp))

                            if (isPending) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { viewModel.adminApproveWithdrawal(wth.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalCyan),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_approve_wth_${wth.id}")
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Approve Dispatch", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }

                                    OutlinedButton(
                                        onClick = { withdrawalToReject = wth },
                                        border = BorderStroke(1.dp, RoyalLossRed),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_reject_wth_${wth.id}")
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = RoyalLossRed, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reject & Refund", color = RoyalLossRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val dateStr = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(wth.createdAt))
                                    Text(dateStr, color = TextTertiary, fontSize = 10.sp)
                                    Text(
                                        text = wth.status,
                                        color = if (wth.status == "Approved") RoyalProfitGreen else RoyalLossRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 2: User Accounts
        if (selectedSectionIndex == 2) {
            item {
                Text("USER ACCOUNTS REGISTRY", color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            items(users) { u ->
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
                            Column {
                                Text(u.fullName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(u.email, color = TextSecondary, fontSize = 11.sp)
                            }
                            RoyalTag(
                                text = u.accountStatus,
                                color = if (u.accountStatus == "Active") RoyalProfitGreen else RoyalLossRed
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Role: ${u.role} • ID: ${u.id} • Phone: ${u.phoneNumber}", color = TextTertiary, fontSize = 10.sp)

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val newStatus = if (u.accountStatus == "Active") "Suspended" else "Active"
                                    viewModel.adminUpdateUserStatus(u.id, newStatus)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (u.accountStatus == "Active") RoyalLossRed.copy(alpha = 0.2f) else RoyalProfitGreen.copy(alpha = 0.2f),
                                    contentColor = if (u.accountStatus == "Active") RoyalLossRed else RoyalProfitGreen
                                ),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (u.accountStatus == "Active") "Suspend" else "Activate", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { userToMessage = u },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavyElevated, contentColor = RoyalCyan),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Notify User", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Market Assets
        if (selectedSectionIndex == 3) {
            item {
                Text("MARKET ASSETS & PRICING", color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            items(assets) { asset ->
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
                                Text(asset.symbol, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                RoyalTag(text = asset.category, color = RoyalCyan)
                            }
                            Text("Spread: ${asset.spreadPips} pips • High: $%.4f • Low: $%.4f".format(asset.high24h, asset.low24h), color = TextSecondary, fontSize = 10.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("$%.4f".format(asset.price), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            IconButton(
                                onClick = {
                                    assetToEdit = asset
                                    editPriceInput = "%.4f".format(asset.price)
                                    editSpreadInput = "%.1f".format(asset.spreadPips)
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Asset", tint = RoyalGold, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Section 4: Savings Plans
        if (selectedSectionIndex == 4) {
            item {
                Text("STRUCTURED SAVINGS PLANS TIERS", color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            items(savingsPlans) { plan ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, RoyalNavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(plan.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("+${plan.demonstrationRate.toInt()}% Yield", color = RoyalProfitGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Term: ${plan.durationDays} Days • Range: $%,.0f to $%,.0f USD".format(plan.minAmount, plan.maxAmount),
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Section 5: Audit Logs
        if (selectedSectionIndex == 5) {
            item {
                Text("COMPLIANCE AUDIT TRAIL", color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            if (auditLogs.isEmpty()) {
                item { Text("No audit events recorded yet.", color = TextSecondary, fontSize = 12.sp) }
            } else {
                items(auditLogs.reversed()) { log ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, RoyalNavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(log.action, color = RoyalCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                val dateStr = SimpleDateFormat("HH:mm:ss dd/MM", Locale.getDefault()).format(Date(log.timestamp))
                                Text(dateStr, color = TextTertiary, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(log.details, color = TextPrimary, fontSize = 11.sp)
                            Text("Admin: ${log.adminEmail}", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }

    // Dialog: Reject Deposit
    if (depositToReject != null) {
        AlertDialog(
            onDismissRequest = { depositToReject = null },
            containerColor = RoyalNavyCard,
            title = { Text("Reject Deposit Request", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Enter justification for rejecting deposit ${depositToReject?.id}:", color = TextSecondary, fontSize = 12.sp)
                    OutlinedTextField(
                        value = rejectionReasonInput,
                        onValueChange = { rejectionReasonInput = it },
                        placeholder = { Text("e.g. Unmatched transfer proof or insufficient KYC") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = RoyalNavyBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val dep = depositToReject ?: return@Button
                        viewModel.adminRejectDeposit(dep.id, rejectionReasonInput.ifBlank { "Rejected by compliance" })
                        depositToReject = null
                        rejectionReasonInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalLossRed)
                ) {
                    Text("Confirm Rejection", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { depositToReject = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Dialog: Reject Withdrawal
    if (withdrawalToReject != null) {
        AlertDialog(
            onDismissRequest = { withdrawalToReject = null },
            containerColor = RoyalNavyCard,
            title = { Text("Reject Withdrawal Request", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Funds will be automatically refunded back to the user's available balance.", color = RoyalProfitGreen, fontSize = 12.sp)
                    OutlinedTextField(
                        value = withdrawalRejectionReasonInput,
                        onValueChange = { withdrawalRejectionReasonInput = it },
                        placeholder = { Text("e.g. Invalid destination address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = RoyalNavyBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val wth = withdrawalToReject ?: return@Button
                        viewModel.adminRejectWithdrawal(wth.id, withdrawalRejectionReasonInput.ifBlank { "Rejected by compliance" })
                        withdrawalToReject = null
                        withdrawalRejectionReasonInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalLossRed)
                ) {
                    Text("Reject & Refund", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { withdrawalToReject = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Dialog: Broadcast Notification to User
    if (userToMessage != null) {
        AlertDialog(
            onDismissRequest = { userToMessage = null },
            containerColor = RoyalNavyCard,
            title = { Text("Send Notification to ${userToMessage?.fullName}", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = broadcastTitleInput,
                        onValueChange = { broadcastTitleInput = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = RoyalNavyBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = broadcastMessageInput,
                        onValueChange = { broadcastMessageInput = it },
                        label = { Text("Message Body") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = RoyalNavyBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val u = userToMessage ?: return@Button
                        if (broadcastTitleInput.isNotBlank() && broadcastMessageInput.isNotBlank()) {
                            viewModel.adminBroadcastNotification(broadcastTitleInput, broadcastMessageInput, u.id)
                        }
                        userToMessage = null
                        broadcastTitleInput = ""
                        broadcastMessageInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold)
                ) {
                    Text("Send Message", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { userToMessage = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Dialog: Edit Asset Price / Spread
    if (assetToEdit != null) {
        val asset = assetToEdit!!
        AlertDialog(
            onDismissRequest = { assetToEdit = null },
            containerColor = RoyalNavyCard,
            title = { Text("Update Price / Spread: ${asset.symbol}", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editPriceInput,
                        onValueChange = { editPriceInput = it },
                        label = { Text("Price (USD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = RoyalNavyBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = editSpreadInput,
                        onValueChange = { editSpreadInput = it },
                        label = { Text("Spread (Pips)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = RoyalNavyBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = editPriceInput.toDoubleOrNull() ?: asset.price
                        val s = editSpreadInput.toDoubleOrNull() ?: asset.spread
                        viewModel.adminSaveAsset(asset.copy(price = p, spread = s))
                        assetToEdit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold)
                ) {
                    Text("Save Changes", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { assetToEdit = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
