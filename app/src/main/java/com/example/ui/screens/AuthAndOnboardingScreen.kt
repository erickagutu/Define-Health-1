package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserProfileEntity
import kotlin.math.pow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthAndOnboardingScreen(
    existingMembers: List<UserProfileEntity>,
    snackbarHostState: androidx.compose.material3.SnackbarHostState = remember { androidx.compose.material3.SnackbarHostState() },
    onCreateAccount: (
        fullName: String,
        email: String,
        phoneNumber: String,
        age: Int,
        gender: String,
        heightCm: Float,
        weightKg: Float,
        occupation: String,
        activityLevel: String,
        wellnessFocus: String,
        sleepGoalHours: Float,
        waterGoalGlasses: Int,
        healthNotes: String
    ) -> Unit,
    onSignInMember: (UserProfileEntity) -> Unit,
    onOpenAdminPortal: () -> Unit
) {
    var mode by rememberSaveable { mutableStateOf(0) } // 0 = Create Account, 1 = Sign In

    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("0712345678") }
    var ageText by rememberSaveable { mutableStateOf("28") }
    var gender by rememberSaveable { mutableStateOf("Female") }
    var heightText by rememberSaveable { mutableStateOf("168") }
    var weightText by rememberSaveable { mutableStateOf("65") }
    var occupation by rememberSaveable { mutableStateOf("") }
    var activityLevel by rememberSaveable { mutableStateOf("Moderate") }
    var wellnessFocus by rememberSaveable { mutableStateOf("Physical Fitness") }
    var sleepGoalText by rememberSaveable { mutableStateOf("8") }
    var waterGoalText by rememberSaveable { mutableStateOf("8") }
    var healthNotes by rememberSaveable { mutableStateOf("") }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        snackbarHost = { androidx.compose.material3.SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero header card
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.img_wellness_hero),
                            contentDescription = "Define Health wellness landscape",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(145.dp)
                                .clip(MaterialTheme.shapes.large),
                            contentScale = ContentScale.Crop
                        )
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Holistic physical & mental health tracking with daily check-ins, curated wellness tips, and M-Pesa checkout.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Mode Switcher + Admin Portal CTA
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = mode == 0,
                        onClick = { mode = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("tab_create_account")
                    ) {
                        Text("Create Account")
                    }
                    SegmentedButton(
                        selected = mode == 1,
                        onClick = { mode = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("tab_sign_in")
                    ) {
                        Text("Sign In (${existingMembers.size})")
                    }
                }

                if (mode == 0) {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Create Your Health Profile", style = MaterialTheme.typography.headlineSmall)

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full Name") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_full_name")
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email (for health tips & updates)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_email")
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("M-Pesa Phone Number") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_phone")
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = ageText,
                                    onValueChange = { ageText = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Age") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("input_age")
                                )
                                OutlinedTextField(
                                    value = heightText,
                                    onValueChange = { heightText = it },
                                    label = { Text("Height (cm)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("input_height")
                                )
                                OutlinedTextField(
                                    value = weightText,
                                    onValueChange = { weightText = it },
                                    label = { Text("Weight (kg)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("input_weight")
                                )
                            }

                            // Live BMI indicator
                            val hVal = heightText.toFloatOrNull() ?: 0f
                            val wVal = weightText.toFloatOrNull() ?: 0f
                            if (hVal > 50f && wVal > 20f) {
                                val bmi = wVal / (hVal / 100f).pow(2)
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "Calculated BMI: ${"%.1f".format(bmi)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = occupation,
                                onValueChange = { occupation = it },
                                label = { Text("Occupation (e.g., Teacher, Nurse, Developer)") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_occupation")
                            )

                            Text("Gender", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Female", "Male", "Non-binary").forEach { option ->
                                    FilterChip(
                                        selected = gender == option,
                                        onClick = { gender = option },
                                        label = { Text(option) }
                                    )
                                }
                            }

                            Text("Activity Level", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Sedentary", "Moderate", "Active", "Very Active").forEach { option ->
                                    FilterChip(
                                        selected = activityLevel == option,
                                        onClick = { activityLevel = option },
                                        label = { Text(option) }
                                    )
                                }
                            }

                            Text("Primary Wellness Focus", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Physical Fitness", "Mental Calm", "Sleep & Recovery", "Nutrition").forEach { option ->
                                    FilterChip(
                                        selected = wellnessFocus == option,
                                        onClick = { wellnessFocus = option },
                                        label = { Text(option) }
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = sleepGoalText,
                                    onValueChange = { sleepGoalText = it },
                                    label = { Text("Sleep Goal (hrs)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = waterGoalText,
                                    onValueChange = { waterGoalText = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Water (glasses)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = healthNotes,
                                onValueChange = { healthNotes = it },
                                label = { Text("Health Goals or Allergies (optional)") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2
                            )

                            if (validationError != null) {
                                Text(
                                    text = validationError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Button(
                                onClick = {
                                    val age = ageText.toIntOrNull()
                                    val h = heightText.toFloatOrNull()
                                    val w = weightText.toFloatOrNull()
                                    when {
                                        fullName.isBlank() -> validationError = "Please enter your full name."
                                        !email.contains("@") -> validationError = "Please enter a valid email address."
                                        phone.isBlank() -> validationError = "Please enter your phone number."
                                        age == null || age !in 10..120 -> validationError = "Enter a valid age (10–120)."
                                        h == null || h !in 80f..250f -> validationError = "Enter height in cm (80–250)."
                                        w == null || w !in 25f..300f -> validationError = "Enter weight in kg (25–300)."
                                        occupation.isBlank() -> validationError = "Please enter your occupation."
                                        else -> {
                                            validationError = null
                                            onCreateAccount(
                                                fullName,
                                                email,
                                                phone,
                                                age,
                                                gender,
                                                h,
                                                w,
                                                occupation,
                                                activityLevel,
                                                wellnessFocus,
                                                sleepGoalText.toFloatOrNull() ?: 8f,
                                                waterGoalText.toIntOrNull() ?: 8,
                                                healthNotes
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("create_account_button")
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(8.dp))
                                Text("Create Account & Build Profile")
                            }
                        }
                    }
                } else {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Select Member Account", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                "Choose an existing profile to view their health dashboard, check-ins, and recommendations.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            existingMembers.forEach { member ->
                                Surface(
                                    onClick = { onSignInMember(member) },
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("member_signin_${member.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.VerifiedUser,
                                            contentDescription = "Member account",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(member.fullName, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "${member.email} • ${member.occupation}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            "Sign In",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Admin Dashboard Portal Button
                OutlinedButton(
                    onClick = onOpenAdminPortal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_admin_portal_button")
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Open Admin Dashboard")
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
