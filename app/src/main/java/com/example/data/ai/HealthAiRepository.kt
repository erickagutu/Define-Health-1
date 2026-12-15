package com.example.data.ai

import com.example.data.local.HealthCheckInEntity
import com.example.data.local.HealthTipEntity
import com.example.data.local.ProductEntity
import com.example.data.local.UserProfileEntity
import kotlinx.coroutines.delay

data class AiInsightResult(
    val summaryHeadline: String,
    val profileAnalysis: String,
    val generatedTips: List<HealthTipEntity>,
    val recommendedProductIds: List<Long>,
    val isSamplePlaceholderMode: Boolean
)

/**
 * Abstraction for AI-powered health tips and product recommendations.
 * Backed by PlaceholderHealthAiRepository until Firebase AI Logic is enabled.
 */
interface HealthAiRepository {
    val isPlaceholderMode: Boolean
    suspend fun generatePersonalizedInsights(
        profile: UserProfileEntity,
        recentCheckIns: List<HealthCheckInEntity>,
        catalog: List<ProductEntity>
    ): AiInsightResult
}

/**
 * Placeholder implementation used when Firebase AI Logic is not enabled.
 * Generates clearly labeled sample tips and product matches tailored to the
 * user's logged health profile and recent check-ins without calling Gemini APIs.
 */
class PlaceholderHealthAiRepository : HealthAiRepository {
    override val isPlaceholderMode: Boolean = true

    override suspend fun generatePersonalizedInsights(
        profile: UserProfileEntity,
        recentCheckIns: List<HealthCheckInEntity>,
        catalog: List<ProductEntity>
    ): AiInsightResult {
        delay(350) // Simulate brief generation pass cleanly

        val latest = recentCheckIns.firstOrNull()
        val avgEnergy = if (recentCheckIns.isNotEmpty()) {
            recentCheckIns.map { it.energyLevel }.average()
        } else 3.0
        val avgSleep = if (recentCheckIns.isNotEmpty()) {
            recentCheckIns.map { it.sleepHours.toDouble() }.average()
        } else profile.sleepGoalHours.toDouble()

        val tips = mutableListOf<HealthTipEntity>()
        val recommendedIds = mutableListOf<Long>()

        // 1. Mental health & stress-aware sample tip
        val mood = latest?.mood ?: "Balanced"
        val stress = latest?.stressLevel ?: 3
        if (stress >= 4 || mood in listOf("Stressed", "Anxious")) {
            tips += HealthTipEntity(
                targetUserId = profile.id,
                title = "[Sample AI] Box Breathing for ${profile.occupation}",
                body = "Your recent check-in noted $mood mood (stress $stress/5). Try 4-4-4-4 box breathing between work blocks and limit afternoon caffeine.",
                category = "MENTAL",
                source = "AI_SAMPLE",
                sentViaPush = true,
                sentViaEmail = true
            )
            catalog.firstOrNull { it.category == "Mental Calm" }?.let { recommendedIds += it.id }
        } else {
            tips += HealthTipEntity(
                targetUserId = profile.id,
                title = "[Sample AI] Mindful Focus Cadence",
                body = "With a calm $mood baseline, anchor your ${profile.occupation} schedule with a 5-minute gratitude & posture reset after lunch.",
                category = "MENTAL",
                source = "AI_SAMPLE",
                sentViaPush = true,
                sentViaEmail = false
            )
        }

        // 2. Physical energy, BMI & hydration sample tip
        if (avgEnergy < 3.5 || (latest?.waterGlasses ?: 6) < profile.waterGoalGlasses) {
            tips += HealthTipEntity(
                targetUserId = profile.id,
                title = "[Sample AI] Midday Energy & Hydration Boost",
                body = "Your average energy is ${"%.1f".format(avgEnergy)}/5. Aim for ${profile.waterGoalGlasses} glasses of water today and add a 15-minute brisk walk to counter ${profile.activityLevel.lowercase()} hours.",
                category = "PHYSICAL",
                source = "AI_SAMPLE",
                sentViaPush = true,
                sentViaEmail = true
            )
            catalog.firstOrNull { it.category == "Hydration" }?.let { recommendedIds += it.id }
        } else {
            tips += HealthTipEntity(
                targetUserId = profile.id,
                title = "[Sample AI] Maintain Vitality Momentum",
                body = "Your physical energy (${"%.1f".format(avgEnergy)}/5) and BMI (${"%.1f".format(profile.bmi)} - ${profile.bmiCategory}) are trending steady. Pair protein-rich meals with 25 mins of mobility work.",
                category = "NUTRITION",
                source = "AI_SAMPLE",
                sentViaPush = false,
                sentViaEmail = true
            )
        }

        // 3. Sleep & Recovery sample tip
        if (avgSleep < profile.sleepGoalHours - 0.5f) {
            tips += HealthTipEntity(
                targetUserId = profile.id,
                title = "[Sample AI] Sleep Debt Recovery Plan",
                body = "Averaging ${"%.1f".format(avgSleep)}h vs your ${"%.1f".format(profile.sleepGoalHours)}h target. Dim screens 45 minutes before bed to boost overnight recovery.",
                category = "SLEEP",
                source = "AI_SAMPLE",
                sentViaPush = true,
                sentViaEmail = true
            )
            catalog.firstOrNull { it.category == "Sleep & Recovery" }?.let { recommendedIds += it.id }
        }

        if (recommendedIds.isEmpty()) {
            catalog.take(2).forEach { recommendedIds += it.id }
        }

        val summary = "Sample Profile Snapshot for ${profile.fullName.substringBefore(" ")}: " +
            "BMI ${"%.1f".format(profile.bmi)} (${profile.bmiCategory}) • Focus: ${profile.wellnessFocus}"

        val analysis = buildString {
            append("Sample AI Insight Summary: ")
            append("Based on ${recentCheckIns.size} logged check-in(s) and your ${profile.occupation} routine, ")
            append("prioritize ${if (avgSleep < profile.sleepGoalHours) "sleep consistency" else "steady hydration"} ")
            append("and ${if (stress >= 4) "daily stress decompression" else "active mobility breaks"}. ")
            append("Connect Firebase AI Logic for live Gemini analysis.")
        }

        return AiInsightResult(
            summaryHeadline = summary,
            profileAnalysis = analysis,
            generatedTips = tips,
            recommendedProductIds = recommendedIds.distinct(),
            isSamplePlaceholderMode = true
        )
    }
}
