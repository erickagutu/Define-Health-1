package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ProductEntity
import com.example.data.mpesa.MpesaPaymentStatus
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.MpesaGreen
import com.example.ui.viewmodel.DefineHealthUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WellnessStoreScreen(
    state: DefineHealthUiState,
    onBuyProduct: (ProductEntity) -> Unit
) {
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    val categories = listOf("All") + state.products.map { it.category }.distinct()
    val filteredProducts = if (selectedCategory == "All") {
        state.products
    } else {
        state.products.filter { it.category == selectedCategory }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Recommended Products", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Curated supplements and wellness gear matched to your health profile. Instant checkout with M-Pesa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SampleAiNoticeBanner()
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) }
                        )
                    }
                }
            }

            items(filteredProducts, key = { "store_product_${it.id}" }) { product ->
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_wellness_product),
                                contentDescription = product.name,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(MaterialTheme.shapes.medium),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(product.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    product.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    "KES ${product.priceKes}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        Text(
                            product.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AssistChip(
                                onClick = {},
                                label = { Text("For: ${product.recommendedFor}", style = MaterialTheme.typography.labelSmall) }
                            )
                            Button(
                                onClick = { onBuyProduct(product) },
                                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("store_buy_button_${product.id}")
                            ) {
                                Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Pay with M-Pesa")
                            }
                        }
                    }
                }
            }

            if (state.userTransactions.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("Recent M-Pesa Transactions", style = MaterialTheme.typography.titleLarge)
                }
                items(state.userTransactions.take(5), key = { "store_tx_${it.id}" }) { tx ->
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
                                Text("${tx.productName} (x${tx.quantity})", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${tx.paymentChannel} (${tx.recipientNumber}) • From ${tx.phoneNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    formatTimestamp(tx.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (tx.mpesaReceiptNumber.isNotBlank()) {
                                    Text(
                                        "Receipt: ${tx.mpesaReceiptNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MpesaGreen
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("KES ${tx.amountKes}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    tx.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (tx.status == "SUCCESS") MpesaGreen else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MpesaCheckoutSheet(
    product: ProductEntity,
    defaultPhone: String,
    hasLiveDarajaConfig: Boolean,
    mpesaStatus: MpesaPaymentStatus,
    onPayNow: (quantity: Int, phoneNumber: String, simulateOutcome: String) -> Unit,
    onResetStatus: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var phoneNumber by rememberSaveable(product.id) { mutableStateOf(defaultPhone) }
    var quantity by rememberSaveable(product.id) { mutableIntStateOf(1) }
    var simulatedOutcome by rememberSaveable(product.id) { mutableStateOf("SUCCESS") }

    val totalAmount = product.priceKes * quantity
    val isInProgress = mpesaStatus is MpesaPaymentStatus.Validating ||
        mpesaStatus is MpesaPaymentStatus.StkPushSent ||
        mpesaStatus is MpesaPaymentStatus.PollingStatus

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MpesaGreen
                ) {
                    Icon(
                        Icons.Filled.Payment,
                        contentDescription = "M-Pesa checkout",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Column {
                    Text("M-Pesa • Pochi la Biashara", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        if (hasLiveDarajaConfig) "Connected to Safaricom Daraja API"
                        else "Daraja Sandbox Simulation Mode (configure Secrets for live API)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Pochi la Biashara Recipient Card
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        "Pay To: Pochi la Biashara • 0757642930",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        "Enter your M-Pesa phone number below and tap Pay Now to receive the STK prompt, or pay directly via M-Pesa > Pochi la Biashara > 0757642930.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Order summary card
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(product.name, style = MaterialTheme.typography.titleMedium)
                    Text("KES ${product.priceKes} each", style = MaterialTheme.typography.bodySmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (quantity > 1 && !isInProgress) quantity-- },
                                modifier = Modifier.testTag("mpesa_qty_minus")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity")
                            }
                            Text("Qty: $quantity", style = MaterialTheme.typography.titleSmall)
                            IconButton(
                                onClick = { if (quantity < 10 && !isInProgress) quantity++ },
                                modifier = Modifier.testTag("mpesa_qty_plus")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
                            }
                        }
                        Text(
                            "Total: KES $totalAmount",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Your M-Pesa Phone Number") },
                placeholder = { Text(stringResource(R.string.mpesa_phone_hint)) },
                leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null) },
                singleLine = true,
                enabled = !isInProgress,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mpesa_phone_input")
            )

            if (!hasLiveDarajaConfig && mpesaStatus is MpesaPaymentStatus.Idle) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Sandbox Response Test Option:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "SUCCESS" to "Confirm PIN (Success)",
                            "CANCELLED" to "User Cancelled (1032)",
                            "INSUFFICIENT_FUNDS" to "Insufficient Funds (1)"
                        ).forEach { (code, label) ->
                            FilterChip(
                                selected = simulatedOutcome == code,
                                onClick = { simulatedOutcome = code },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }

            // STK Push Progress & Transaction Status Response
            when (mpesaStatus) {
                MpesaPaymentStatus.Idle -> {
                    Button(
                        onClick = { onPayNow(quantity, phoneNumber, simulatedOutcome) },
                        colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("mpesa_pay_now_button")
                    ) {
                        Text("${stringResource(R.string.mpesa_pay_now)} • KES $totalAmount")
                    }
                }

                is MpesaPaymentStatus.Validating -> {
                    StatusProgressCard(
                        title = "Validating M-Pesa Number",
                        subtitle = "Formatting ${mpesaStatus.normalizedPhone} and requesting Safaricom Daraja OAuth token..."
                    )
                }

                is MpesaPaymentStatus.StkPushSent -> {
                    StatusProgressCard(
                        title = "STK Push Sent to Handset",
                        subtitle = "${mpesaStatus.customerMessage}\nCheckoutRequestID: ${mpesaStatus.checkoutRequestId}"
                    )
                }

                is MpesaPaymentStatus.PollingStatus -> {
                    StatusProgressCard(
                        title = "Awaiting PIN & Querying Status",
                        subtitle = "Checking Safaricom STK Push status for ${mpesaStatus.checkoutRequestId}..."
                    )
                }

                is MpesaPaymentStatus.Completed -> {
                    val tx = mpesaStatus.transaction
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Payment successful", tint = MpesaGreen)
                                Text("M-Pesa Payment Confirmed", style = MaterialTheme.typography.titleMedium)
                            }
                            HorizontalDivider()
                            Text("Receipt Number: ${tx.mpesaReceiptNumber}", style = MaterialTheme.typography.titleSmall)
                            Text("Paid Via: ${tx.paymentChannel} (${tx.recipientNumber})", style = MaterialTheme.typography.bodySmall)
                            Text("Amount Paid: KES ${tx.amountKes}", style = MaterialTheme.typography.bodySmall)
                            Text("Payer Phone: ${tx.phoneNumber}", style = MaterialTheme.typography.bodySmall)
                            Text("ResultCode: ${tx.resultCode} — ${tx.resultDescription}", style = MaterialTheme.typography.bodySmall)
                            Text("CheckoutRequestID: ${tx.checkoutRequestId}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("mpesa_done_button")
                    ) {
                        Text("Done")
                    }
                }

                is MpesaPaymentStatus.Failed -> {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Error, contentDescription = "Payment failed", tint = MaterialTheme.colorScheme.error)
                                Text("Transaction Not Completed", style = MaterialTheme.typography.titleMedium)
                            }
                            Text(mpesaStatus.message, style = MaterialTheme.typography.bodySmall)
                            mpesaStatus.transaction?.let { tx ->
                                Text("Status: ${tx.status} (Code ${tx.resultCode})", style = MaterialTheme.typography.labelSmall)
                                Text("CheckoutRequestID: ${tx.checkoutRequestId}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Close")
                        }
                        Button(
                            onClick = onResetStatus,
                            colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("mpesa_retry_button")
                        ) {
                            Text("Try Again")
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatusProgressCard(title: String, subtitle: String) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
