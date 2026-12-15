package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.notifications.NotificationHelper
import com.example.ui.components.formatTimestamp
import com.example.ui.viewmodel.DefineHealthUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyCheckInScreen(
    state: DefineHealthUiState,
    onSubmitCheckIn: (
        energyLevel: Int,
        mood: String,
        stressLevel: Int,
        sleepHours: Float,
        waterGlasses: Int,
        physicalSymptoms: String,
        mentalNote: String
    ) -> Unit,
    onToggleDailyReminder: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit
) {
    val context = LocalContext.current
    var energyLevel by rememberSaveable { mutableIntStateOf(4) }
    var selectedMood by rememberSaveable { mutableStateOf("Calm") }
    var stressLevel by rememberSaveable { mutableIntStateOf(2) }
    var sleepHours by rememberSaveable { mutableFloatStateOf(7.5f) }
    var waterGlasses by rememberSaveable { mutableIntStateOf(6) }
    var physicalSymptoms by rememberSaveable { mutableStateOf("") }
    var mentalNote by rememberSaveable { mutableStateOf("") }

    var hasNotifPermission by rememberSaveable {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasNotifPermission = granted
            if (granted) {
                onSendTestNotification()
            }
        }
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.img_daily_checkin),
                            contentDescription = "Morning daily wellness check-in illustration",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(MaterialTheme.shapes.large),
                            contentScale = ContentScale.Crop
                        )
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Daily Physical & Mental Check-In", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                "Your responses update your live health profile and tailor your tips and product recommendations.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Daily Notification Controls
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Daily Check-In Reminders",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    "Daily prompt at 09:00: \"How are you feeling today?\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Switch(
                                checked = state.session.dailyReminderEnabled,
                                onCheckedChange = { enabled ->
                                    if (enabled && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    onToggleDailyReminder(enabled)
                                },
                                modifier = Modifier.testTag("toggle_daily_reminder")
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onSendTestNotification()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("send_test_checkin_notif_button")
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Preview Daily Check-In Notification Now")
                        }
                    }
                }
            }

            // Check-In Form
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("1. How are you feeling today?", style = MaterialTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Calm", "Happy", "Focused", "Tired", "Stressed", "Anxious").forEach { mood ->
                                FilterChip(
                                    selected = selectedMood == mood,
                                    onClick = { selectedMood = mood },
                                    label = { Text(mood) },
                                    modifier = Modifier.testTag("mood_chip_${mood.lowercase()}")
                                )
                            }
                        }

                        Text("2. Do you feel energetic today? ($energyLevel / 5)", style = MaterialTheme.typography.titleMedium)
                        Slider(
                            value = energyLevel.toFloat(),
                            onValueChange = { energyLevel = it.roundToInt().coerceIn(1, 5) },
                            valueRange = 1f..5f,
                            steps = 3,
                            modifier = Modifier.testTag("energy_slider")
                        )

                        Text("3. Mental Stress Level ($stressLevel / 5)", style = MaterialTheme.typography.titleMedium)
                        Slider(
                            value = stressLevel.toFloat(),
                            onValueChange = { stressLevel = it.roundToInt().coerceIn(1, 5) },
                            valueRange = 1f..5f,
                            steps = 3,
                            modifier = Modifier.testTag("stress_slider")
                        )

                        Text("4. Sleep Duration (${"%.1f".format(sleepHours)} hours)", style = MaterialTheme.typography.titleMedium)
                        Slider(
                            value = sleepHours,
                            onValueChange = { sleepHours = (it * 2f).roundToInt() / 2f },
                            valueRange = 3f..11f,
                            steps = 15,
                            modifier = Modifier.testTag("sleep_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("5. Water Intake (glasses)", style = MaterialTheme.typography.titleMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (waterGlasses > 0) waterGlasses-- },
                                    modifier = Modifier.testTag("water_minus_button")
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Decrease water glasses")
                                }
                                Text("$waterGlasses", style = MaterialTheme.typography.titleMedium)
                                IconButton(
                                    onClick = { if (waterGlasses < 20) waterGlasses++ },
                                    modifier = Modifier.testTag("water_plus_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Increase water glasses")
                                }
                            }
                        }

                        OutlinedTextField(
                            value = physicalSymptoms,
                            onValueChange = { physicalSymptoms = it },
                            label = { Text("Physical symptoms or soreness (optional)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_physical_symptoms")
                        )

                        OutlinedTextField(
                            value = mentalNote,
                            onValueChange = { mentalNote = it },
                            label = { Text("Mental reflection or gratitude note (optional)") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_mental_note")
                        )

                        Button(
                            onClick = {
                                onSubmitCheckIn(
                                    energyLevel,
                                    selectedMood,
                                    stressLevel,
                                    sleepHours,
                                    waterGlasses,
                                    physicalSymptoms,
                                    mentalNote
                                )
                                physicalSymptoms = ""
                                mentalNote = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("submit_checkin_button")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Save Daily Check-In")
                        }
                    }
                }
            }

            // Recent Check-In History
            item {
                Text("Logged Check-In History (${state.userCheckIns.size})", style = MaterialTheme.typography.titleLarge)
            }

            items(state.userCheckIns, key = { "checkin_${it.id}" }) { item ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${item.mood} • Energy ${item.energyLevel}/5",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                formatTimestamp(item.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "Physical ${item.physicalScore}% • Mental ${item.mentalScore}% • Sleep ${item.sleepHours}h • Water ${item.waterGlasses} gl",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (item.physicalSymptoms.isNotBlank()) {
                            Text("Symptoms: ${item.physicalSymptoms}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (item.mentalNote.isNotBlank()) {
                            Text("Note: ${item.mentalNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
