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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.royalfx.data.model.SavingsPlanEntity
import com.example.royalfx.data.model.UserInvestmentEntity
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
fun InvestmentsScreen(
    viewModel: RoyalFxViewModel,
    plans: List<SavingsPlanEntity>,
    userInvestments: List<UserInvestmentEntity>,
    wallet: WalletEntity?
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Available Plans, 1: My Investments
    var selectedPlanForInvest by remember { mutableStateOf<SavingsPlanEntity?>(null) }
    var investAmountInput by remember { mutableStateOf("") }
    var investError by remember { mutableStateOf<String?>(null) }

    val availableBalance = wallet?.availableBalance ?: 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalNavyDark)
            .testTag("savings_screen_container"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Column {
                Text("Structured Savings Vaults", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Compounding fixed yield algorithmic plans with automated settlement upon maturity.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        // Tabs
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
                    text = { Text("Available Plans (${plans.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Active Vaults (${userInvestments.filter { it.status == "ACTIVE" }.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        if (selectedTab == 0) {
            items(plans) { plan ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RoyalNavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(plan.name, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("${plan.durationDays} Days Maturity Horizon", color = TextSecondary, fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(RoyalProfitGreen.copy(alpha = 0.2f))
                                    .border(1.dp, RoyalProfitGreen.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "+${plan.demonstrationRate.toInt()}% YIELD",
                                    color = RoyalProfitGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(plan.description, color = TextSecondary, fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(RoyalNavyDark.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Min Principal", color = TextSecondary, fontSize = 10.sp)
                                Text("$%,.0f".format(plan.minAmount), color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("Max Principal", color = TextSecondary, fontSize = 10.sp)
                                Text("$%,.0f".format(plan.maxAmount), color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("Term", color = TextSecondary, fontSize = 10.sp)
                                Text("${plan.durationDays} Days", color = RoyalCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                selectedPlanForInvest = plan
                                investAmountInput = "%.0f".format(plan.minAmount)
                                investError = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("invest_plan_${plan.id}")
                        ) {
                            Text("Subscribe to ${plan.name}", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        } else {
            if (userInvestments.isEmpty()) {
                item {
                    Text(
                        text = "You do not have any savings vaults yet. Select a plan to begin.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(userInvestments) { inv ->
                    val isSettled = inv.status == "COMPLETED"
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isSettled) RoyalNavyBorder else RoyalGold.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isSettled) Icons.Default.CheckCircle else Icons.Default.Savings,
                                        contentDescription = null,
                                        tint = if (isSettled) RoyalProfitGreen else RoyalGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(inv.planName, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }

                                Text(
                                    text = inv.status,
                                    color = if (isSettled) RoyalProfitGreen else RoyalGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Principal Locked", color = TextSecondary, fontSize = 10.sp)
                                    Text("$%,.2f".format(inv.amount), color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Column {
                                    Text("Yield Rate", color = TextSecondary, fontSize = 10.sp)
                                    Text("+${inv.demonstrationRate.toInt()}%", color = RoyalProfitGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Projected Payout", color = TextSecondary, fontSize = 10.sp)
                                    Text("$%,.2f".format(inv.totalProjectedAmount), color = RoyalGold, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }

                            if (!isSettled) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        viewModel.claimInvestment(inv, onSuccess = {}, onError = { viewModel.showMessage(it) })
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalProfitGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("claim_inv_${inv.id}")
                                ) {
                                    Text("Settle & Claim $%,.2f Yield".format(inv.projectedReturn), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Subscribe Dialog
    if (selectedPlanForInvest != null) {
        val plan = selectedPlanForInvest!!
        val amt = investAmountInput.toDoubleOrNull() ?: 0.0
        val estYield = amt * (plan.demonstrationRate / 100.0)
        val totalEst = amt + estYield

        AlertDialog(
            onDismissRequest = { selectedPlanForInvest = null },
            containerColor = RoyalNavyCard,
            title = { Text("Subscribe to ${plan.name}", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter principal investment amount:", color = TextSecondary, fontSize = 12.sp)
                    OutlinedTextField(
                        value = investAmountInput,
                        onValueChange = { investAmountInput = it; investError = null },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = RoyalNavyBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    if (investError != null) {
                        Text(investError ?: "", color = RoyalLossRed, fontSize = 11.sp)
                    }

                    Text("Allowed: $%,.0f to $%,.0f".format(plan.minAmount, plan.maxAmount), color = TextTertiary, fontSize = 10.sp)
                    Text("Available Wallet Balance: $%,.2f".format(availableBalance), color = TextSecondary, fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(RoyalNavyBorder))
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Demonstration Yield:", color = TextSecondary, fontSize = 12.sp)
                        Text("+${plan.demonstrationRate.toInt()}% ($%,.2f)".format(estYield), color = RoyalProfitGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Return at Maturity:", color = TextSecondary, fontSize = 12.sp)
                        Text("$%,.2f USD".format(totalEst), color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val inputAmt = investAmountInput.toDoubleOrNull()
                        if (inputAmt == null || inputAmt < plan.minAmount || inputAmt > plan.maxAmount) {
                            investError = "Amount must be between $%,.0f and $%,.0f".format(plan.minAmount, plan.maxAmount)
                            return@Button
                        }
                        if (inputAmt > availableBalance) {
                            investError = "Insufficient available balance ($%,.2f)".format(availableBalance)
                            return@Button
                        }
                        viewModel.createInvestment(
                            plan = plan,
                            amount = inputAmt,
                            onSuccess = { selectedPlanForInvest = null },
                            onError = { investError = it }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold)
                ) {
                    Text("Lock & Invest", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { selectedPlanForInvest = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
