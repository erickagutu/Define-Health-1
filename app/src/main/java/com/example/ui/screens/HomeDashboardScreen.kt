package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ProductEntity
import com.example.ui.components.BroadcastBannerCard
import com.example.ui.components.EnergyTrendChart
import com.example.ui.components.HealthTipCard
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.components.WellnessScoreRing
import com.example.ui.viewmodel.DefineHealthUiState

@Composable
fun HomeDashboardScreen(
    state: DefineHealthUiState,
    onNavigateToCheckIn: () -> Unit,
    onRefreshAi: () -> Unit,
    onBuyProduct: (ProductEntity) -> Unit,
    onOpenAdminDashboard: () -> Unit
) {
    val user = state.activeUser ?: return
    val latestCheckIn = state.userCheckIns.firstOrNull()
    val physicalScore = latestCheckIn?.physicalScore ?: 76
    val mentalScore = latestCheckIn?.mentalScore ?: 78
    val firstName = user.fullName.substringBefore(" ")

    val recommendedProducts = state.products.filter { product ->
        val aiIds = state.aiInsight?.recommendedProductIds.orEmpty()
        product.isRecommended || product.id in aiIds
    }.take(3)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Greeting & Hero Banner
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        Box {
                            Image(
                                painter = painterResource(id = R.drawable.img_wellness_hero),
                                contentDescription = "Daily wellness overview artwork",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(132.dp)
                                    .clip(MaterialTheme.shapes.large),
                                contentScale = ContentScale.Crop
                            )
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onOpenAdminDashboard,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .testTag("home_admin_switch")
                                ) {
                                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Admin", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Good day, $firstName",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text(
                                text = state.aiInsight?.summaryHeadline
                                    ?: "BMI ${"%.1f".format(user.bmi)} (${user.bmiCategory}) • Focus: ${user.wellnessFocus}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = onNavigateToCheckIn,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("home_checkin_cta")
                            ) {
                                Icon(Icons.Filled.AddTask, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Log Today's Check-In (\"How are you feeling?\")")
                            }
                        }
                    }
                }
            }

            // Physical & Mental Wellness Score Rings
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WellnessScoreRing(
                        title = "Physical Health",
                        score = physicalScore,
                        subtitle = latestCheckIn?.let { "Energy ${it.energyLevel}/5 • ${it.sleepHours}h sleep" } ?: "Baseline score",
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    WellnessScoreRing(
                        title = "Mental Wellness",
                        score = mentalScore,
                        subtitle = latestCheckIn?.let { "Mood: ${it.mood}" } ?: "Ready to check in",
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Custom Canvas 7-day trend
            item {
                EnergyTrendChart(checkIns = state.userCheckIns)
            }

            // Latest Admin Broadcasts
            if (state.broadcasts.isNotEmpty()) {
                item {
                    Text("Admin Wellness Broadcasts", style = MaterialTheme.typography.titleLarge)
                }
                items(state.broadcasts.take(2), key = { "broadcast_${it.id}" }) { broadcast ->
                    BroadcastBannerCard(broadcast = broadcast)
                }
            }

            // AI Health Tips & Notice
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text("Personalized Health Tips", style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(
                        onClick = onRefreshAi,
                        modifier = Modifier.testTag("refresh_ai_tips_button")
                    ) {
                        if (state.isRefreshingAi) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh AI insights")
                        }
                    }
                }
            }

            item {
                SampleAiNoticeBanner()
            }

            if (state.aiInsight != null) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = state.aiInsight.profileAnalysis,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            items(state.tips.take(5), key = { "tip_${it.id}" }) { tip ->
                HealthTipCard(tip = tip)
            }

            // Recommended Wellness Products with direct M-Pesa Purchase
            item {
                Text("Recommended Wellness Products", style = MaterialTheme.typography.titleLarge)
            }

            items(recommendedProducts, key = { "rec_prod_${it.id}" }) { product ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_wellness_product),
                            contentDescription = product.name,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(MaterialTheme.shapes.small),
                            contentScale = ContentScale.Crop
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(product.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Ideal for: ${product.recommendedFor}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "KES ${product.priceKes}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = { onBuyProduct(product) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_buy_product_${product.id}")
                        ) {
                            Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Buy")
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
