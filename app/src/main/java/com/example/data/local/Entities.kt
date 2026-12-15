package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.math.pow

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val role: String = "USER", // "USER" or "ADMIN"
    val age: Int,
    val gender: String,
    val heightCm: Float,
    val weightKg: Float,
    val occupation: String,
    val activityLevel: String, // Sedentary, Moderate, Active, Very Active
    val wellnessFocus: String, // Physical Fitness, Mental Calm, Sleep & Recovery, Nutrition
    val sleepGoalHours: Float = 8f,
    val waterGoalGlasses: Int = 8,
    val healthNotes: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val bmi: Float
        get() {
            val heightM = (heightCm / 100f).coerceAtLeast(0.5f)
            return weightKg / heightM.pow(2)
        }

    val bmiCategory: String
        get() = when {
            bmi < 18.5f -> "Underweight"
            bmi < 25f -> "Healthy Weight"
            bmi < 30f -> "Overweight"
            else -> "Obese"
        }
}

@Entity(tableName = "health_check_ins")
data class HealthCheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val energyLevel: Int, // 1..5 ("Do you feel energetic today?")
    val mood: String, // Calm, Happy, Focused, Tired, Stressed, Anxious
    val stressLevel: Int, // 1..5
    val sleepHours: Float,
    val waterGlasses: Int,
    val physicalSymptoms: String,
    val mentalNote: String,
    val physicalScore: Int, // 0..100
    val mentalScore: Int, // 0..100
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "health_tips")
data class HealthTipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetUserId: Long? = null, // null = visible to all
    val title: String,
    val body: String,
    val category: String, // PHYSICAL, MENTAL, NUTRITION, SLEEP
    val source: String, // AI_SAMPLE, ADMIN
    val sentViaPush: Boolean = true,
    val sentViaEmail: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val category: String, // Supplements, Hydration, Mental Calm, Fitness
    val priceKes: Int,
    val recommendedFor: String,
    val isRecommended: Boolean = true,
    val sentViaPush: Boolean = false,
    val sentViaEmail: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "broadcast_messages")
data class BroadcastMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val category: String, // GENERAL, PHYSICAL, MENTAL, URGENT
    val targetFocus: String, // All Users, Physical Fitness, Mental Calm, etc.
    val sentViaPush: Boolean = true,
    val sentViaEmail: Boolean = true,
    val recipientCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "dispatch_logs")
data class DispatchLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val channel: String, // PUSH, EMAIL
    val recipientEmail: String,
    val subject: String,
    val body: String,
    val status: String, // DELIVERED, QUEUED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mpesa_transactions")
data class MpesaTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val amountKes: Int,
    val phoneNumber: String,
    val recipientNumber: String = "0757642930",
    val paymentChannel: String = "Pochi la Biashara",
    val merchantRequestId: String,
    val checkoutRequestId: String,
    val mpesaReceiptNumber: String,
    val resultCode: String,
    val resultDescription: String,
    val status: String, // SUCCESS, FAILED, CANCELLED, PENDING
    val isSandboxSimulation: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
