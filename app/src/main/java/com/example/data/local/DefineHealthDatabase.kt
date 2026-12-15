package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfileEntity::class,
        HealthCheckInEntity::class,
        HealthTipEntity::class,
        ProductEntity::class,
        BroadcastMessageEntity::class,
        DispatchLogEntity::class,
        MpesaTransactionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class DefineHealthDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun healthCheckInDao(): HealthCheckInDao
    abstract fun healthTipDao(): HealthTipDao
    abstract fun productDao(): ProductDao
    abstract fun broadcastDao(): BroadcastDao
    abstract fun dispatchLogDao(): DispatchLogDao
    abstract fun mpesaTransactionDao(): MpesaTransactionDao

    companion object {
        @Volatile
        private var INSTANCE: DefineHealthDatabase? = null

        fun getInstance(context: Context): DefineHealthDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DefineHealthDatabase::class.java,
                    "define_health.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .addCallback(SeedCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedCallback(private val appContext: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val database = getInstance(appContext)
                seedInitialData(database)
            }
        }

        private suspend fun seedInitialData(db: DefineHealthDatabase) {
            val now = System.currentTimeMillis()
            val dayMs = 86_400_000L

            // Seed 1 Admin & 2 Sample Member Profiles for Admin Dashboard inspection
            val adminId = db.userProfileDao().insertUser(
                UserProfileEntity(
                    fullName = "Dr. Amani Wanjiku",
                    email = "admin@definehealth.app",
                    phoneNumber = "254712000100",
                    role = "ADMIN",
                    age = 34,
                    gender = "Female",
                    heightCm = 168f,
                    weightKg = 62f,
                    occupation = "Clinical Wellness Lead",
                    activityLevel = "Active",
                    wellnessFocus = "Mental Calm",
                    sleepGoalHours = 8f,
                    waterGoalGlasses = 8,
                    healthNotes = "Define Health Wellness Administrator",
                    createdAt = now - 10 * dayMs
                )
            )

            val member1Id = db.userProfileDao().insertUser(
                UserProfileEntity(
                    fullName = "Kevin Otieno",
                    email = "kevin.otieno@example.com",
                    phoneNumber = "254722123456",
                    role = "USER",
                    age = 29,
                    gender = "Male",
                    heightCm = 176f,
                    weightKg = 74f,
                    occupation = "Software Engineer",
                    activityLevel = "Moderate",
                    wellnessFocus = "Physical Fitness",
                    sleepGoalHours = 7.5f,
                    waterGoalGlasses = 8,
                    healthNotes = "Desk posture stiffness & evening screen fatigue",
                    createdAt = now - 6 * dayMs
                )
            )

            val member2Id = db.userProfileDao().insertUser(
                UserProfileEntity(
                    fullName = "Faith Njeri",
                    email = "faith.njeri@example.com",
                    phoneNumber = "254733987654",
                    role = "USER",
                    age = 31,
                    gender = "Female",
                    heightCm = 164f,
                    weightKg = 60f,
                    occupation = "Accountant",
                    activityLevel = "Sedentary",
                    wellnessFocus = "Mental Calm",
                    sleepGoalHours = 8f,
                    waterGoalGlasses = 8,
                    healthNotes = "Quarter-end stress & mild dehydration",
                    createdAt = now - 5 * dayMs
                )
            )

            // Seed Check-ins for sample members
            db.healthCheckInDao().insertCheckIn(
                HealthCheckInEntity(
                    userId = member1Id,
                    energyLevel = 4,
                    mood = "Focused",
                    stressLevel = 2,
                    sleepHours = 7.5f,
                    waterGlasses = 7,
                    physicalSymptoms = "Mild neck tension",
                    mentalNote = "Good morning walk helped clear my mind.",
                    physicalScore = 82,
                    mentalScore = 84,
                    createdAt = now - 1 * dayMs
                )
            )
            db.healthCheckInDao().insertCheckIn(
                HealthCheckInEntity(
                    userId = member2Id,
                    energyLevel = 2,
                    mood = "Stressed",
                    stressLevel = 4,
                    sleepHours = 5.5f,
                    waterGlasses = 4,
                    physicalSymptoms = "Headache and tired eyes",
                    mentalNote = "Heavy workload today; need better sleep.",
                    physicalScore = 58,
                    mentalScore = 52,
                    createdAt = now - 1 * dayMs
                )
            )

            // Seed Curated Wellness Products (KES)
            val products = listOf(
                ProductEntity(
                    name = "Ashwagandha Calm Complex",
                    description = "Adaptogenic root extract standardized for cortisol balance, mental calm, and stress resilience.",
                    category = "Mental Calm",
                    priceKes = 2450,
                    recommendedFor = "Stressed, Anxious, High Stress",
                    isRecommended = true,
                    sentViaPush = true,
                    sentViaEmail = true,
                    createdAt = now - 4 * dayMs
                ),
                ProductEntity(
                    name = "Magnesium Glycinate Sleep+",
                    description = "Gentle chelated magnesium with L-theanine to support deep restorative sleep and muscle recovery.",
                    category = "Sleep & Recovery",
                    priceKes = 2800,
                    recommendedFor = "Tired, Low Sleep, Muscle Soreness",
                    isRecommended = true,
                    sentViaPush = false,
                    sentViaEmail = true,
                    createdAt = now - 3 * dayMs
                ),
                ProductEntity(
                    name = "Vitality B12 + Electrolyte Pack",
                    description = "Zero-sugar hydration sachets with B-complex vitamins and electrolytes for sustained physical energy.",
                    category = "Hydration",
                    priceKes = 1650,
                    recommendedFor = "Low Energy, Dehydration, Active",
                    isRecommended = true,
                    sentViaPush = true,
                    sentViaEmail = false,
                    createdAt = now - 2 * dayMs
                ),
                ProductEntity(
                    name = "Omega-3 Clarity & Heart Softgels",
                    description = "Purified EPA/DHA marine omega-3s for cognitive sharpness, joint mobility, and cardiovascular health.",
                    category = "Supplements",
                    priceKes = 3100,
                    recommendedFor = "Desk Occupation, Focus, Heart Health",
                    isRecommended = true,
                    sentViaPush = false,
                    sentViaEmail = false,
                    createdAt = now - 1 * dayMs
                ),
                ProductEntity(
                    name = "Ergonomic Posture & Stretch Band",
                    description = "Resistance mobility band with 10-minute desk posture recovery guide for long workdays.",
                    category = "Fitness",
                    priceKes = 1200,
                    recommendedFor = "Sedentary, Back/Neck Stiffness",
                    isRecommended = false,
                    sentViaPush = false,
                    sentViaEmail = false,
                    createdAt = now - 1 * dayMs
                )
            )
            products.forEach { db.productDao().insertProduct(it) }

            // Seed Welcome Broadcast & Admin Tip
            db.broadcastDao().insertBroadcast(
                BroadcastMessageEntity(
                    title = "Welcome to Daily Vitality Week",
                    message = "Log your morning energy and mood check-ins daily to unlock tailored physical and mental wellness insights.",
                    category = "GENERAL",
                    targetFocus = "All Users",
                    sentViaPush = true,
                    sentViaEmail = true,
                    recipientCount = 2,
                    createdAt = now - 2 * dayMs
                )
            )
            db.healthTipDao().insertTip(
                HealthTipEntity(
                    targetUserId = null,
                    title = "The 20-20-20 Desk Reset",
                    body = "Every 20 minutes of screen work, look 20 feet away for 20 seconds and take three slow nasal breaths to lower mental fatigue.",
                    category = "MENTAL",
                    source = "ADMIN",
                    sentViaPush = true,
                    sentViaEmail = true,
                    createdAt = now - 1 * dayMs
                )
            )
            // Keep unused variable referenced cleanly
            if (adminId > 0) {
                db.dispatchLogDao().insertLog(
                    DispatchLogEntity(
                        channel = "EMAIL",
                        recipientEmail = "All Members",
                        subject = "Welcome to Daily Vitality Week",
                        body = "Daily wellness reminder & tips enabled for Define Health members.",
                        status = "DELIVERED",
                        createdAt = now - 2 * dayMs
                    )
                )
            }
        }
    }
}
