package com.hamedsate.sttrader

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.foundation.Canvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

internal data class MarketInstrument(
    val symbol: String,
    val name: String,
    val price: Double,
    val change: Double,
    val quote: String
)

internal data class Candle(
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double
)

internal object DemoMarkets {
    val instruments = listOf(
        MarketInstrument("BTC", "Bitcoin", 67420.0, 2.40, "USD"),
        MarketInstrument("ETH", "Ethereum", 3520.0, 1.15, "USD"),
        MarketInstrument("SOL", "Solana", 142.80, -0.74, "USD"),
        MarketInstrument("EUR/USD", "Euro / US Dollar", 1.0842, -0.28, "USD"),
        MarketInstrument("GBP/USD", "British Pound / US Dollar", 1.2710, 0.18, "USD"),
        MarketInstrument("AAPL", "Apple", 258.30, 0.45, "USD"),
        MarketInstrument("NVDA", "NVIDIA", 194.50, 1.20, "USD"),
        MarketInstrument("XAU/USD", "Gold", 2345.60, 0.62, "USD"),
        MarketInstrument("WTI", "Crude Oil", 78.40, -0.31, "USD")
    )

    fun find(symbol: String): MarketInstrument =
        instruments.firstOrNull { it.symbol == symbol } ?: instruments.first()

    fun candlesFor(instrument: MarketInstrument): List<Candle> {
        val moves = listOf(
            0.008, -0.004, 0.011, 0.006, -0.009, 0.003, -0.006, 0.012,
            0.004, -0.007, 0.009, -0.003, 0.006, 0.013, -0.005, -0.008,
            0.010, 0.004, -0.002, 0.007, -0.011, 0.005, 0.009, -0.004,
            0.006, 0.002, -0.008, 0.012, -0.003, 0.008, -0.006, 0.010,
            0.004, -0.005, 0.007, -0.002, 0.011, -0.009, 0.005, 0.008,
            -0.004, 0.006, -0.007, 0.012, 0.003, -0.005, 0.009, 0.004
        )
        val factor = moves.fold(1.0) { total, move -> total * (1.0 + move) }
        var previousClose = instrument.price / factor
        return moves.mapIndexed { index, move ->
            val open = previousClose
            val close = open * (1.0 + move)
            val upperWick = 0.0025 + (index % 4) * 0.0007
            val lowerWick = 0.0020 + (index % 3) * 0.0008
            val candle = Candle(
                open = open,
                high = max(open, close) * (1.0 + upperWick),
                low = min(open, close) * (1.0 - lowerWick),
                close = close
            )
            previousClose = close
            candle
        }
    }
}

private data class IndicatorSnapshot(
    val ema9: Double,
    val ema21: Double,
    val rsi14: Double,
    val macd: Double,
    val signal: Double
)

private fun calculateEma(values: List<Double>, period: Int): List<Double> {
    if (values.isEmpty()) return emptyList()
    val alpha = 2.0 / (period + 1.0)
    val result = ArrayList<Double>(values.size)
    var current = values.first()
    result.add(current)
    for (index in 1 until values.size) {
        current = values[index] * alpha + current * (1.0 - alpha)
        result.add(current)
    }
    return result
}

private fun calculateRsi(values: List<Double>, period: Int = 14): Double {
    if (values.size <= period) return 50.0
    var averageGain = 0.0
    var averageLoss = 0.0
    for (index in 1..period) {
        val change = values[index] - values[index - 1]
        if (change > 0) averageGain += change else averageLoss -= change
    }
    averageGain /= period
    averageLoss /= period
    for (index in period + 1 until values.size) {
        val change = values[index] - values[index - 1]
        val gain = max(change, 0.0)
        val loss = max(-change, 0.0)
        averageGain = (averageGain * (period - 1) + gain) / period
        averageLoss = (averageLoss * (period - 1) + loss) / period
    }
    if (averageLoss == 0.0) return 100.0
    val relativeStrength = averageGain / averageLoss
    return 100.0 - (100.0 / (1.0 + relativeStrength))
}

private fun calculateIndicators(candles: List<Candle>): IndicatorSnapshot {
    val closes = candles.map { it.close }
    val ema12 = calculateEma(closes, 12)
    val ema26 = calculateEma(closes, 26)
    val macdLine = ema12.indices.map { ema12[it] - ema26[it] }
    val signalLine = calculateEma(macdLine, 9)
    return IndicatorSnapshot(
        ema9 = calculateEma(closes, 9).last(),
        ema21 = calculateEma(closes, 21).last(),
        rsi14 = calculateRsi(closes),
        macd = macdLine.last(),
        signal = signalLine.last()
    )
}

@Composable
internal fun MarketDetailScreen(
    instrument: MarketInstrument,
    isWatchlisted: Boolean,
    onToggleWatchlist: () -> Unit,
    onBack: () -> Unit
) {
    var timeframe by remember(instrument.symbol) { mutableStateOf("1D") }
    val allCandles = remember(instrument.symbol) { DemoMarkets.candlesFor(instrument) }
    val visibleCount = when (timeframe) {
        "1H" -> 12
        "4H" -> 24
        "1D" -> 36
        else -> 48
    }
    val visibleCandles = allCandles.takeLast(visibleCount)
    val indicators = remember(visibleCandles) { calculateIndicators(visibleCandles) }
    val positive = instrument.change >= 0.0
    val changeColor = if (positive) GreenDark else Color(0xFFD45B5B)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(instrument.name, color = Navy, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(3.dp))
                Text(instrument.symbol, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            IconButton(onClick = onToggleWatchlist) {
                Icon(
                    imageVector = if (isWatchlisted) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = if (isWatchlisted) "Remove from watchlist" else "Add to watchlist",
                    tint = if (isWatchlisted) Color(0xFFE0A52B) else Muted
                )
            }
        }
        Spacer(Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("DEMO PRICE · NOT LIVE", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
                Spacer(Modifier.height(5.dp))
                Text(
                    "${instrument.quote} ${String.format(Locale.US, "%,.2f", instrument.price)}",
                    color = Navy,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    (if (positive) "+" else "") + String.format(Locale.US, "%.2f%%", instrument.change) + " today",
                    color = changeColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("1H", "4H", "1D", "1W").forEach { period ->
                val selected = timeframe == period
                Surface(
                    modifier = Modifier.weight(1f).clickable { timeframe = period },
                    color = if (selected) Navy else Color.White,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        period,
                        color = if (selected) Color.White else Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(vertical = 11.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Candlestick chart", color = Navy, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text("$timeframe · Demo", color = Muted, fontSize = 10.sp)
                }
                Spacer(Modifier.height(10.dp))
                CandlestickChart(visibleCandles, Modifier.fillMaxWidth().height(220.dp))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    LegendDot(Color(0xFF08A66A), "Bullish")
                    LegendDot(Color(0xFFD45B5B), "Bearish")
                }
            }
        }

        Spacer(Modifier.height(15.dp))
        Text("Technical indicators", color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            IndicatorCard("EMA 9", String.format(Locale.US, "%.4f", indicators.ema9), Modifier.weight(1f))
            IndicatorCard("EMA 21", String.format(Locale.US, "%.4f", indicators.ema21), Modifier.weight(1f))
        }
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            val rsiStatus = when {
                indicators.rsi14 >= 70 -> "Overbought"
                indicators.rsi14 <= 30 -> "Oversold"
                else -> "Neutral"
            }
            IndicatorCard("RSI 14", String.format(Locale.US, "%.1f · %s", indicators.rsi14, rsiStatus), Modifier.weight(1f))
            val macdStatus = if (indicators.macd >= indicators.signal) "Above signal" else "Below signal"
            IndicatorCard("MACD", String.format(Locale.US, "%.4f · %s", indicators.macd, macdStatus), Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))
        Surface(color = SoftBlue, shape = RoundedCornerShape(14.dp)) {
            Text(
                "All candles and indicator values on this screen are generated demo data for interface testing. They are not market quotes or trading signals.",
                color = Navy,
                fontSize = 10.sp,
                lineHeight = 15.sp,
                modifier = Modifier.padding(12.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun IndicatorCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(title, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(value, color = Navy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Spacer(Modifier.width(5.dp))
        Text(label, color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun CandlestickChart(candles: List<Candle>, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        if (candles.isEmpty()) return@Canvas
        val chartMin = candles.minOf { it.low }
        val chartMax = candles.maxOf { it.high }
        val range = (chartMax - chartMin).takeIf { it > 0.0 } ?: 1.0
        val topInset = 8.dp.toPx()
        val bottomInset = 8.dp.toPx()
        val plotHeight = size.height - topInset - bottomInset
        val slotWidth = size.width / candles.size
        val bodyWidth = (slotWidth * 0.56f).coerceAtLeast(2.dp.toPx())
        
        for (line in 0..3) {
            val y = topInset + plotHeight * line / 3f
            drawLine(
                color = Color(0xFFE9EDF2),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        candles.forEachIndexed { index, candle ->
            val centerX = slotWidth * (index + 0.5f)
            fun yFor(value: Double): Float =
                topInset + ((chartMax - value) / range * plotHeight).toFloat()

            val bullish = candle.close >= candle.open
            val candleColor = if (bullish) Color(0xFF08A66A) else Color(0xFFD45B5B)
            val highY = yFor(candle.high)
            val lowY = yFor(candle.low)
            val openY = yFor(candle.open)
            val closeY = yFor(candle.close)
            drawLine(
                color = candleColor,
                start = Offset(centerX, highY),
                end = Offset(centerX, lowY),
                strokeWidth = 1.3.dp.toPx()
            )
            val bodyTop = min(openY, closeY)
            val bodyHeight = max(kotlin.math.abs(closeY - openY), 2.dp.toPx())
            drawRect(
                color = candleColor,
                topLeft = Offset(centerX - bodyWidth / 2f, bodyTop),
                size = Size(bodyWidth, bodyHeight)
            )
        }
    }
}
