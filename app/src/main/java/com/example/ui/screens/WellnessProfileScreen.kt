package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.UserProfileEntity
import com.example.ui.components.HealthProfileSummaryCard
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.MpesaGreen
import com.example.ui.viewmodel.DefineHealthUiState

@Composable
fun WellnessProfileScreen(
    state: DefineHealthUiState,
    onUpdateProfile: (UserProfileEntity) -> Unit,
    onSwitchAccount: () -> Unit
) {
    val user = state.activeUser ?: return
    val context = LocalContext.current
    var showEditDialog by rememberSaveable { mutableStateOf(false) }

    val userDispatchLogs = state.dispatchLogs.filter {
        it.recipientEmail.contains(user.email, ignoreCase = true) ||
            it.recipientEmail.contains("All", ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("My Health Profile", style = MaterialTheme.typography.headlineMedium)
                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("edit_profile_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit")
                    }
                }
            }

            item {
                HealthProfileSummaryCard(profile = user, checkIns = state.userCheckIns)
            }

            // Email & Push Inbox
            item {
                Text("Push & Email Updates Inbox", style = MaterialTheme.typography.titleLarge)
            }

            if (userDispatchLogs.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            "No email or push updates dispatched yet. Check back after admin broadcasts or new tips.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(userDispatchLogs.take(8), key = { "inbox_${it.id}" }) { log ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (log.channel == "EMAIL") Icons.Filled.Email else Icons.Filled.NotificationsActive,
                                    contentDescription = log.channel,
                                    tint = if (log.channel == "EMAIL") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(log.subject, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Text(
                                    formatTimestamp(log.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(log.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (log.channel == "EMAIL") {
                                TextButton(
                                    onClick = {
                                        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                            data = Uri.parse("mailto:${user.email}")
                                            putExtra(Intent.EXTRA_SUBJECT, log.subject)
                                            putExtra(Intent.EXTRA_TEXT, log.body)
                                        }
                                        runCatching { context.startActivity(emailIntent) }
                                    },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("Open in Email Client")
                                }
                            }
                        }
                    }
                }
            }

            // M-Pesa Receipts
            if (state.userTransactions.isNotEmpty()) {
                item {
                    Text("M-Pesa Order History", style = MaterialTheme.typography.titleLarge)
                }
                items(state.userTransactions, key = { "profile_tx_${it.id}" }) { tx ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${tx.productName} x${tx.quantity}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${tx.paymentChannel} (${tx.recipientNumber}) • ${tx.resultDescription}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (tx.mpesaReceiptNumber.isNotBlank()) {
                                    Text("M-Pesa Ref: ${tx.mpesaReceiptNumber}", style = MaterialTheme.typography.labelSmall, color = MpesaGreen)
                                }
                            }
                            Text("KES ${tx.amountKes}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onSwitchAccount,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("switch_account_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Switch Account or Sign Out")
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showEditDialog) {
        var ageText by rememberSaveable { mutableStateOf(user.age.toString()) }
        var weightText by rememberSaveable { mutableStateOf(user.weightKg.toString()) }
        var heightText by rememberSaveable { mutableStateOf(user.heightCm.toString()) }
        var occupation by rememberSaveable { mutableStateOf(user.occupation) }
        var notes by rememberSaveable { mutableStateOf(user.healthNotes) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Update Health Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { c -> c.isDigit() } },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text("Height (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = occupation,
                        onValueChange = { occupation = it },
                        label = { Text("Occupation") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Health Notes") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(
                            user.copy(
                                age = ageText.toIntOrNull() ?: user.age,
                                heightCm = heightText.toFloatOrNull() ?: user.heightCm,
                                weightKg = weightText.toFloatOrNull() ?: user.weightKg,
                                occupation = occupation.ifBlank { user.occupation },
                                healthNotes = notes
                            )
                        )
                        showEditDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }
}
