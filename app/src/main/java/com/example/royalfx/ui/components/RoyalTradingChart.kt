package com.example.royalfx.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.RoyalCyan
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalLossRed
import com.example.ui.theme.RoyalNavyBorder
import com.example.ui.theme.RoyalNavyCard
import com.example.ui.theme.RoyalNavyElevated
import com.example.ui.theme.RoyalProfitGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.random.Random

data class CandlePoint(
    val timeLabel: String,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double
)

@Composable
fun RoyalTradingChart(
    symbol: String,
    basePrice: Double,
    modifier: Modifier = Modifier,
    isPositive: Boolean = true
) {
    var selectedInterval by remember { mutableStateOf("15m") }
    var chartType by remember { mutableStateOf("CANDLE") } // "CANDLE" or "LINE"
    val intervals = listOf("1m", "15m", "1h", "1D")

    // Generate realistic multi-point series based on basePrice and interval
    val candlePoints = remember(symbol, basePrice, selectedInterval) {
        generateCandles(basePrice, selectedInterval, 24)
    }

    val textMeasurer = rememberTextMeasurer()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(RoyalNavyCard, RoundedCornerShape(12.dp))
            .padding(12.dp)
            .testTag("trading_chart_container")
    ) {
        // Controls Row: Time intervals + Chart Type toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                intervals.forEach { interval ->
                    val isSelected = interval == selectedInterval
                    Box(
                        modifier = Modifier
                            .background(
                                if (isSelected) RoyalGold.copy(alpha = 0.2f) else RoyalNavyElevated,
                                RoundedCornerShape(6.dp)
                            )
                            .clickable { selectedInterval = interval }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("chart_interval_$interval")
                    ) {
                        Text(
                            text = interval,
                            color = if (isSelected) RoyalGold else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // Chart Type Toggle
            Row(
                modifier = Modifier
                    .background(RoyalNavyElevated, RoundedCornerShape(6.dp))
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            if (chartType == "CANDLE") RoyalGold else Color.Transparent,
                            RoundedCornerShape(4.dp)
                        )
                        .clickable { chartType = "CANDLE" }
                        .padding(4.dp)
                        .testTag("chart_type_candle")
                ) {
                    Icon(
                        imageVector = Icons.Default.ViewWeek,
                        contentDescription = "Candlestick Chart",
                        tint = if (chartType == "CANDLE") Color.Black else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            if (chartType == "LINE") RoyalGold else Color.Transparent,
                            RoundedCornerShape(4.dp)
                        )
                        .clickable { chartType = "LINE" }
                        .padding(4.dp)
                        .testTag("chart_type_line")
                ) {
                    Icon(
                        imageVector = Icons.Default.ShowChart,
                        contentDescription = "Line Chart",
                        tint = if (chartType == "LINE") Color.Black else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Price Axis summary
        val minPrice = candlePoints.minOf { it.low }
        val maxPrice = candlePoints.maxOf { it.high }
        val currentPrice = candlePoints.last().close

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "H: $%.4f".format(maxPrice),
                color = TextSecondary,
                fontSize = 11.sp
            )
            Text(
                text = "L: $%.4f".format(minPrice),
                color = TextSecondary,
                fontSize = 11.sp
            )
            Text(
                text = "Vol: $%.0f".format(candlePoints.sumOf { it.volume }),
                color = TextSecondary,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Canvas Chart
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .testTag("interactive_canvas")
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val chartBottom = canvasHeight * 0.82f
            val volumeHeight = canvasHeight * 0.16f
            val priceRange = (maxPrice - minPrice).coerceAtLeast(0.0001)

            // Draw horizontal grid lines (3 levels)
            val gridSteps = 3
            for (i in 0..gridSteps) {
                val y = chartBottom * (i.toFloat() / gridSteps)
                val priceAtGrid = maxPrice - (priceRange * (i.toDouble() / gridSteps))
                drawLine(
                    color = RoyalNavyBorder.copy(alpha = 0.5f),
                    start = Offset(0f, y),
                    end = Offset(canvasWidth, y),
                    strokeWidth = 1f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
                // Draw price label
                drawText(
                    textMeasurer = textMeasurer,
                    text = "$%.4f".format(priceAtGrid),
                    topLeft = Offset(canvasWidth - 65f, (y - 14f).coerceAtLeast(0f)),
                    style = TextStyle(color = TextSecondary.copy(alpha = 0.6f), fontSize = 9.sp)
                )
            }

            val stepX = canvasWidth / (candlePoints.size + 1)

            if (chartType == "CANDLE") {
                val candleWidth = (stepX * 0.55f).coerceAtLeast(3f)

                candlePoints.forEachIndexed { index, candle ->
                    val x = (index + 1) * stepX
                    val openY = chartBottom - ((candle.open - minPrice) / priceRange * chartBottom).toFloat()
                    val closeY = chartBottom - ((candle.close - minPrice) / priceRange * chartBottom).toFloat()
                    val highY = chartBottom - ((candle.high - minPrice) / priceRange * chartBottom).toFloat()
                    val lowY = chartBottom - ((candle.low - minPrice) / priceRange * chartBottom).toFloat()

                    val isBull = candle.close >= candle.open
                    val candleColor = if (isBull) RoyalProfitGreen else RoyalLossRed

                    // Draw wick (high to low)
                    drawLine(
                        color = candleColor,
                        start = Offset(x, highY),
                        end = Offset(x, lowY),
                        strokeWidth = 2f
                    )

                    // Draw candle body
                    val topBody = minOf(openY, closeY)
                    val bodyHeight = kotlin.math.abs(closeY - openY).coerceAtLeast(2f)
                    drawRect(
                        color = candleColor,
                        topLeft = Offset(x - (candleWidth / 2), topBody),
                        size = Size(candleWidth, bodyHeight)
                    )

                    // Draw volume bar at bottom
                    val maxVol = 1000.0
                    val vHeight = (candle.volume / maxVol * volumeHeight).toFloat().coerceIn(4f, volumeHeight)
                    drawRect(
                        color = candleColor.copy(alpha = 0.35f),
                        topLeft = Offset(x - (candleWidth / 2), canvasHeight - vHeight),
                        size = Size(candleWidth, vHeight)
                    )
                }
            } else {
                // Line chart with smooth fill gradient
                val linePath = Path()
                val fillPath = Path()

                candlePoints.forEachIndexed { index, candle ->
                    val x = (index + 1) * stepX
                    val y = chartBottom - ((candle.close - minPrice) / priceRange * chartBottom).toFloat()

                    if (index == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, chartBottom)
                        fillPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }

                val lastX = candlePoints.size * stepX
                fillPath.lineTo(lastX, chartBottom)
                fillPath.close()

                val mainColor = if (isPositive) RoyalCyan else RoyalLossRed

                // Draw Gradient Fill
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(mainColor.copy(alpha = 0.25f), Color.Transparent),
                        startY = 0f,
                        endY = chartBottom
                    )
                )

                // Draw Line
                drawPath(
                    path = linePath,
                    color = mainColor,
                    style = Stroke(width = 3f)
                )
            }

            // Current price horizontal guide line
            val currentY = chartBottom - ((currentPrice - minPrice) / priceRange * chartBottom).toFloat()
            drawLine(
                color = RoyalGold,
                start = Offset(0f, currentY),
                end = Offset(canvasWidth, currentY),
                strokeWidth = 1.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f)
            )

            // Current price badge on axis
            val badgeWidth = 72f
            val badgeHeight = 18f
            drawRoundRect(
                color = RoyalGold,
                topLeft = Offset(canvasWidth - badgeWidth - 4f, currentY - (badgeHeight / 2)),
                size = Size(badgeWidth, badgeHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )
            drawText(
                textMeasurer = textMeasurer,
                text = "$%.4f".format(currentPrice),
                topLeft = Offset(canvasWidth - badgeWidth + 2f, currentY - 7f),
                style = TextStyle(color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            )
        }
    }
}

private fun generateCandles(basePrice: Double, interval: String, count: Int): List<CandlePoint> {
    val list = mutableListOf<CandlePoint>()
    var curr = basePrice * 0.985
    val random = Random(basePrice.hashCode() + interval.hashCode())

    for (i in 0 until count) {
        val pctChange = (random.nextDouble(-1.2, 1.3) / 100.0)
        val open = curr
        val close = open * (1.0 + pctChange)
        val high = maxOf(open, close) * (1.0 + (random.nextDouble(0.05, 0.4) / 100.0))
        val low = minOf(open, close) * (1.0 - (random.nextDouble(0.05, 0.4) / 100.0))
        val volume = random.nextDouble(200.0, 950.0)

        list.add(
            CandlePoint(
                timeLabel = "${i * 15}m",
                open = open,
                high = high,
                low = low,
                close = close,
                volume = volume
            )
        )
        curr = close
    }
    // Make last candle match basePrice
    val last = list.last()
    list[list.lastIndex] = last.copy(close = basePrice, high = maxOf(last.high, basePrice), low = minOf(last.low, basePrice))
    return list
}
