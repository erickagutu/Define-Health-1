package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles WHERE role = 'USER' ORDER BY createdAt DESC")
    fun observeMembers(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: Long): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserProfileEntity?

    @Query("SELECT * FROM user_profiles WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserProfileEntity?

    @Query("SELECT * FROM user_profiles WHERE role = 'USER'")
    suspend fun getAllMembersOnce(): List<UserProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserProfileEntity): Long

    @Update
    suspend fun updateUser(user: UserProfileEntity)
}

@Dao
interface HealthCheckInDao {
    @Query("SELECT * FROM health_check_ins WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeCheckInsForUser(userId: Long): Flow<List<HealthCheckInEntity>>

    @Query("SELECT * FROM health_check_ins ORDER BY createdAt DESC")
    fun observeAllCheckIns(): Flow<List<HealthCheckInEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: HealthCheckInEntity): Long
}

@Dao
interface HealthTipDao {
    @Query("SELECT * FROM health_tips WHERE targetUserId IS NULL OR targetUserId = :userId ORDER BY createdAt DESC")
    fun observeTipsForUser(userId: Long): Flow<List<HealthTipEntity>>

    @Query("SELECT * FROM health_tips ORDER BY createdAt DESC")
    fun observeAllTips(): Flow<List<HealthTipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTip(tip: HealthTipEntity): Long

    @Query("DELETE FROM health_tips WHERE targetUserId = :userId AND source = 'AI_SAMPLE'")
    suspend fun clearSampleTipsForUser(userId: Long)
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY isRecommended DESC, createdAt DESC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products")
    suspend fun getAllProductsOnce(): List<ProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long
}

@Dao
interface BroadcastDao {
    @Query("SELECT * FROM broadcast_messages ORDER BY createdAt DESC")
    fun observeAllBroadcasts(): Flow<List<BroadcastMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBroadcast(broadcast: BroadcastMessageEntity): Long
}

@Dao
interface DispatchLogDao {
    @Query("SELECT * FROM dispatch_logs ORDER BY createdAt DESC LIMIT 100")
    fun observeDispatchLogs(): Flow<List<DispatchLogEntity>>

    @Query("SELECT * FROM dispatch_logs WHERE recipientEmail = :email OR recipientEmail = 'All Members' ORDER BY createdAt DESC LIMIT 50")
    fun observeLogsForEmail(email: String): Flow<List<DispatchLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: DispatchLogEntity): Long
}

@Dao
interface MpesaTransactionDao {
    @Query("SELECT * FROM mpesa_transactions WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeTransactionsForUser(userId: Long): Flow<List<MpesaTransactionEntity>>

    @Query("SELECT * FROM mpesa_transactions ORDER BY createdAt DESC")
    fun observeAllTransactions(): Flow<List<MpesaTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: MpesaTransactionEntity): Long
}
