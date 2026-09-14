package com.example.royalfx.ui.screens.public_web

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.royalfx.data.model.AssetEntity
import com.example.royalfx.data.model.SavingsPlanEntity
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

@Composable
fun LandingScreen(
    forexAssets: List<AssetEntity>,
    cryptoAssets: List<AssetEntity>,
    savingsPlans: List<SavingsPlanEntity>,
    onExploreMarkets: () -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onLaunchDemo: () -> Unit,
    onAdminClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalNavyDark)
            .testTag("landing_screen_container"),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        // --- Navbar Header ---
        item {
            Surface(
                color = RoyalNavyDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, RoyalNavyBorder.copy(alpha = 0.5f)))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Brush.linearGradient(listOf(RoyalGold, RoyalGoldDark))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("R", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        }
                        Text(
                            text = "ROYAL FX",
                            color = RoyalGold,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onLoginClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalNavyElevated,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("landing_login_btn")
                        ) {
                            Text("Sign In", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = onRegisterClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalGold,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("landing_register_btn")
                        ) {
                            Text("Open Account", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- Hero Section ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(RoyalNavyElevated.copy(alpha = 0.6f), RoyalNavyDark)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 32.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(RoyalGold.copy(alpha = 0.15f))
                            .border(1.dp, RoyalGold.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "★ INSTITUTIONAL FINANCIAL INFRASTRUCTURE",
                            color = RoyalGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Trade Forex, Crypto & Stocks with Royal Precision",
                        color = TextPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        lineHeight = 36.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Experience high-frequency liquidity, tight institutional spreads, professional margin trading, and structured savings vaults in one unified fintech ecosystem.",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onLaunchDemo,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("landing_launch_demo_btn")
                        ) {
                            Text("Launch Live Terminal", color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onExploreMarkets,
                            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("landing_explore_markets_btn")
                        ) {
                            Text("Explore Markets", color = RoyalGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- Live Tickers Preview Carousel ---
        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    text = "LIVE MARKET OVERVIEW",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val previewItems = (forexAssets.take(4) + cryptoAssets.take(4))
                    items(previewItems) { asset ->
                        MarketTickerCard(asset = asset)
                    }
                }
            }
        }

        // --- Platform Features Grid ---
        item {
            Spacer(modifier = Modifier.height(30.dp))
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "WHY ROYAL FX",
                    color = RoyalGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Engineered for Serious Traders",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                val features = listOf(
                    Triple("Deep Multi-Asset Liquidity", "Access Forex majors, minor pairs, top 20 crypto assets, and US blue-chip equities with zero slippage execution.", Icons.Default.CandlestickChart),
                    Triple("Dynamic Leverage up to 100x", "Maximize trading efficiency with flexible margin control, real-time stop-loss protection, and negative balance safeguards.", Icons.Default.Speed),
                    Triple("Structured Savings Vaults", "Compounding fixed yield plans ranging from Starter (30%) to Royal (70%) with automated distribution.", Icons.Default.Savings),
                    Triple("Multi-Rail Deposit & Withdrawal", "Support for Swift/SEPA bank wires, Crypto (USDT TRC20/BTC), instant cards, and mobile payments with proof verification.", Icons.Default.FlashOn)
                )

                features.forEach { (title, desc, icon) ->
                    FeatureCard(title = title, desc = desc, icon = icon)
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        // --- Savings Plans Section ---
        item {
            Spacer(modifier = Modifier.height(30.dp))
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "STRUCTURED WEALTH GENERATION",
                    color = RoyalGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Guaranteed Yield Savings Plans",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select an algorithmic compounding tier that matches your investment horizon.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                savingsPlans.take(3).forEach { plan ->
                    SavingsPlanPreviewCard(plan = plan, onSelect = onLaunchDemo)
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        // --- Security & Trust Section ---
        item {
            Spacer(modifier = Modifier.height(30.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, RoyalNavyBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = RoyalGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Institutional Security Architecture",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val points = listOf(
                        "Segregated customer wallets with cryptographic transaction hashing",
                        "Multi-signature treasury clearance for deposit & withdrawal verification",
                        "Automated margin liquidation limits preventing negative account equity",
                        "24/7 internal auditing and administrative compliance surveillance"
                    )

                    points.forEach { pt ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = RoyalProfitGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(text = pt, color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // --- FAQ Section ---
        item {
            Spacer(modifier = Modifier.height(30.dp))
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "FREQUENTLY ASKED QUESTIONS",
                    color = RoyalGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Questions & Answers",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                FaqAccordionItem(
                    question = "How does simulated live execution work on Royal FX?",
                    answer = "Royal FX provides real-time market data quotes across Forex, Crypto, and Stocks. Orders are executed instantly against simulated deep liquidity books with authentic margin leverage and real-time P/L calculation."
                )
                Spacer(modifier = Modifier.height(8.dp))
                FaqAccordionItem(
                    question = "What are the deposit and withdrawal methods supported?",
                    answer = "Royal FX supports Bank Wire Transfer (SEPA/Swift), Crypto Transfer (USDT TRC20/BTC), instant debit/credit cards, and regional mobile money. All deposits are reviewed and credited by treasury clearance."
                )
                Spacer(modifier = Modifier.height(8.dp))
                FaqAccordionItem(
                    question = "How do the Savings and Investment Plans function?",
                    answer = "Users select a plan ranging from Starter Plan (30%) to Royal Plan (70%), lock a designated capital balance for the plan duration, and receive the guaranteed projected return directly into their available wallet upon completion."
                )
                Spacer(modifier = Modifier.height(8.dp))
                FaqAccordionItem(
                    question = "How can administrators manage platform operations?",
                    answer = "The platform includes a dedicated Admin Portal for approving/rejecting deposits and withdrawals, adjusting asset spreads, managing savings plans, inspecting user accounts, and monitoring the activity audit log."
                )
            }
        }

        // --- Footer ---
        item {
            Spacer(modifier = Modifier.height(36.dp))
            HorizontalDivider(color = RoyalNavyBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ROYAL FX TRADING PLATFORM",
                    color = RoyalGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "© 2026 Royal FX Technologies Inc. All simulated transactions, positions, and balances are securely persisted in local encrypted storage.",
                    color = TextTertiary,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Admin Switch",
                        color = RoyalCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onAdminClick() }
                    )
                    Text(text = "•", color = TextTertiary)
                    Text(
                        text = "Sign In",
                        color = RoyalGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onLoginClick() }
                    )
                    Text(text = "•", color = TextTertiary)
                    Text(
                        text = "Register",
                        color = RoyalGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onRegisterClick() }
                    )
                }
            }
        }
    }
}

@Composable
fun MarketTickerCard(asset: AssetEntity) {
    val isPositive = asset.changePercent24h >= 0
    Card(
        colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, RoyalNavyBorder),
        modifier = Modifier
            .width(150.dp)
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = asset.symbol,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = asset.name,
                color = TextSecondary,
                fontSize = 10.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$%.4f".format(asset.price),
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isPositive) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                    contentDescription = null,
                    tint = if (isPositive) RoyalProfitGreen else RoyalLossRed,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "%s%.2f%%".format(if (isPositive) "+" else "", asset.changePercent24h),
                    color = if (isPositive) RoyalProfitGreen else RoyalLossRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun FeatureCard(title: String, desc: String, icon: ImageVector) {
    Card(
        colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, RoyalNavyBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(RoyalGold.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = RoyalGold,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
fun SavingsPlanPreviewCard(plan: SavingsPlanEntity, onSelect: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = plan.name,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(RoyalProfitGreen.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "+${plan.demonstrationRate.toInt()}% YIELD",
                            color = RoyalProfitGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${plan.durationDays} Days Duration • Min $%.0f - Max $%.0f".format(plan.minAmount, plan.maxAmount),
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }

            Button(
                onClick = onSelect,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Invest", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun FaqAccordionItem(question: String, answer: String) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, RoyalNavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = question,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = RoyalGold,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = answer,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}
