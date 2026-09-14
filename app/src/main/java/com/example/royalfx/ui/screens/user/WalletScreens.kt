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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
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
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.royalfx.data.model.DepositRequestEntity
import com.example.royalfx.data.model.PaymentMethodEntity
import com.example.royalfx.data.model.TransactionEntity
import com.example.royalfx.data.model.WalletEntity
import com.example.royalfx.data.model.WithdrawalRequestEntity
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
fun WalletScreen(
    wallet: WalletEntity?,
    deposits: List<DepositRequestEntity>,
    withdrawals: List<WithdrawalRequestEntity>,
    transactions: List<TransactionEntity>,
    onNavigateToDeposit: () -> Unit,
    onNavigateToWithdraw: () -> Unit
) {
    val totalBalance = wallet?.balance ?: 0.0
    val availableBalance = wallet?.availableBalance ?: 0.0
    val lockedBalance = wallet?.lockedBalance ?: 0.0
    val tradingBalance = wallet?.tradingBalance ?: 0.0

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Transactions, 1: Deposits, 2: Withdrawals

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalNavyDark)
            .testTag("wallet_screen_container"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Balance Summary Hero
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
                        text = "TOTAL WALLET EQUITY",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$%,.2f".format(totalBalance),
                        color = TextPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onNavigateToDeposit,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("wallet_deposit_btn")
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Deposit", color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onNavigateToWithdraw,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalNavyElevated),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("wallet_withdraw_btn")
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Withdraw", color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(RoyalNavyDark.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SubBalanceItem(label = "Available", value = "$%,.2f".format(availableBalance), color = RoyalProfitGreen)
                        SubBalanceItem(label = "In Trades", value = "$%,.2f".format(tradingBalance), color = RoyalCyan)
                        SubBalanceItem(label = "In Savings", value = "$%,.2f".format(lockedBalance), color = RoyalGold)
                    }
                }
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
                    text = { Text("Transactions (${transactions.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Deposits (${deposits.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Withdrawals (${withdrawals.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        // List contents
        when (selectedTab) {
            0 -> {
                if (transactions.isEmpty()) {
                    item { Text("No transactions recorded.", color = TextSecondary, fontSize = 12.sp) }
                } else {
                    items(transactions) { tx ->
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
                                    val dateStr = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(tx.date))
                                    Text(dateStr, color = TextTertiary, fontSize = 10.sp)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("$%,.2f".format(tx.amount), color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    val stColor = when (tx.status) {
                                        "Completed", "Approved" -> RoyalProfitGreen
                                        "Pending" -> RoyalGold
                                        else -> RoyalLossRed
                                    }
                                    Text(tx.status, color = stColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                if (deposits.isEmpty()) {
                    item { Text("No deposit history.", color = TextSecondary, fontSize = 12.sp) }
                } else {
                    items(deposits) { dep ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, RoyalNavyBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(dep.paymentMethodName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("$%,.2f".format(dep.amount), color = RoyalGold, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Ref: ${dep.referenceNumber}", color = TextSecondary, fontSize = 11.sp)
                                if (dep.proofNote != null) {
                                    Text("Note: ${dep.proofNote}", color = TextTertiary, fontSize = 10.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val dateStr = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(dep.createdAt))
                                    Text(dateStr, color = TextTertiary, fontSize = 10.sp)
                                    val stColor = when (dep.status) {
                                        "Approved" -> RoyalProfitGreen
                                        "Pending" -> RoyalGold
                                        else -> RoyalLossRed
                                    }
                                    Text(dep.status, color = stColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                if (withdrawals.isEmpty()) {
                    item { Text("No withdrawal history.", color = TextSecondary, fontSize = 12.sp) }
                } else {
                    items(withdrawals) { wth ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, RoyalNavyBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(wth.withdrawalMethod, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("$%,.2f".format(wth.amount), color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Destination: ${wth.destinationDetails}", color = TextSecondary, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val dateStr = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(wth.createdAt))
                                    Text(dateStr, color = TextTertiary, fontSize = 10.sp)
                                    val stColor = when (wth.status) {
                                        "Approved" -> RoyalProfitGreen
                                        "Pending" -> RoyalGold
                                        else -> RoyalLossRed
                                    }
                                    Text(wth.status, color = stColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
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
fun DepositScreen(
    viewModel: RoyalFxViewModel,
    paymentMethods: List<PaymentMethodEntity>,
    onDepositSubmitted: () -> Unit,
    onBack: () -> Unit
) {
    var selectedMethod by remember { mutableStateOf(paymentMethods.firstOrNull()?.name ?: "Bank Wire (Swift/SEPA)") }
    var amountInput by remember { mutableStateOf("1000") }
    var proofNote by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val clipboardManager = LocalClipboardManager.current
    val currentPaymentMethod = paymentMethods.find { it.name == selectedMethod } ?: paymentMethods.firstOrNull()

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
            Text("Deposit Funds", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Cancel", color = RoyalGold, fontSize = 13.sp, modifier = Modifier.clickable { onBack() })
        }

        Text(
            text = "Select your preferred payment rail to fund your live demo trading account.",
            color = TextSecondary,
            fontSize = 12.sp
        )

        if (errorMessage != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalLossRed.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(errorMessage ?: "", color = RoyalLossRed, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
            }
        }

        // Payment Method Selector
        Text("Payment Rail:", color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        paymentMethods.forEach { method ->
            val isSelected = method.name == selectedMethod
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) RoyalNavyElevated else RoyalNavyCard
                ),
                border = BorderStroke(1.dp, if (isSelected) RoyalGold else RoyalNavyBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedMethod = method.name }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val icon = when {
                        method.category.contains("Crypto", ignoreCase = true) -> Icons.Default.CurrencyBitcoin
                        method.category.contains("Card", ignoreCase = true) -> Icons.Default.CreditCard
                        method.category.contains("Mobile", ignoreCase = true) -> Icons.Default.PhoneAndroid
                        else -> Icons.Default.AccountBalance
                    }
                    Icon(icon, contentDescription = null, tint = if (isSelected) RoyalGold else TextSecondary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(method.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(method.instructions, color = TextSecondary, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
        }

        // Method Instructions Box
        if (currentPaymentMethod != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, RoyalNavyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Payment Destination Details", color = RoyalCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(currentPaymentMethod.instructions, color = TextPrimary, fontSize = 12.sp)

                    if (currentPaymentMethod.referenceInfo.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(RoyalNavyDark, RoundedCornerShape(6.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(currentPaymentMethod.referenceInfo, color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(currentPaymentMethod.referenceInfo))
                                    viewModel.showMessage("Address copied to clipboard")
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = TextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Amount Input
        Text("Deposit Amount (USD):", color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = amountInput,
            onValueChange = { amountInput = it },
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

        // Quick Amount Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("250", "500", "1000", "2500", "5000").forEach { preset ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(RoyalNavyElevated)
                        .clickable { amountInput = preset }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$$preset", color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Proof / Reference Note
        Text("Transaction Reference / Proof Note:", color = TextSecondary, fontSize = 11.sp)
        OutlinedTextField(
            value = proofNote,
            onValueChange = { proofNote = it },
            placeholder = { Text("e.g. Wire transfer TxID #894210 or bank receipt") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalGold,
                unfocusedBorderColor = RoyalNavyBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                val amt = amountInput.toDoubleOrNull()
                if (amt == null || amt <= 0) {
                    errorMessage = "Please enter a valid deposit amount"
                    return@Button
                }
                isSubmitting = true
                viewModel.submitDeposit(
                    amount = amt,
                    methodName = selectedMethod,
                    proofNote = proofNote,
                    onSuccess = {
                        isSubmitting = false
                        onDepositSubmitted()
                    },
                    onError = {
                        isSubmitting = false
                        errorMessage = it
                    }
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("submit_deposit_btn")
        ) {
            Text(
                text = if (isSubmitting) "Submitting..." else "Submit Deposit Request",
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun WithdrawScreen(
    viewModel: RoyalFxViewModel,
    wallet: WalletEntity?,
    onWithdrawalSubmitted: () -> Unit,
    onBack: () -> Unit
) {
    val availableBalance = wallet?.availableBalance ?: 0.0
    var amountInput by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("Bank Wire Transfer (IBAN)") }
    var destinationDetails by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val methods = listOf(
        "Bank Wire Transfer (IBAN)",
        "Crypto USDT (TRC-20)",
        "Crypto Bitcoin (BTC)",
        "Credit / Debit Card",
        "Mobile Money Transfer"
    )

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
            Text("Withdraw Funds", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Cancel", color = RoyalGold, fontSize = 13.sp, modifier = Modifier.clickable { onBack() })
        }

        // Available balance pill
        Card(
            colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, RoyalNavyBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Available for Withdrawal:", color = TextSecondary, fontSize = 12.sp)
                Text("$%,.2f USD".format(availableBalance), color = RoyalProfitGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (errorMessage != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalLossRed.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(errorMessage ?: "", color = RoyalLossRed, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
            }
        }

        // Amount Input
        Text("Withdrawal Amount:", color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = amountInput,
            onValueChange = { amountInput = it },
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

        // Percentage chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(0.25 to "25%", 0.50 to "50%", 0.75 to "75%", 1.00 to "100%").forEach { (frac, label) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(RoyalNavyElevated)
                        .clickable { amountInput = "%.2f".format(availableBalance * frac) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Method selector
        Text("Withdrawal Destination Rail:", color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        methods.forEach { method ->
            val isSelected = method == selectedMethod
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) RoyalNavyElevated else RoyalNavyCard
                ),
                border = BorderStroke(1.dp, if (isSelected) RoyalGold else RoyalNavyBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedMethod = method }
            ) {
                Text(
                    text = method,
                    color = if (isSelected) RoyalGold else TextPrimary,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Destination Details
        Text("Destination Account / Wallet Address:", color = TextSecondary, fontSize = 11.sp)
        OutlinedTextField(
            value = destinationDetails,
            onValueChange = { destinationDetails = it },
            placeholder = { Text("e.g. IBAN GB29... or TR7NHqjeE...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalGold,
                unfocusedBorderColor = RoyalNavyBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                val amt = amountInput.toDoubleOrNull()
                if (amt == null || amt <= 0) {
                    errorMessage = "Please enter a valid withdrawal amount"
                    return@Button
                }
                if (amt > availableBalance) {
                    errorMessage = "Insufficient available balance ($%,.2f)".format(availableBalance)
                    return@Button
                }
                if (destinationDetails.isBlank()) {
                    errorMessage = "Please enter destination account or wallet address"
                    return@Button
                }
                isSubmitting = true
                viewModel.submitWithdrawal(
                    amount = amt,
                    method = selectedMethod,
                    destDetails = destinationDetails,
                    onSuccess = {
                        isSubmitting = false
                        onWithdrawalSubmitted()
                    },
                    onError = {
                        isSubmitting = false
                        errorMessage = it
                    }
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("submit_withdraw_btn")
        ) {
            Text(
                text = if (isSubmitting) "Submitting..." else "Submit Withdrawal Request",
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}
