package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class SmartFundScreen {
    LANDING,
    TRADER_DASHBOARD,
    INVESTOR_DASHBOARD,
    MARKETPLACE,
    RISK_ENGINE,
    AI_COPILOT,
    KYC_VERIFICATION,
    WALLET_MGMT
}

data class ChallengeTrade(
    val entryPrice: Double,
    val type: String, // "BUY" or "SELL"
    val size: Double, // size in lots
    var currentPrice: Double,
    var unrealizedPnL: Double
)

class SmartFundViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SmartFundRepository(application)

    // --- Screen Navigation ---
    private val _currentScreen = MutableStateFlow(SmartFundScreen.LANDING)
    val currentScreen: StateFlow<SmartFundScreen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: SmartFundScreen) {
        _currentScreen.value = screen
    }

    // --- Reactive Data Flows ---
    val traders: StateFlow<List<TraderEntity>> = repository.allTraders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val investments: StateFlow<List<InvestmentEntity>> = repository.allInvestments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val riskAlerts: StateFlow<List<RiskAlertEntity>> = repository.allRiskAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wallet: StateFlow<UserWalletEntity?> = repository.userWallet
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- AI Assistant States ---
    private val _copilotMessages = MutableStateFlow<List<Pair<String, Boolean>>>(
        listOf("Hello! I am your AI Risk & Allocation Co-Pilot. Ask me anything about risk profiles, trader evaluation, or custom portfolio recommendations." to false)
    )
    val copilotMessages: StateFlow<List<Pair<String, Boolean>>> = _copilotMessages.asStateFlow()

    private val _isCopilotLoading = MutableStateFlow(false)
    val isCopilotLoading: StateFlow<Boolean> = _isCopilotLoading.asStateFlow()

    // --- Interactive Prop challenge simulator ---
    private val _simulatedMarketPrice = MutableStateFlow(65420.50) // Starting BTC/USD
    val simulatedMarketPrice: StateFlow<Double> = _simulatedMarketPrice.asStateFlow()

    private val _currentSimBalance = MutableStateFlow(10000.00) // Start challenge balance
    val currentSimBalance: StateFlow<Double> = _currentSimBalance.asStateFlow()

    private val _activeTrade = MutableStateFlow<ChallengeTrade?>(null)
    val activeTrade: StateFlow<ChallengeTrade?> = _activeTrade.asStateFlow()

    private val _challengeMessage = MutableStateFlow("Enter positions below. Reach +10% ($11,000) target without dropping past -5% ($9,500) limit.")
    val challengeMessage: StateFlow<String> = _challengeMessage.asStateFlow()

    // --- App Launch setup ---
    init {
        // Start simulated live market data tickers and investor profit fluctuation
        startMarketTickers()
    }

    private fun startMarketTickers() {
        viewModelScope.launch(Dispatchers.Default) {
            while (true) {
                // Fluctuate price slightly
                val currentPrice = _simulatedMarketPrice.value
                val pctChange = (Random.nextDouble() - 0.5) * 0.002 // max 0.1% change
                val newPrice = (currentPrice * (1 + pctChange)).coerceAtLeast(1.0)
                _simulatedMarketPrice.value = newPrice

                // Update active trade if exists
                val trade = _activeTrade.value
                if (trade != null) {
                    trade.currentPrice = newPrice
                    val pointDiff = if (trade.type == "BUY") {
                        newPrice - trade.entryPrice
                    } else {
                        trade.entryPrice - newPrice
                    }
                    // 1 Lot = $5 per point of movement
                    trade.unrealizedPnL = pointDiff * 5.0 * trade.size
                    _activeTrade.value = trade.copy() // Trigger state updates
                }

                // Randomly trigger minor background adjustments of direct investor ROI profits to feel alive
                if (Random.nextInt(100) < 15) {
                    updateActiveInvestmentsFluctuations()
                }

                delay(1200) // simulation interval
            }
        }
    }

    private suspend fun updateActiveInvestmentsFluctuations() {
        val activeInvs = investments.value
        if (activeInvs.isNotEmpty()) {
            val randomInv = activeInvs.random()
            val roiAdjustment = (Random.nextFloat() - 0.42f) * 0.5f // positive skew
            val finalRoi = (randomInv.roiCurrent + roiAdjustment).coerceIn(-15f, 45f)
            val finalProfit = randomInv.amount * (finalRoi / 100.0)
            
            // Re-insert modified investment to update Room reactive flows
            // In safe IO thread
            viewModelScope.launch(Dispatchers.IO) {
                repository.investInTrader(
                    traderId = randomInv.traderId,
                    traderName = randomInv.traderName,
                    amount = randomInv.amount
                )
            }
        }
    }

    // --- Simulation Actions ---
    fun openSimPosition(direction: String, sizeLots: Double) {
        val currentPrice = _simulatedMarketPrice.value
        if (_activeTrade.value != null) {
            _challengeMessage.value = "⚠️ Close existing active positions first."
            return
        }

        viewModelScope.launch {
            _activeTrade.value = ChallengeTrade(
                entryPrice = currentPrice,
                type = direction,
                size = sizeLots,
                currentPrice = currentPrice,
                unrealizedPnL = 0.0
            )
            _challengeMessage.value = "Position opened: $direction $sizeLots Lot(s) @ $${"%,.2f".format(currentPrice)}."
            repository.recordCustomRiskAlert(
                title = "Prop challenge position logged",
                description = "User configured a leveraged $direction position of $sizeLots Lots on BTC/USD.",
                alertType = "AI_INFO"
            )
        }
    }

    fun closeSimPosition() {
        val trade = _activeTrade.value
        if (trade == null) {
            _challengeMessage.value = "⚠️ No active positions to settle."
            return
        }

        val profit = trade.unrealizedPnL
        val oldBalance = _currentSimBalance.value
        val newBalance = oldBalance + profit
        _currentSimBalance.value = newBalance
        _activeTrade.value = null

        viewModelScope.launch {
            // Check limits
            val progressPcts = ((newBalance - 10000.0) / 1000.0).coerceIn(-1.0, 1.0)
            val currentMaxDrawdown = ((10000.0 - newBalance) / 10000.0 * 100.0).toFloat().coerceAtLeast(0.0f)

            if (newBalance >= 11000.0) {
                // Passed Challenge!
                _challengeMessage.value = "🎉 CONGRATULATIONS! You reached the profit goal. Challenge status upgraded."
                _currentSimBalance.value = 11000.0

                wallet.value?.let { currentWallet ->
                    repository.updateWallet(
                        currentWallet.copy(
                            evaluationPhase = 2, // Setup passed code
                            evaluationProfitPct = 100.0f,
                            accountBalance = currentWallet.accountBalance + 12000.0, // Inject a custom $12,000 developer mock reward!
                            currentDrawdownPct = currentMaxDrawdown
                        )
                    )
                }

                repository.recordCustomRiskAlert(
                    title = "Prop Evaluation Passed",
                    description = "Target matched with total equity at $11,000. Global payout verification code generated.",
                    alertType = "CRITICAL" // Highlight gold flag!
                )
            } else if (newBalance <= 9500.0) {
                // Failed Challenge
                _challengeMessage.value = "❌ DRAWDOWN BREACHED: Max allowable drawdown exceeded. Current simulator reset."
                _currentSimBalance.value = 10000.0

                wallet.value?.let { currentWallet ->
                    repository.updateWallet(
                        currentWallet.copy(
                            evaluationPhase = 0, // Reset to non started
                            evaluationProfitPct = 0.0f,
                            currentDrawdownPct = 5.0f
                        )
                    )
                }

                repository.recordCustomRiskAlert(
                    title = "Risk Protocol Triggered",
                    description = "Position liquidation at maximum drawdown target (9,500). Evaluation status deactivated.",
                    alertType = "CRITICAL"
                )
            } else {
                _challengeMessage.value = "Position settled. Secured profit/loss of $${"%,.2f".format(profit)}."
                wallet.value?.let { currentWallet ->
                    val calculatedProfitPct = (((newBalance - 10000.0) / 1000.0) * 100.0).toFloat().coerceIn(0f, 100f)
                    repository.updateWallet(
                        currentWallet.copy(
                            evaluationProfitPct = calculatedProfitPct,
                            currentDrawdownPct = currentMaxDrawdown
                        )
                    )
                }
            }
        }
    }

    fun startChallenge() {
        _currentSimBalance.value = 10000.00
        _activeTrade.value = null
        _challengeMessage.value = "Evaluating live trader skill vectors... Reach $11,000 without hitting $9,500 threshold."
        
        viewModelScope.launch {
            wallet.value?.let { currentWallet ->
                repository.updateWallet(
                    currentWallet.copy(
                        evaluationPhase = 1, // Start challenge
                        evaluationProfitPct = 0.0f,
                        currentDrawdownPct = 0.0f
                    )
                )
            }
            repository.recordCustomRiskAlert(
                title = "Prop Account Activated",
                description = "Account 10,000 USD sandbox activated. Monitoring slippages and latency vectors.",
                alertType = "AI_INFO"
            )
        }
    }

    // --- Investor Allocations ---
    fun investInTrader(traderId: Int, traderName: String, amount: Double) {
        viewModelScope.launch {
            repository.investInTrader(traderId, traderName, amount)
        }
    }

    fun withdrawAllocation(investmentId: Int, baseAmount: Double, profit: Double) {
        viewModelScope.launch {
            repository.withdrawInvestment(investmentId, baseAmount, profit)
        }
    }

    fun toggleTraderInvestorWorkspace() {
        val current = wallet.value ?: return
        viewModelScope.launch {
            repository.updateWallet(current.copy(isTraderMode = !current.isTraderMode))
        }
    }

    // --- Multi-language / Payment simulations ---
    fun runKycSubmit() {
        val current = wallet.value ?: return
        viewModelScope.launch {
            repository.updateWallet(current.copy(kycStatus = "PENDING"))
            delay(1500)
            repository.updateWallet(current.copy(kycStatus = "APPROVED"))
            repository.recordCustomRiskAlert(
                title = "FATF / AML Screening Certified",
                description = "KYC checklist approved. Wallet access configured to Tier-2 unlimited clearances.",
                alertType = "AI_INFO"
            )
        }
    }

    fun depositWalletFunds(amount: Double) {
        val current = wallet.value ?: return
        viewModelScope.launch {
            repository.updateWallet(current.copy(accountBalance = current.accountBalance + amount))
            repository.recordCustomRiskAlert(
                title = "Stripe Checkout Deposit Succeeded",
                description = "Deposited $${"%,.2f".format(amount)} via simulated Stripe credit protocols.",
                alertType = "AI_INFO"
            )
        }
    }

    fun resetSandbox() {
        viewModelScope.launch {
            repository.resetSimulatedBalances()
            _currentSimBalance.value = 10000.0
            _activeTrade.value = null
            _challengeMessage.value = "Enter positions below. Reach +10% ($11,000) target without dropping past -5% ($9,500) limit."
        }
    }

    // --- AI Chatbot Interface ---
    fun sendCopilotMessage(userText: String) {
        if (userText.trim().isEmpty()) return

        _copilotMessages.value = _copilotMessages.value + (userText to true)
        _isCopilotLoading.value = true

        viewModelScope.launch {
            // Build simple context dump for the system instructions
            val contextString = buildString {
                append("Balance: $${wallet.value?.accountBalance}. ")
                append("Unearned Investments: ${investments.value.size} active allocations. ")
                append("Trader challenge status: ${when(wallet.value?.evaluationPhase) {
                    1 -> "ACTIVE"
                    2 -> "PASSED/FUNDED"
                    else -> "IDLE"
                }}")
            }

            val reply = repository.generateAiChatbotResponse(userText, contextString)
            _isCopilotLoading.value = false
            _copilotMessages.value = _copilotMessages.value + (reply to false)
        }
    }
}
