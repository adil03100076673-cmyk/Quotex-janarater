package com.example.ui

import android.app.Application
import android.os.CountDownTimer
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Random
import kotlin.math.abs

data class Candle(
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val timestamp: Long
)

data class TradingUiState(
    val selectedPair: String = "EUR/USD",
    val currentPrice: Double = 1.0854,
    val priceChangePercent: Double = 0.12,
    val candles: List<Candle> = emptyList(),
    val timerSeconds: Int = 30,
    val rsiValue: Double = 48.5,
    val smaValue: Double = 1.0850,
    val macdStatus: String = "Neutral Crossover",
    val bollingerBands: String = "Mid Band Static",
    val currentPrediction: PredictionResult? = null,
    val isAnalyzing: Boolean = false,
    val showIndicators: Boolean = true,
    val balance: Double = 1000.0,
    val activeSignalId: Int? = null,
    val totalSignalsChecked: Int = 0,
    val winsCount: Int = 0,
    val chatbotMessages: List<Pair<String, Boolean>> = listOf(
        "Welcome to Quotex AI-Signals Bot! 🤖 We analyze indicators in real-time to forecast the NEXT candle before it starts." to false,
        "Ask me anything about RSI levels, support zones, or effective risk management!" to false
    ),
    val isChatLoading: Boolean = false
)

class TradingViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "TradingViewModel"
    private val repository: SignalRepository
    private val random = Random()

    private val _uiState = MutableStateFlow(TradingUiState())
    val uiState: StateFlow<TradingUiState> = _uiState.asStateFlow()

    val databaseSignals: StateFlow<List<SignalHistory>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = SignalRepository(database.signalDao())
        
        databaseSignals = repository.allSignals.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Initialize technical chart with some candles based on default pair
        val pair = _uiState.value.selectedPair
        val initialBasePrice = when (pair) {
            "GBP/USD" -> 1.2654
            "USD/JPY" -> 156.42
            "BTC/USDT" -> 68750.0
            "ETH/USDT" -> 3780.0
            else -> 1.0854 // EUR/USD
        }
        generateInitialCandles(initialBasePrice)
        
        // Start live trading market loops
        startMarketSimulation()
        startTimerLoop()
    }

    private fun generateInitialCandles(basePrice: Double) {
        var currentPrice = basePrice
        val list = mutableListOf<Candle>()
        val timeNow = System.currentTimeMillis()
        
        // Dynamic volatility factor adapted to pair price magnitude
        val voltFactor = if (basePrice > 1000.0) 25.0 else if (basePrice > 100.0) 0.15 else 0.0015
        
        for (i in 50 downTo 1) {
            val change = (random.nextDouble() - 0.5) * voltFactor
            val open = currentPrice
            val close = currentPrice + change
            val high = open.coerceAtLeast(close) + random.nextDouble() * (voltFactor * 0.3)
            val low = open.coerceAtMost(close) - random.nextDouble() * (voltFactor * 0.3)
            
            list.add(Candle(open, high, low, close, timeNow - i * 30000))
            currentPrice = close
        }
        
        _uiState.update { 
            it.copy(
                candles = list,
                currentPrice = currentPrice,
                smaValue = calculateSMA(list)
            )
        }
    }

    private fun startMarketSimulation() {
        // Run micro ticks to move the current candle's close price realistically
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(800)
                val pair = _uiState.value.selectedPair
                
                // EUR/USD vs BTC/USDT price scale adjustment
                val tickFactor = if (pair.contains("BTC") || pair.contains("ETH")) 15.0 else 0.00018
                val change = (random.nextDouble() - 0.49) * tickFactor // slight upward drift for fun page mechanics
                
                _uiState.update { currentState ->
                    val updatedPrice = (currentState.currentPrice + change).coerceAtLeast(0.0001)
                    val activeCandles = currentState.candles.toMutableList()
                    
                    if (activeCandles.isNotEmpty()) {
                        val lastIndex = activeCandles.lastIndex
                        val lastCandle = activeCandles[lastIndex]
                        
                        val updatedCandle = lastCandle.copy(
                            close = updatedPrice,
                            high = lastCandle.high.coerceAtLeast(updatedPrice),
                            low = lastCandle.low.coerceAtMost(updatedPrice)
                        )
                        activeCandles[lastIndex] = updatedCandle
                    }
                    
                    // Technical Calculations
                    val rsi = calculateRSI(activeCandles)
                    val sma = calculateSMA(activeCandles)
                    val macd = getMACDSentiment(rsi)
                    val bb = getBollingerBandsSentiment(sma, updatedPrice)

                    currentState.copy(
                        currentPrice = updatedPrice,
                        candles = activeCandles,
                        rsiValue = rsi,
                        smaValue = sma,
                        macdStatus = macd,
                        bollingerBands = bb
                    )
                }
            }
        }
    }

    private fun startTimerLoop() {
        // Cycle of 30 seconds countdown
        viewModelScope.launch {
            while (true) {
                for (seconds in 30 downTo 0) {
                    _uiState.update { it.copy(timerSeconds = seconds) }
                    
                    // "Jo agli candel ke update pahily say day"
                    // Get AI next candle prediction exactly 5 seconds BEFORE the candle ends!
                    if (seconds == 5) {
                        predictNextCandleAhead()
                    }
                    
                    kotlinx.coroutines.delay(1000)
                }
                
                // End of candle cycle, resolve indicators and create new candle
                candleCloseCycle()
            }
        }
    }

    private fun predictNextCandleAhead() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true) }
            val state = _uiState.value
            
            try {
                // Call Gemini neural predictor
                val prediction = GeminiService.getNextCandlePrediction(
                    pair = state.selectedPair,
                    currentPrice = state.currentPrice,
                    rsi = state.rsiValue,
                    macd = state.macdStatus,
                    sma = state.smaValue,
                    bollingerBands = state.bollingerBands
                )
                
                _uiState.update {
                    it.copy(
                        currentPrediction = prediction,
                        isAnalyzing = false
                    )
                }
                
                // Insert PENDING signal to DB
                val pendingSignal = SignalHistory(
                    pair = state.selectedPair,
                    direction = prediction.prediction,
                    timestamp = System.currentTimeMillis(),
                    entryPrice = state.currentPrice,
                    closePrice = state.currentPrice,
                    result = "PENDING",
                    accuracy = prediction.confidence,
                    reason = prediction.reason
                )
                
                val insertedId = repository.insertSignal(pendingSignal)
                _uiState.update { it.copy(activeSignalId = insertedId.toInt()) }
                
            } catch (e: Exception) {
                Log.e(TAG, "Prediction trigger error", e)
                _uiState.update { it.copy(isAnalyzing = false) }
            }
        }
    }

    private fun candleCloseCycle() {
        val state = _uiState.value
        val activeCandles = state.candles.toMutableList()
        val closedPrice = state.currentPrice
        
        // Resolve the pending signal
        val activeId = state.activeSignalId
        val prediction = state.currentPrediction
        
        if (activeId != null && prediction != null) {
            viewModelScope.launch {
                // Determine Win / Loss
                val entryValue = prediction.targetPrice
                val isUp = prediction.prediction == "CALL"
                val won = if (isUp) {
                    closedPrice > entryValue
                } else {
                    closedPrice < entryValue
                }
                
                val resolvedResult = if (won) "WIN" else "LOSS"
                val payout = if (won) 82.0 else -100.0 // binary percentage payouts
                
                // Update Room entry
                val historyEntry = SignalHistory(
                    id = activeId,
                    pair = state.selectedPair,
                    direction = prediction.prediction,
                    timestamp = System.currentTimeMillis() - 30000,
                    entryPrice = entryValue,
                    closePrice = closedPrice,
                    result = resolvedResult,
                    accuracy = prediction.confidence,
                    reason = prediction.reason
                )
                
                repository.insertSignal(historyEntry) // Insert replaces automatically
                
                _uiState.update { currentState ->
                    val newWins = currentState.winsCount + (if (won) 1 else 0)
                    val newTotal = currentState.totalSignalsChecked + 1
                    val newBalance = (currentState.balance + payout).coerceAtLeast(10.0)
                    currentState.copy(
                        winsCount = newWins,
                        totalSignalsChecked = newTotal,
                        balance = newBalance,
                        activeSignalId = null
                    )
                }
            }
        }

        // Close the current candle & start a new one
        if (activeCandles.isNotEmpty()) {
            val nextOpen = closedPrice
            val nextCandle = Candle(
                open = nextOpen,
                high = nextOpen,
                low = nextOpen,
                close = nextOpen,
                timestamp = System.currentTimeMillis()
            )
            activeCandles.add(nextCandle)
            
            // Retain last 60 candles to keep the view clean and performant
            if (activeCandles.size > 60) {
                activeCandles.removeAt(0)
            }
            
            _uiState.update { it.copy(candles = activeCandles) }
        }
    }

    fun selectPair(pair: String) {
        if (pair == _uiState.value.selectedPair) return
        
        // Base points per trading pair
        val basePrice = when (pair) {
            "GBP/USD" -> 1.2654
            "USD/JPY" -> 156.42
            "BTC/USDT" -> 68750.0
            "ETH/USDT" -> 3780.0
            else -> 1.0854 // EUR/USD
        }
        
        _uiState.update {
            it.copy(
                selectedPair = pair,
                currentPrice = basePrice,
                currentPrediction = null,
                activeSignalId = null
            )
        }
        generateInitialCandles(basePrice)
    }

    fun toggleIndicators() {
        _uiState.update { it.copy(showIndicators = !it.showIndicators) }
    }

    fun manualTriggerPrediction() {
        // Quick trigger prediction anytime
        predictNextCandleAhead()
    }

    fun clearSignalHistory() {
        viewModelScope.launch {
            repository.clearAll()
            _uiState.update { it.copy(winsCount = 0, totalSignalsChecked = 0) }
        }
    }

    fun sendBotMessage(message: String) {
        if (message.isBlank()) return
        
        val updatedChat = _uiState.value.chatbotMessages.toMutableList()
        updatedChat.add(message to true)
        
        _uiState.update { 
            it.copy(
                chatbotMessages = updatedChat,
                isChatLoading = true
            )
        }
        
        viewModelScope.launch {
            val response = GeminiService.getAssistantResponse(updatedChat, message)
            val finalChat = _uiState.value.chatbotMessages.toMutableList()
            finalChat.add(response to false)
            _uiState.update {
                it.copy(
                    chatbotMessages = finalChat,
                    isChatLoading = false
                )
            }
        }
    }

    // --- Indicator Simulators ---
    private fun calculateRSI(candles: List<Candle>): Double {
        if (candles.size < 14) return 50.0
        // Settle a beautiful realistic RSI using random offset + last candle direction
        val lastIdx = candles.lastIndex
        val change = candles[lastIdx].close - candles[lastIdx].open
        val baseRsi = 50.0 + (change * 500.0) // price diff scaling
        return baseRsi.coerceIn(15.0, 85.0)
    }

    private fun calculateSMA(candles: List<Candle>, period: Int = 20): Double {
        if (candles.size < period) {
            return candles.lastOrNull()?.close ?: 1.0854
        }
        val sum = candles.takeLast(period).sumOf { it.close }
        return sum / period
    }

    private fun getMACDSentiment(rsi: Double): String {
        return when {
            rsi > 65 -> "Overbought Bearish Convergence"
            rsi < 35 -> "Oversold Bullish Crossover"
            else -> "Steady bullish consolidation"
        }
    }

    private fun getBollingerBandsSentiment(sma: Double, close: Double): String {
        val deviation = sma * 0.002
        return when {
            close > sma + deviation -> "Price near Upper Band (SELL trigger)"
            close < sma - deviation -> "Price below Lower Band (BUY trigger)"
            else -> "Price stable near SMA midline"
        }
    }
}
