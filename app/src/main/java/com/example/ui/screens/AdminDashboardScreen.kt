package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.ui.components.BroadcastBannerCard
import com.example.ui.components.HealthProfileSummaryCard
import com.example.ui.components.HealthTipCard
import com.example.ui.components.formatTimestamp
import com.example.ui.viewmodel.DefineHealthUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    state: DefineHealthUiState,
    snackbarHostState: androidx.compose.material3.SnackbarHostState = androidx.compose.runtime.remember { androidx.compose.material3.SnackbarHostState() },
    onExitAdmin: () -> Unit,
    onSendBroadcast: (
        title: String,
        message: String,
        category: String,
        targetFocus: String,
        sendPush: Boolean,
        sendEmail: Boolean
    ) -> Unit,
    onAddHealthTip: (
        title: String,
        body: String,
        category: String,
        targetUserId: Long?,
        sendPush: Boolean,
        sendEmail: Boolean
    ) -> Unit,
    onAddProductRecommendation: (
        name: String,
        description: String,
        category: String,
        priceKes: Int,
        recommendedFor: String,
        sendPush: Boolean,
        sendEmail: Boolean
    ) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var inspectedUserId by rememberSaveable { mutableStateOf<Long?>(null) }

    val inspectedUser = state.allMembers.firstOrNull { it.id == inspectedUserId }

    Scaffold(
        snackbarHost = { androidx.compose.material3.SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.admin_dashboard_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = onExitAdmin,
                        modifier = Modifier.testTag("admin_exit_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit admin dashboard")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.widthIn(max = 640.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Users (${state.allMembers.size})") },
                    icon = { Icon(Icons.Filled.People, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_users")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Broadcasts") },
                    icon = { Icon(Icons.Filled.Campaign, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_broadcasts")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Tips & Store") },
                    icon = { Icon(Icons.Filled.Lightbulb, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_tips_products")
                )
            }

            Box(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
            ) {
                when (selectedTab) {
                    0 -> AdminUsersTab(
                        state = state,
                        onInspectUser = { inspectedUserId = it.id }
                    )
                    1 -> AdminBroadcastsTab(
                        state = state,
                        onSendBroadcast = onSendBroadcast
                    )
                    else -> AdminTipsAndProductsTab(
                        state = state,
                        onAddHealthTip = onAddHealthTip,
                        onAddProductRecommendation = onAddProductRecommendation
                    )
                }
            }
        }
    }

    if (inspectedUser != null) {
        AdminUserDetailSheet(
            user = inspectedUser,
            state = state,
            onSendDirectTip = { title, body, category, sendPush, sendEmail ->
                onAddHealthTip(title, body, category, inspectedUser.id, sendPush, sendEmail)
            },
            onDismiss = { inspectedUserId = null }
        )
    }
}

@Composable
private fun AdminUsersTab(
    state: DefineHealthUiState,
    onInspectUser: (UserProfileEntity) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredMembers = state.allMembers.filter {
        searchQuery.isBlank() ||
            it.fullName.contains(searchQuery, ignoreCase = true) ||
            it.email.contains(searchQuery, ignoreCase = true) ||
            it.occupation.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminKpiCard("Users", "${state.allMembers.size}", Modifier.weight(1f))
                AdminKpiCard("Check-Ins", "${state.allCheckIns.size}", Modifier.weight(1f))
                AdminKpiCard("M-Pesa Orders", "${state.allTransactions.size}", Modifier.weight(1f))
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search users by name, email, or occupation") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_user_search_input")
            )
        }

        items(filteredMembers, key = { "admin_user_${it.id}" }) { member ->
            val checkIns = state.allCheckIns.filter { it.userId == member.id }
            val latest = checkIns.firstOrNull()
            Card(
                onClick = { onInspectUser(member) },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.testTag("admin_user_card_${member.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(member.fullName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${member.email} • ${member.occupation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                "BMI ${"%.1f".format(member.bmi)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Text(
                        text = if (latest != null) {
                            "Latest Check-In: ${latest.mood} • Energy ${latest.energyLevel}/5 • Physical ${latest.physicalScore}% • Mental ${latest.mentalScore}%"
                        } else {
                            "Focus: ${member.wellnessFocus} • No check-ins logged yet"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Tap to view full health profile & send targeted tip",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminBroadcastsTab(
    state: DefineHealthUiState,
    onSendBroadcast: (
        title: String,
        message: String,
        category: String,
        targetFocus: String,
        sendPush: Boolean,
        sendEmail: Boolean
    ) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("GENERAL") }
    var targetFocus by rememberSaveable { mutableStateOf("All Users") }
    var sendPush by rememberSaveable { mutableStateOf(true) }
    var sendEmail by rememberSaveable { mutableStateOf(true) }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Create Broadcast Message", style = MaterialTheme.typography.titleLarge)

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Broadcast Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_broadcast_title_input")
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Announcement / Health Update Message") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_broadcast_message_input")
                    )

                    Text("Category", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("GENERAL", "PHYSICAL", "MENTAL", "URGENT").forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    Text("Audience Focus", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All Users", "Physical Fitness", "Mental Calm", "Sleep & Recovery").forEach { focus ->
                            FilterChip(
                                selected = targetFocus == focus,
                                onClick = { targetFocus = focus },
                                label = { Text(focus) }
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = sendPush, onCheckedChange = { sendPush = it })
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Push Notification", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.width(12.dp))
                        Checkbox(checked = sendEmail, onCheckedChange = { sendEmail = it })
                        Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Email Update", style = MaterialTheme.typography.bodyMedium)
                    }

                    if (errorMsg != null) {
                        Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }

                    Button(
                        onClick = {
                            if (title.isBlank() || message.isBlank()) {
                                errorMsg = "Enter both a broadcast title and message."
                            } else if (!sendPush && !sendEmail) {
                                errorMsg = "Select at least one delivery channel (Push or Email)."
                            } else {
                                errorMsg = null
                                onSendBroadcast(title, message, category, targetFocus, sendPush, sendEmail)
                                title = ""
                                message = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_send_broadcast_button")
                    ) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Send Broadcast")
                    }
                }
            }
        }

        item {
            Text("Sent Broadcasts (${state.broadcasts.size})", style = MaterialTheme.typography.titleMedium)
        }
        items(state.broadcasts, key = { "admin_bc_${it.id}" }) { broadcast ->
            BroadcastBannerCard(broadcast = broadcast)
        }

        item {
            Text("Push & Email Delivery Log", style = MaterialTheme.typography.titleMedium)
        }
        items(state.dispatchLogs.take(10), key = { "admin_log_${it.id}" }) { log ->
            Card(
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("[${log.channel}] ${log.subject}", style = MaterialTheme.typography.labelLarge)
                        Text(
                            "To: ${log.recipientEmail} • ${formatTimestamp(log.createdAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(log.status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminTipsAndProductsTab(
    state: DefineHealthUiState,
    onAddHealthTip: (
        title: String,
        body: String,
        category: String,
        targetUserId: Long?,
        sendPush: Boolean,
        sendEmail: Boolean
    ) -> Unit,
    onAddProductRecommendation: (
        name: String,
        description: String,
        category: String,
        priceKes: Int,
        recommendedFor: String,
        sendPush: Boolean,
        sendEmail: Boolean
    ) -> Unit
) {
    var subMode by rememberSaveable { mutableIntStateOf(0) } // 0 = Add Health Tip, 1 = Add Product Recommendation

    var tipTitle by rememberSaveable { mutableStateOf("") }
    var tipBody by rememberSaveable { mutableStateOf("") }
    var tipCategory by rememberSaveable { mutableStateOf("PHYSICAL") }
    var tipPush by rememberSaveable { mutableStateOf(true) }
    var tipEmail by rememberSaveable { mutableStateOf(true) }

    var prodName by rememberSaveable { mutableStateOf("") }
    var prodDesc by rememberSaveable { mutableStateOf("") }
    var prodCategory by rememberSaveable { mutableStateOf("Supplements") }
    var prodPriceText by rememberSaveable { mutableStateOf("") }
    var prodTarget by rememberSaveable { mutableStateOf("Low Energy & Fatigue") }
    var prodPush by rememberSaveable { mutableStateOf(true) }
    var prodEmail by rememberSaveable { mutableStateOf(true) }

    var formError by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = subMode == 0,
                    onClick = { subMode = 0; formError = null },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("admin_mode_add_tip")
                ) {
                    Text("Add Health Tip")
                }
                SegmentedButton(
                    selected = subMode == 1,
                    onClick = { subMode = 1; formError = null },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("admin_mode_add_product")
                ) {
                    Text("Add Product Pick")
                }
            }
        }

        if (subMode == 0) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Publish New Health Tip", style = MaterialTheme.typography.titleLarge)

                        OutlinedTextField(
                            value = tipTitle,
                            onValueChange = { tipTitle = it },
                            label = { Text("Tip Title") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_tip_title_input")
                        )
                        OutlinedTextField(
                            value = tipBody,
                            onValueChange = { tipBody = it },
                            label = { Text("Actionable Health Guidance") },
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_tip_body_input")
                        )

                        Text("Wellness Category", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("PHYSICAL", "MENTAL", "NUTRITION", "SLEEP").forEach { cat ->
                                FilterChip(
                                    selected = tipCategory == cat,
                                    onClick = { tipCategory = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = tipPush, onCheckedChange = { tipPush = it })
                            Text("Push Notification", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.width(12.dp))
                            Checkbox(checked = tipEmail, onCheckedChange = { tipEmail = it })
                            Text("Email Update", style = MaterialTheme.typography.bodyMedium)
                        }

                        if (formError != null) {
                            Text(formError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }

                        Button(
                            onClick = {
                                if (tipTitle.isBlank() || tipBody.isBlank()) {
                                    formError = "Please enter both tip title and details."
                                } else {
                                    formError = null
                                    onAddHealthTip(tipTitle, tipBody, tipCategory, null, tipPush, tipEmail)
                                    tipTitle = ""
                                    tipBody = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("admin_publish_tip_button")
                        ) {
                            Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Publish Health Tip")
                        }
                    }
                }
            }

            item {
                Text("Published Tips (${state.tips.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(state.tips.take(6), key = { "admin_tip_${it.id}" }) { tip ->
                HealthTipCard(tip = tip)
            }
        } else {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Add Product Recommendation", style = MaterialTheme.typography.titleLarge)

                        OutlinedTextField(
                            value = prodName,
                            onValueChange = { prodName = it },
                            label = { Text("Product Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_product_name_input")
                        )
                        OutlinedTextField(
                            value = prodDesc,
                            onValueChange = { prodDesc = it },
                            label = { Text("Health Benefits & Description") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_product_desc_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = prodPriceText,
                                onValueChange = { prodPriceText = it.filter { c -> c.isDigit() } },
                                label = { Text("Price (KES)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_product_price_input")
                            )
                            OutlinedTextField(
                                value = prodTarget,
                                onValueChange = { prodTarget = it },
                                label = { Text("Recommended For") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1.4f)
                                    .testTag("admin_product_target_input")
                            )
                        }

                        Text("Category", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Supplements", "Mental Calm", "Hydration", "Sleep & Recovery", "Fitness").forEach { cat ->
                                FilterChip(
                                    selected = prodCategory == cat,
                                    onClick = { prodCategory = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = prodPush, onCheckedChange = { prodPush = it })
                            Text("Push Notification", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.width(12.dp))
                            Checkbox(checked = prodEmail, onCheckedChange = { prodEmail = it })
                            Text("Email Update", style = MaterialTheme.typography.bodyMedium)
                        }

                        if (formError != null) {
                            Text(formError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }

                        Button(
                            onClick = {
                                val price = prodPriceText.toIntOrNull()
                                if (prodName.isBlank() || prodDesc.isBlank() || price == null || price <= 0) {
                                    formError = "Enter product name, description, and a valid price in KES."
                                } else {
                                    formError = null
                                    onAddProductRecommendation(
                                        prodName,
                                        prodDesc,
                                        prodCategory,
                                        price,
                                        prodTarget.ifBlank { "General Wellness" },
                                        prodPush,
                                        prodEmail
                                    )
                                    prodName = ""
                                    prodDesc = ""
                                    prodPriceText = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("admin_publish_product_button")
                        ) {
                            Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Add & Notify Members")
                        }
                    }
                }
            }

            item {
                Text("Catalog Products (${state.products.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(state.products, key = { "admin_prod_${it.id}" }) { product ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(product.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${product.category} • For: ${product.recommendedFor}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("KES ${product.priceKes}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminUserDetailSheet(
    user: UserProfileEntity,
    state: DefineHealthUiState,
    onSendDirectTip: (title: String, body: String, category: String, sendPush: Boolean, sendEmail: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val userCheckIns = state.allCheckIns.filter { it.userId == user.id }
    var directTipTitle by rememberSaveable(user.id) { mutableStateOf("") }
    var directTipBody by rememberSaveable(user.id) { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Member Health Profile", style = MaterialTheme.typography.headlineSmall)
            HealthProfileSummaryCard(profile = user, checkIns = userCheckIns)

            Text("Recent Check-In Logs (${userCheckIns.size})", style = MaterialTheme.typography.titleMedium)
            if (userCheckIns.isEmpty()) {
                Text(
                    "No daily check-ins submitted yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                userCheckIns.take(4).forEach { ci ->
                    Card(
                        shape = MaterialTheme.shapes.small,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${ci.mood} • Energy ${ci.energyLevel}/5 • Sleep ${ci.sleepHours}h", style = MaterialTheme.typography.labelLarge)
                            Text("Physical ${ci.physicalScore}% • Mental ${ci.mentalScore}% • ${formatTimestamp(ci.createdAt)}", style = MaterialTheme.typography.bodySmall)
                            if (ci.mentalNote.isNotBlank()) {
                                Text("Note: ${ci.mentalNote}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            HorizontalDivider()
            Text("Send Targeted Tip to ${user.fullName.substringBefore(" ")}", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = directTipTitle,
                onValueChange = { directTipTitle = it },
                label = { Text("Tip Subject") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = directTipBody,
                onValueChange = { directTipBody = it },
                label = { Text("Personalized Suggestion") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (directTipTitle.isNotBlank() && directTipBody.isNotBlank()) {
                        onSendDirectTip(directTipTitle, directTipBody, "MENTAL", true, true)
                        directTipTitle = ""
                        directTipBody = ""
                        onDismiss()
                    }
                },
                enabled = directTipTitle.isNotBlank() && directTipBody.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("Send via Push & Email")
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
