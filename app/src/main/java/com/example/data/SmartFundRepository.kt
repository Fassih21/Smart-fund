package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SmartFundRepository(private val context: Context) {

    private val db: AppDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "smartfund_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    private val traderDao = db.traderDao()
    private val investmentDao = db.investmentDao()
    private val riskAlertDao = db.riskAlertDao()
    private val userWalletDao = db.userWalletDao()

    // Exposed Reactive Streams as mandated
    val allTraders: Flow<List<TraderEntity>> = traderDao.getAllTraders()
    val allInvestments: Flow<List<InvestmentEntity>> = investmentDao.getAllInvestments()
    val allRiskAlerts: Flow<List<RiskAlertEntity>> = riskAlertDao.getAllAlerts()
    val userWallet: Flow<UserWalletEntity?> = userWalletDao.getWallet()

    init {
        // Hydrate database with mock prop traders and default balances asynchronously
        CoroutineScope(Dispatchers.IO).launch {
            hydrateDatabaseIfEmpty()
        }
    }

    private suspend fun hydrateDatabaseIfEmpty() {
        // Core Wallet check & setup
        val wallet = userWalletDao.getWallet().firstOrNull()
        if (wallet == null) {
            userWalletDao.insertOrUpdateWallet(
                UserWalletEntity(
                    id = 1,
                    accountBalance = 75000.0, // Free investor cash balance
                    investorEquityLocked = 0.0,
                    evaluationPhase = 0, // No evaluation started yet
                    evaluationProfitPct = 0.0f,
                    currentDrawdownPct = 0.0f,
                    kycStatus = "NOT_STARTED",
                    isTraderMode = false
                )
            )
        }

        // Traders check & setup
        val tradersList = traderDao.getAllTraders().firstOrNull()
        if (tradersList.isNullOrEmpty()) {
            val defaultTraders = listOf(
                TraderEntity(
                    name = "Apex Alpha",
                    avatarSeed = "alpha",
                    roi = 24.8f,
                    maxDrawdown = 4.2f,
                    winRate = 78.5f,
                    strategyType = "HFT Momentum",
                    followers = 1540,
                    trustScore = 98,
                    verified = true,
                    isFunded = true,
                    pnlHistoryJson = "10,12,11,15,14,19,21,20,24,25,23,24.8",
                    totalCapitalFunded = 150000.00
                ),
                TraderEntity(
                    name = "Elena Rostova",
                    avatarSeed = "elena",
                    roi = 14.2f,
                    maxDrawdown = 1.9f,
                    winRate = 81.2f,
                    strategyType = "Swing Trading",
                    followers = 2840,
                    trustScore = 99,
                    verified = true,
                    isFunded = true,
                    pnlHistoryJson = "2,3,4,6,5,8,9,11,12,12.5,13.8,14.2",
                    totalCapitalFunded = 100000.00
                ),
                TraderEntity(
                    name = "Quantum AI Corp",
                    avatarSeed = "quant",
                    roi = 32.5f,
                    maxDrawdown = 6.8f,
                    winRate = 69.4f,
                    strategyType = "AI Quantitative",
                    followers = 940,
                    trustScore = 91,
                    verified = true,
                    isFunded = true,
                    pnlHistoryJson = "-2,3,1,10,8,15,12,22,18,28,26,32.5",
                    totalCapitalFunded = 250000.00
                ),
                TraderEntity(
                    name = "Max Bullish",
                    avatarSeed = "bull",
                    roi = 41.2f,
                    maxDrawdown = 12.4f,
                    winRate = 62.1f,
                    strategyType = "Scalping",
                    followers = 530,
                    trustScore = 84,
                    verified = true,
                    isFunded = false,
                    pnlHistoryJson = "5,0,-5,10,5,25,15,35,28,45,39,41.2",
                    totalCapitalFunded = 25000.00
                ),
                TraderEntity(
                    name = "Vanguard Premium",
                    avatarSeed = "vang",
                    roi = 8.5f,
                    maxDrawdown = 1.1f,
                    winRate = 88.0f,
                    strategyType = "Forex Gold Trend",
                    followers = 4120,
                    trustScore = 97,
                    verified = true,
                    isFunded = true,
                    pnlHistoryJson = "1,2,3,3.5,4,5,5.5,6.2,7,7.8,8.1,8.5",
                    totalCapitalFunded = 350000.00
                ),
                TraderEntity(
                    name = "Cyber Spreads",
                    avatarSeed = "cyber",
                    roi = 11.8f,
                    maxDrawdown = 0.8f,
                    winRate = 92.4f,
                    strategyType = "Arbitrage",
                    followers = 1890,
                    trustScore = 96,
                    verified = true,
                    isFunded = true,
                    pnlHistoryJson = "2,3,4,4.5,5.2,6.1,7.0,8.2,9.1,10.0,11.1,11.8",
                    totalCapitalFunded = 75000.00
                )
            )
            traderDao.insertTraders(defaultTraders)
        }

        // Initialize Risk Engine standard logs
        val alerts = riskAlertDao.getAllAlerts().firstOrNull()
        if (alerts.isNullOrEmpty()) {
            riskAlertDao.insertAlert(
                RiskAlertEntity(
                    title = "System Integrity Operational",
                    description = "AI fraud scoring database updated successfully. Checking dual network signatures.",
                    alertType = "AI_INFO"
                )
            )
            riskAlertDao.insertAlert(
                RiskAlertEntity(
                    title = "Market Volatility Threshold",
                    description = "BTC/USD 1H volatility crossed 84th percentile. AI automatic max-drawdown fuses are active.",
                    alertType = "WARNING"
                )
            )
        }
    }

    // --- Trader Operations ---
    suspend fun updateTrader(trader: TraderEntity) = withContext(Dispatchers.IO) {
        traderDao.updateTrader(trader)
    }

    suspend fun insertTrader(trader: TraderEntity) = withContext(Dispatchers.IO) {
        traderDao.insertTrader(trader)
    }

    // --- Investment Operations ---
    suspend fun investInTrader(traderId: Int, traderName: String, amount: Double) = withContext(Dispatchers.IO) {
        val currentWallet = userWalletDao.getWallet().firstOrNull() ?: return@withContext
        if (currentWallet.accountBalance >= amount) {
            val updatedWallet = currentWallet.copy(
                accountBalance = currentWallet.accountBalance - amount,
                investorEquityLocked = currentWallet.investorEquityLocked + amount
            )
            userWalletDao.insertOrUpdateWallet(updatedWallet)

            // Randomize starting profit dynamic values to give dynamic responsive feel immediately!
            val newInvestment = InvestmentEntity(
                traderId = traderId,
                traderName = traderName,
                amount = amount,
                roiCurrent = 0.0f,
                profitEarned = 0.0
            )
            investmentDao.insertInvestment(newInvestment)

            // Trigger AI alert record
            riskAlertDao.insertAlert(
                RiskAlertEntity(
                    title = "Portfolio Expansion Logged",
                    description = "Capital allocation of $${"%,.2f".format(amount)} allocated into $traderName.",
                    alertType = "AI_INFO"
                )
            )
        }
    }

    suspend fun withdrawInvestment(investmentId: Int, amount: Double, collectedProfit: Double) = withContext(Dispatchers.IO) {
        val currentWallet = userWalletDao.getWallet().firstOrNull() ?: return@withContext
        val refundValue = amount + collectedProfit
        val updatedWallet = currentWallet.copy(
            accountBalance = currentWallet.accountBalance + refundValue,
            investorEquityLocked = (currentWallet.investorEquityLocked - amount).coerceAtLeast(0.0)
        )
        userWalletDao.insertOrUpdateWallet(updatedWallet)

        // Clear investment item
        db.query("DELETE FROM investments WHERE id = $investmentId", null)

        riskAlertDao.insertAlert(
            RiskAlertEntity(
                title = "Allocation Settlement",
                description = "Withdrew allocation plus profit totaling $${"%,.2f".format(refundValue)} back to liquid wallet balance.",
                alertType = "AI_INFO"
            )
        )
    }

    // --- General Wallet Toggles & Updates ---
    suspend fun updateWallet(wallet: UserWalletEntity) = withContext(Dispatchers.IO) {
        userWalletDao.insertOrUpdateWallet(wallet)
    }

    suspend fun resetSimulatedBalances() = withContext(Dispatchers.IO) {
        val currentWallet = userWalletDao.getWallet().firstOrNull() ?: return@withContext
        userWalletDao.insertOrUpdateWallet(
            currentWallet.copy(
                accountBalance = 75000.0,
                investorEquityLocked = 0.0,
                evaluationPhase = 0,
                evaluationProfitPct = 0.0f,
                currentDrawdownPct = 0.0f,
                kycStatus = "NOT_STARTED"
            )
        )
        investmentDao.clearInvestments()
        riskAlertDao.clearAlerts()
        riskAlertDao.insertAlert(
            RiskAlertEntity(
                title = "Sandbox Environment Reset",
                description = "Balances restored to standard seeds. Mock records refreshed.",
                alertType = "AI_INFO"
            )
        )
    }

    suspend fun recordCustomRiskAlert(title: String, description: String, alertType: String) = withContext(Dispatchers.IO) {
        riskAlertDao.insertAlert(
            RiskAlertEntity(
                title = title,
                description = description,
                alertType = alertType
            )
        )
    }

    // --- Smart Gemini Integration ---
    suspend fun generateAiChatbotResponse(userMessage: String, contextString: String): String {
        val systemMessage = """
            You are SmartFund's Core AI Trading & Risk Management Co-Pilot. You answer questions about prop trading evaluation, risk scoring, capital allocations, and portfolio management.
            Ground your facts precisely in our parameters:
            - SmartFund allows talented traders to take the "Evaluation Challenge" and manage up to $100k+ in investor capital.
            - Investors earn live returns by allocating capital securely through our platform directly into verified funded traders, like Elena Rostova, Apex Alpha, or Quantum AI.
            - AI actively monitors fraud vectors and protects users from drawdown spikes using dynamic risk switches.
            
            Current context state: $contextString
            Be concise, professional, premium SaaS grade, and do not use excessively academic words.
        """.trimIndent()
        
        return GeminiNetworkClient.queryGemini(prompt = userMessage, systemInstruction = systemMessage)
    }
}
