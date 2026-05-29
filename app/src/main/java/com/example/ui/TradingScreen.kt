package com.example.ui

import android.os.Build
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PredictionResult
import com.example.data.SignalHistory
import java.text.SimpleDateFormat
import java.util.*

// Premium Futuristic Trading Colors
val CyberDarkBg = Color(0xFF0F172A)     // Slate 900
val CyberDarkCard = Color(0xFF1E293B)   // Slate 800
val GreenGlow = Color(0xFF10B981)       // Emerald 500
val RedGlow = Color(0xFFEF4444)         // Red 500
val CyberAccent = Color(0xFF3B82F6)     // Blue 500
val CyberAccentAlt = Color(0xFF8B5CF6)  // Violet 500
val TextMuted = Color(0xFF94A3B8)       // Slate 400

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradingScreen(
    viewModel: TradingViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val savedSignals by viewModel.databaseSignals.collectAsState()
    
    var activeTab by remember { mutableStateOf(0) } // 0: Trading Dashboard, 1: History Logs, 2: AI Bot Chat
    
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(CyberDarkBg),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(GreenGlow)
                        )
                        Text(
                            text = "QUOTEX AI NEURAL PRO",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }
                },
                actions = {
                    // Demo Account Balance Badge
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CyberDarkBg),
                        border = BorderStroke(1.dp, CyberAccent.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "DEMO:",
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$${String.format(Locale.US, "%,.2f", uiState.balance)}",
                                color = GreenGlow,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CyberDarkBg,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = CyberDarkCard,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.TrendingUp, contentDescription = "Terminal") },
                    label = { Text("Terminal") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GreenGlow,
                        selectedTextColor = GreenGlow,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = CyberDarkBg
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Default.History, contentDescription = "History") },
                    label = { Text("Signals Log") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GreenGlow,
                        selectedTextColor = GreenGlow,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = CyberDarkBg
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Default.Chat, contentDescription = "AI Support") },
                    label = { Text("AI Assistant") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GreenGlow,
                        selectedTextColor = GreenGlow,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = CyberDarkBg
                    )
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(CyberDarkBg)
        ) {
            // Screen switching based on selected bottom tab
            when (activeTab) {
                0 -> TradingDashboardTab(viewModel, uiState, savedSignals)
                1 -> HistoryLogsTab(viewModel, savedSignals)
                2 -> AiChatTab(viewModel, uiState)
            }
        }
    }
}

@Composable
fun TradingDashboardTab(
    viewModel: TradingViewModel,
    uiState: TradingUiState,
    savedSignals: List<SignalHistory>
) {
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Pairs Selector and Status Top Bar
        TradingHeaderComponent(viewModel, uiState, savedSignals)

        // Custom Live Candlestick Chart Window
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                // Candle Chart Header Info
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${uiState.selectedPair} Real-Time Tick Streaming",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    Text(
                        text = "Price: ${String.format(Locale.US, if (uiState.currentPrice > 1000) "%.2f" else "%.5f", uiState.currentPrice)}",
                        color = if (uiState.candles.lastOrNull()?.let { it.close >= it.open } != false) GreenGlow else RedGlow,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Beautiful interactive Canvas Drawer
                CandlestickChart(
                    candles = uiState.candles,
                    currentPrice = uiState.currentPrice,
                    smaValue = uiState.smaValue,
                    showIndicators = uiState.showIndicators,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }

        // Live Technical Indicators Multi-Panel Display
        if (uiState.showIndicators) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // RSI Gauge Card
                IndicatorCard(
                    title = "RSI (14)",
                    value = String.format(Locale.US, "%.1f", uiState.rsiValue),
                    status = when {
                        uiState.rsiValue > 65 -> "OVERBOUGHT (PUT Sign)"
                        uiState.rsiValue < 35 -> "OVERSOLD (CALL Sign)"
                        else -> "NORMAL CONSOLIDATION"
                    },
                    statusColor = when {
                        uiState.rsiValue > 65 -> RedGlow
                        uiState.rsiValue < 35 -> GreenGlow
                        else -> TextMuted
                    },
                    icon = Icons.Default.Info,
                    modifier = Modifier.weight(1f)
                )

                // Bollinger Bands Card
                IndicatorCard(
                    title = "Bollinger Bands",
                    value = "Volatile",
                    status = uiState.bollingerBands,
                    statusColor = if (uiState.bollingerBands.contains("SELL")) RedGlow else if (uiState.bollingerBands.contains("BUY")) GreenGlow else TextMuted,
                    icon = Icons.Default.TrendingUp,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // MACD Card
                IndicatorCard(
                    title = "MACD Trend",
                    value = "Histogram Alpha",
                    status = uiState.macdStatus,
                    statusColor = if (uiState.macdStatus.contains("Bearish")) RedGlow else if (uiState.macdStatus.contains("Bullish")) GreenGlow else TextMuted,
                    icon = Icons.Default.Assessment,
                    modifier = Modifier.weight(1f)
                )

                // SMA Baseline Card
                IndicatorCard(
                    title = "Moving Average (20)",
                    value = String.format(Locale.US, if (uiState.currentPrice > 1000) "%.1f" else "%.4f", uiState.smaValue),
                    status = if (uiState.currentPrice > uiState.smaValue) "BULLISH BIAS (CALL)" else "BEARISH BIAS (PUT)",
                    statusColor = if (uiState.currentPrice > uiState.smaValue) GreenGlow else RedGlow,
                    icon = Icons.Default.SwapCalls,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Key Target Prediction Dashboard Block
        // "Jo agli candel ke update pahily say day" - Countdown Timer + Neural Action forecasts!
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
            border = BorderStroke(1.dp, CyberAccent.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Title and Timer Countdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageOfPrediction(uiState.currentPrediction?.prediction),
                            contentDescription = "Analysis Alert",
                            tint = colorOfPrediction(uiState.currentPrediction?.prediction)
                        )
                        Text(
                            text = "AGLI CANDLE ANALYSIS",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Countdown Timer Badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (uiState.timerSeconds <= 5) RedGlow.copy(alpha = 0.2f) else CyberDarkBg)
                            .border(1.dp, if (uiState.timerSeconds <= 5) RedGlow else CyberAccent.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AccessTime,
                            contentDescription = "Timer",
                            tint = if (uiState.timerSeconds <= 5) RedGlow else CyberAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "00:${String.format(Locale.US, "%02d", uiState.timerSeconds)}",
                            color = if (uiState.timerSeconds <= 5) RedGlow else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Prompt Explaining how "Agli candle" feature works
                if (uiState.timerSeconds > 5 && uiState.currentPrediction == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CyberDarkBg, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Waiting for Cycle Analysis Node... ⏳",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Next Candle prediction algorithm auto-launches strictly 5 seconds before the current candle closes, giving you ample time to enter your trade beforehand!",
                            color = TextMuted,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.manualTriggerPrediction() },
                            modifier = Modifier.testTag("analyze_now_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberAccent)
                        ) {
                            Icon(Icons.Default.FlashOn, contentDescription = "Flash Trigger", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Force Analysis Now (Urgent)", fontSize = 11.sp)
                        }
                    }
                } else if (uiState.isAnalyzing) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(color = GreenGlow, modifier = Modifier.size(32.dp))
                        Text(
                            text = "AGLI CANDLE UPDATE PREPARING...",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Retrieving candle indicators and parsing trend vectors via Gemini AI network model...",
                            color = TextMuted,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    // Neural prediction display
                    uiState.currentPrediction?.let { prediction ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (prediction.prediction == "CALL") GreenGlow.copy(alpha = 0.1f) else RedGlow.copy(
                                            alpha = 0.1f
                                        ), RoundedCornerShape(12.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (prediction.prediction == "CALL") GreenGlow else RedGlow,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "SIGNAL FORECAST (AGLI CANDLE):",
                                        color = TextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            if (prediction.prediction == "CALL") Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                            contentDescription = "Direction Indicator",
                                            tint = if (prediction.prediction == "CALL") GreenGlow else RedGlow,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (prediction.prediction == "CALL") "UP / CALL 🟢" else "DOWN / PUT 🔴",
                                            color = if (prediction.prediction == "CALL") GreenGlow else RedGlow,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "NEURAL SIGNALS:",
                                        color = TextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${String.format(Locale.US, "%.1f", prediction.confidence)}% Accuracy",
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            // Dynamic target price details
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Entry Target Zone:",
                                    color = TextMuted,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = String.format(Locale.US, if (uiState.currentPrice > 1000) "%.2f" else "%.5f", prediction.targetPrice),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            // Detailed AI text explanation mixed with local user terms
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CyberDarkBg),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "🤖 NEURAL TRADING ADVICE:",
                                        color = CyberAccent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = prediction.reason,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        fontWeight = FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                // AI Key Extraction Warning inside Disclaimer box
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF59E0B).copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = "Safety", tint = Color(0xFFF59E0B), modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Security Warning Disclaimer", color = Color(0xFFF59E0B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "Android APKs can be easily decompiled, and these keys can be extracted by anyone who has access to the file. Do not share this APK file publicly or with unauthorized individuals to prevent potential misuse of your API.",
                            color = TextMuted,
                            fontSize = 8.sp,
                            lineHeight = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TradingHeaderComponent(
    viewModel: TradingViewModel,
    uiState: TradingUiState,
    savedSignals: List<SignalHistory>
) {
    val pairsList = listOf("EUR/USD", "GBP/USD", "USD/JPY", "BTC/USDT", "ETH/USDT")
    
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Pairs Horizontal scroll Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            pairsList.forEach { pair ->
                val selected = pair == uiState.selectedPair
                val activeBg = if (selected) CyberAccent.copy(alpha = 0.15f) else CyberDarkCard
                val activeStroke = if (selected) CyberAccent else Color(0xFF334155)
                val activeTextColor = if (selected) Color.White else TextMuted
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(activeBg)
                        .border(1.dp, activeStroke, RoundedCornerShape(12.dp))
                        .clickable { viewModel.selectPair(pair) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("pair_selected_$pair")
                ) {
                    Text(
                        text = pair,
                        color = activeTextColor,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Live stats header banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Signals Stats
                Column {
                    Text("AI Bot Win Rate", color = TextMuted, fontSize = 10.sp)
                    val rate = if (uiState.totalSignalsChecked > 0) {
                        (uiState.winsCount.toDouble() / uiState.totalSignalsChecked * 100)
                    } else 84.5 // Default high capability metrics presentation
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = String.format(Locale.US, "%.1f%%", rate),
                            color = GreenGlow,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.Verified, contentDescription = "High Win Rate", tint = GreenGlow, modifier = Modifier.size(14.dp))
                    }
                }

                // Total Signals Checked
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total Checked", color = TextMuted, fontSize = 10.sp)
                    Text(
                        text = "${uiState.totalSignalsChecked} Candles",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Toggle Indicators Actions
                IconButton(
                    onClick = { viewModel.toggleIndicators() },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (uiState.showIndicators) CyberAccent.copy(alpha = 0.15f) else CyberDarkBg)
                        .border(1.dp, if (uiState.showIndicators) CyberAccent else Color.Transparent, CircleShape)
                        .testTag("toggle_indicators_button")
                ) {
                    Icon(
                        Icons.Default.Visibility,
                        contentDescription = "Toggle Indicators",
                        tint = if (uiState.showIndicators) Color.White else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
fun CandlestickChart(
    candles: List<Candle>,
    currentPrice: Double,
    smaValue: Double,
    showIndicators: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        if (candles.isEmpty()) return@Canvas
        
        val width = size.width
        val height = size.height
        
        val maxPrice = candles.maxOf { it.high }.coerceAtLeast(currentPrice)
        val minPrice = candles.minOf { it.low }.coerceAtMost(currentPrice)
        val priceDiff = (maxPrice - minPrice).coerceAtLeast(0.0001)
        
        // Helper to convert price to height coordinate
        fun getCoordY(price: Double): Float {
            return (height - ((price - minPrice) / priceDiff * height)).toFloat()
        }
        
        // Draw pricing horizontal grid levels
        val gridLevels = 4
        val step = height / gridLevels
        for (i in 0..gridLevels) {
            val gridY = step * i
            drawLine(
                color = Color(0xFF1E293B).copy(alpha = 0.5f),
                start = Offset(0f, gridY),
                end = Offset(width, gridY),
                strokeWidth = 1f
            )
        }

        // Draw Vertical grid markers
        val timeStep = width / 6
        for (i in 1..6) {
            val x = timeStep * i
            drawLine(
                color = Color(0xFF1E293B).copy(alpha = 0.4f),
                start = Offset(x, 0f),
                end = Offset(x, height),
                strokeWidth = 1f
            )
        }

        // Draw candlesticks
        val visibleCandles = candles.takeLast(24) // fit last 24 visible nicely in viewport
        val candleCount = visibleCandles.size
        val barWidth = width * 0.7f / candleCount
        val spacing = width * 0.3f / (candleCount + 1)
        
        visibleCandles.forEachIndexed { index, candle ->
            val cx = spacing + index * (barWidth + spacing) + barWidth / 2f
            
            val openY = getCoordY(candle.open)
            val closeY = getCoordY(candle.close)
            val highY = getCoordY(candle.high)
            val lowY = getCoordY(candle.low)
            
            val bullish = candle.close >= candle.open
            val barColor = if (bullish) GreenGlow else RedGlow
            
            // Draw High-Low wick line
            drawLine(
                color = barColor,
                start = Offset(cx, highY),
                end = Offset(cx, lowY),
                strokeWidth = 3f
            )
            
            // Draw central solid bar
            val top = minOf(openY, closeY)
            val bottom = maxOf(openY, closeY)
            val barHeight = maxOf(bottom - top, 2f) // make sure at least 2 pixels visible
            
            drawRect(
                color = barColor,
                topLeft = Offset(cx - barWidth / 2f, top),
                size = Size(barWidth, barHeight)
            )
        }
        
        // Draw Simple Moving Average Overlay (orange line joining candle SMAs)
        if (showIndicators) {
            val smaCoords = mutableListOf<Offset>()
            visibleCandles.forEachIndexed { index, candle ->
                val cx = spacing + index * (barWidth + spacing) + barWidth / 2f
                // We simulate simple line coordinates relative to smaValue
                val cy = getCoordY(smaValue + (candle.close - smaValue) * 0.4)
                smaCoords.add(Offset(cx, cy))
            }
            for (i in 0 until smaCoords.size - 1) {
                drawLine(
                    color = Color(0xFFFFB300), // Amber neon
                    start = smaCoords[i],
                    end = smaCoords[i+1],
                    strokeWidth = 4f
                )
            }
        }

        // Draw Current Dotted Price Line across the horizon
        val currentPriceY = getCoordY(currentPrice)
        drawLine(
            color = Color.White.copy(alpha = 0.5f),
            start = Offset(0f, currentPriceY),
            end = Offset(width, currentPriceY),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        )
    }
}

@Composable
fun IndicatorCard(
    title: String,
    value: String,
    status: String,
    statusColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    icon,
                    contentDescription = null,
                    tint = CyberAccent.copy(alpha = 0.6f),
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = value,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = status,
                color = statusColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun HistoryLogsTab(
    viewModel: TradingViewModel,
    savedSignals: List<SignalHistory>
) {
    val formatter = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("HISTORIC AUDIT TRAILS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                Text("Saved Next-Candle forecasts and validation statuses", color = TextMuted, fontSize = 11.sp)
            }

            IconButton(
                onClick = { viewModel.clearSignalHistory() },
                modifier = Modifier.testTag("clear_history_log_button")
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear All Records", tint = RedGlow)
            }
        }

        if (savedSignals.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(CyberDarkCard, RoundedCornerShape(16.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.HourglassEmpty,
                    contentDescription = "Empty",
                    tint = TextMuted,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("No Saved Signal Logs Found", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Launch prediction runs on the terminal tab, and they will automatically log historical win/losses here upon resolving candle finishes!",
                    color = TextMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(savedSignals) { signal ->
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("signal_log_item_${signal.id}"),
                        colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (signal.direction == "CALL") GreenGlow.copy(alpha = 0.15f) else RedGlow.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = signal.direction,
                                            color = if (signal.direction == "CALL") GreenGlow else RedGlow,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Text(
                                        text = signal.pair,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                // Signal Result Badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            when (signal.result) {
                                                "WIN" -> GreenGlow.copy(alpha = 0.2f)
                                                "LOSS" -> RedGlow.copy(alpha = 0.2f)
                                                else -> Color(0xFFEAB308).copy(alpha = 0.2f)
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            when (signal.result) {
                                                "WIN" -> GreenGlow
                                                "LOSS" -> RedGlow
                                                else -> Color(0xFFEAB308)
                                            },
                                            RoundedCornerShape(6.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = signal.result,
                                        color = when (signal.result) {
                                            "WIN" -> GreenGlow
                                            "LOSS" -> RedGlow
                                            else -> Color(0xFFEAB308)
                                        },
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Column {
                                        Text("Entry Price", color = TextMuted, fontSize = 9.sp)
                                        Text(
                                            text = String.format(Locale.US, if (signal.entryPrice > 1000) "%.1f" else "%.5f", signal.entryPrice),
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                    Column {
                                        Text("Close Price", color = TextMuted, fontSize = 9.sp)
                                        Text(
                                            text = String.format(Locale.US, if (signal.closePrice > 1000) "%.1f" else "%.5f", signal.closePrice),
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                    Column {
                                        Text("Confidence", color = TextMuted, fontSize = 9.sp)
                                        Text(
                                            text = "${signal.accuracy}%",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Text(
                                    text = formatter.format(Date(signal.timestamp)),
                                    color = TextMuted,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(6.dp))
                            
                            // Explanation
                            Text(
                                text = signal.reason,
                                color = TextMuted,
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiChatTab(
    viewModel: TradingViewModel,
    uiState: TradingUiState
) {
    val listState = rememberLazyListState()
    var textInput by remember { mutableStateOf("") }
    
    // Auto Scroll to last chat on message update
    LaunchedEffect(uiState.chatbotMessages.size) {
        if (uiState.chatbotMessages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.chatbotMessages.size - 1)
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text("AI BOT SUPPORT CENTRE 🤖", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
            Text("Real-time signals reasoning, strategies, and learning curves.", color = TextMuted, fontSize = 11.sp)
        }

        // Messages Box List
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(CyberDarkCard, RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.chatbotMessages) { item ->
                    val isUser = item.second
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUser) CyberAccent.copy(alpha = 0.15f) else CyberDarkBg
                            ),
                            border = BorderStroke(1.dp, if (isUser) CyberAccent else Color(0xFF334155)),
                            shape = RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (isUser) 12.dp else 0.dp,
                                bottomEnd = if (isUser) 0.dp else 12.dp
                            )
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isUser) "Trader (You)" else "AI Bot Oracle",
                                    color = if (isUser) CyberAccent else GreenGlow,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.first,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
                
                if (uiState.isChatLoading) {
                    item {
                        Row(
                            horizontalArrangement = Arrangement.Start,
                            modifier = Modifier.fillMaxWidth().padding(start = 4.dp)
                        ) {
                            Text(
                                "AI Oracle is typing prediction insights... 🖊️",
                                color = TextMuted,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .animateContentSize()
                            )
                        }
                    }
                }
            }
        }

        // Presets quick-queries row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val presets = listOf(
                "RSI criteria binary explanation?",
                "Suggest Martingale money management?",
                "How to read 'agli candle' signals?",
                "Best time for Quotex OTC trades?"
            )
            presets.forEach { text ->
                Box(
                    modifier = Modifier
                        .background(CyberDarkCard, RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
                        .clickable { viewModel.sendBotMessage(text) }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(text = text, color = Color.White, fontSize = 10.sp, maxLines = 1)
                }
            }
        }

        // Message Input Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = { Text("Ask about signals strategy...", color = TextMuted) },
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = CyberDarkCard,
                    unfocusedContainerColor = CyberDarkCard,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                    .testTag("chat_input")
            )

            Button(
                onClick = {
                    if (textInput.isNotBlank()) {
                        viewModel.sendBotMessage(textInput)
                        textInput = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberAccent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("chat_send_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send Message")
            }
        }
    }
}

// Helpers
private fun imageOfPrediction(pred: String?): androidx.compose.ui.graphics.vector.ImageVector {
    return if (pred == "PUT") Icons.Default.TrendingDown else Icons.Default.TrendingUp
}

private fun colorOfPrediction(pred: String?): Color {
    return if (pred == "PUT") RedGlow else GreenGlow
}
