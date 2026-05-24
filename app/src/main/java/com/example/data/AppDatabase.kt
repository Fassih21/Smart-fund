package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface TraderDao {
    @Query("SELECT * FROM traders ORDER BY roi DESC")
    fun getAllTraders(): Flow<List<TraderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTraders(traders: List<TraderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrader(trader: TraderEntity)

    @Update
    suspend fun updateTrader(trader: TraderEntity)

    @Query("SELECT * FROM traders WHERE id = :id LIMIT 1")
    fun getTraderById(id: Int): Flow<TraderEntity?>
}

@Dao
interface InvestmentDao {
    @Query("SELECT * FROM investments ORDER BY timestamp DESC")
    fun getAllInvestments(): Flow<List<InvestmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvestment(investment: InvestmentEntity)

    @Delete
    suspend fun deleteInvestment(investment: InvestmentEntity)

    @Query("DELETE FROM investments")
    suspend fun clearInvestments()
}

@Dao
interface RiskAlertDao {
    @Query("SELECT * FROM risk_alerts ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<RiskAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: RiskAlertEntity)

    @Query("DELETE FROM risk_alerts")
    suspend fun clearAlerts()
}

@Dao
interface UserWalletDao {
    @Query("SELECT * FROM user_wallet WHERE id = 1 LIMIT 1")
    fun getWallet(): Flow<UserWalletEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateWallet(wallet: UserWalletEntity)
}

@Database(
    entities = [
        TraderEntity::class,
        InvestmentEntity::class,
        RiskAlertEntity::class,
        UserWalletEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun traderDao(): TraderDao
    abstract fun investmentDao(): InvestmentDao
    abstract fun riskAlertDao(): RiskAlertDao
    abstract fun userWalletDao(): UserWalletDao
}
