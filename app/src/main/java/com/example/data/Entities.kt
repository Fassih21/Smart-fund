package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "traders")
data class TraderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val avatarSeed: String,
    val roi: Float,
    val maxDrawdown: Float,
    val winRate: Float,
    val strategyType: String,
    val followers: Int,
    val trustScore: Int,
    val verified: Boolean = true,
    val isFunded: Boolean = false,
    val pnlHistoryJson: String, // Comma-separated PnL graph numbers, e.g. "10,12,11,15,14,19,21"
    val totalCapitalFunded: Double = 50000.0
)

@Entity(tableName = "investments")
data class InvestmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val traderId: Int,
    val traderName: String,
    val amount: Double,
    val roiCurrent: Float,
    val profitEarned: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "risk_alerts")
data class RiskAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val alertType: String, // "CRITICAL", "WARNING", "AI_INFO"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_wallet")
data class UserWalletEntity(
    @PrimaryKey val id: Int = 1, // Singleton row for the local sandbox user
    val accountBalance: Double = 10000.0, // Investor liquid capital or trader starting cash
    val investorEquityLocked: Double = 0.0, // Invested balance in other traders
    val evaluationPhase: Int = 0, // 0 = Idle, 1 = Active Challenge, 2 = Passed & Funded
    val evaluationProfitPct: Float = 0.0f, // Current progress in prop verification
    val currentDrawdownPct: Float = 0.0f, // Drawdown recorded in modern sim
    val kycStatus: String = "NOT_STARTED", // "NOT_STARTED", "PENDING", "APPROVED"
    val isTraderMode: Boolean = false // Toggle landing workspace state
)
