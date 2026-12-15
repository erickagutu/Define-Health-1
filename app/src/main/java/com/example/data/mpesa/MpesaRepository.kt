package com.example.data.mpesa

import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.example.data.local.MpesaTransactionDao
import com.example.data.local.MpesaTransactionEntity
import com.example.data.local.ProductEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

sealed interface MpesaPaymentStatus {
    data object Idle : MpesaPaymentStatus
    data class Validating(val normalizedPhone: String) : MpesaPaymentStatus
    data class StkPushSent(
        val normalizedPhone: String,
        val merchantRequestId: String,
        val checkoutRequestId: String,
        val customerMessage: String,
        val isSandboxSimulation: Boolean
    ) : MpesaPaymentStatus
    data class PollingStatus(
        val checkoutRequestId: String,
        val isSandboxSimulation: Boolean
    ) : MpesaPaymentStatus
    data class Completed(val transaction: MpesaTransactionEntity) : MpesaPaymentStatus
    data class Failed(
        val message: String,
        val transaction: MpesaTransactionEntity? = null
    ) : MpesaPaymentStatus
}

class MpesaRepository(
    private val transactionDao: MpesaTransactionDao
) {
    companion object {
        const val POCHI_RECIPIENT_DISPLAY = "0757642930"
        const val POCHI_RECIPIENT_MSISDN = "254757642930"
        const val PAYMENT_CHANNEL = "Pochi la Biashara"
    }

    private val api: MpesaDarajaApi by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        Retrofit.Builder()
            .baseUrl("https://sandbox.safaricom.co.ke/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(MpesaDarajaApi::class.java)
    }

    fun hasLiveDarajaCredentials(): Boolean {
        val key = BuildConfig.MPESA_CONSUMER_KEY
        val secret = BuildConfig.MPESA_CONSUMER_SECRET
        val passkey = BuildConfig.MPESA_PASSKEY
        return key.isNotBlank() &&
            secret.isNotBlank() &&
            passkey.isNotBlank() &&
            !key.startsWith("YOUR_") &&
            !secret.startsWith("YOUR_") &&
            !passkey.startsWith("YOUR_")
    }

    /**
     * Normalizes Kenyan mobile formats (07XXXXXXXX, 01XXXXXXXX, +254..., 254...)
     * into 12-digit MSISDN format 254XXXXXXXXX required by Safaricom Daraja STK Push.
     */
    fun normalizeKenyanPhone(rawPhone: String): String? {
        val digits = rawPhone.trim().replace(Regex("[\\s\\-+()]"), "")
        val normalized = when {
            digits.matches(Regex("^0[17]\\d{8}$")) -> "254${digits.substring(1)}"
            digits.matches(Regex("^254[17]\\d{8}$")) -> digits
            digits.matches(Regex("^[17]\\d{8}$")) -> "254$digits"
            else -> null
        }
        return normalized
    }

    fun executeStkPush(
        userId: Long,
        product: ProductEntity,
        quantity: Int,
        rawPhoneNumber: String,
        simulateOutcome: String = "SUCCESS" // SUCCESS | CANCELLED | INSUFFICIENT_FUNDS (used only in Sandbox Demo mode)
    ): Flow<MpesaPaymentStatus> = flow {
        val normalizedPhone = normalizeKenyanPhone(rawPhoneNumber)
        if (normalizedPhone == null) {
            emit(MpesaPaymentStatus.Failed("Enter a valid Kenyan M-Pesa number (e.g., 0712345678 or 254712345678)."))
            return@flow
        }

        val amountKes = (product.priceKes * quantity).coerceAtLeast(1)
        emit(MpesaPaymentStatus.Validating(normalizedPhone))

        val useLiveDaraja = hasLiveDarajaCredentials()
        if (useLiveDaraja) {
            try {
                val timestamp = SimpleDateFormat("yyyyMMddHHmmss", Locale.US).format(Date())
                val shortCode = BuildConfig.MPESA_SHORTCODE.ifBlank { POCHI_RECIPIENT_MSISDN }
                val passkey = BuildConfig.MPESA_PASSKEY
                val password = Base64.encodeToString(
                    "$shortCode$passkey$timestamp".toByteArray(),
                    Base64.NO_WRAP
                )
                val basicCredentials = Base64.encodeToString(
                    "${BuildConfig.MPESA_CONSUMER_KEY}:${BuildConfig.MPESA_CONSUMER_SECRET}".toByteArray(),
                    Base64.NO_WRAP
                )

                val tokenResp = api.getAccessToken("Basic $basicCredentials")
                val bearer = "Bearer ${tokenResp.accessToken}"

                val stkResp = api.initiateStkPush(
                    bearerAuth = bearer,
                    request = StkPushRequest(
                        businessShortCode = shortCode,
                        password = password,
                        timestamp = timestamp,
                        amount = amountKes,
                        partyA = normalizedPhone,
                        partyB = POCHI_RECIPIENT_MSISDN,
                        phoneNumber = normalizedPhone,
                        callBackUrl = "https://definehealth.app/mpesa/callback",
                        accountReference = "POCHI-$POCHI_RECIPIENT_DISPLAY",
                        transactionDesc = "Pochi $POCHI_RECIPIENT_DISPLAY"
                    )
                )

                if (stkResp.responseCode != "0") {
                    val failedTx = MpesaTransactionEntity(
                        userId = userId,
                        productId = product.id,
                        productName = product.name,
                        quantity = quantity,
                        amountKes = amountKes,
                        phoneNumber = normalizedPhone,
                        recipientNumber = POCHI_RECIPIENT_DISPLAY,
                        paymentChannel = PAYMENT_CHANNEL,
                        merchantRequestId = stkResp.merchantRequestId,
                        checkoutRequestId = stkResp.checkoutRequestId,
                        mpesaReceiptNumber = "",
                        resultCode = stkResp.responseCode,
                        resultDescription = stkResp.responseDescription.ifBlank { "STK Push rejected" },
                        status = "FAILED",
                        isSandboxSimulation = false
                    )
                    transactionDao.insertTransaction(failedTx)
                    emit(MpesaPaymentStatus.Failed(failedTx.resultDescription, failedTx))
                    return@flow
                }

                emit(
                    MpesaPaymentStatus.StkPushSent(
                        normalizedPhone = normalizedPhone,
                        merchantRequestId = stkResp.merchantRequestId,
                        checkoutRequestId = stkResp.checkoutRequestId,
                        customerMessage = stkResp.customerMessage.ifBlank {
                            "STK prompt sent to $normalizedPhone for $PAYMENT_CHANNEL ($POCHI_RECIPIENT_DISPLAY)."
                        },
                        isSandboxSimulation = false
                    )
                )

                delay(3500)
                emit(MpesaPaymentStatus.PollingStatus(stkResp.checkoutRequestId, isSandboxSimulation = false))

                var finalResultCode = "1032"
                var finalDesc = "Waiting for customer M-Pesa PIN confirmation timed out."
                repeat(4) { attempt ->
                    delay(2500)
                    val queryResp = api.queryStkStatus(
                        bearerAuth = bearer,
                        request = StkQueryRequest(
                            businessShortCode = shortCode,
                            password = password,
                            timestamp = timestamp,
                            checkoutRequestId = stkResp.checkoutRequestId
                        )
                    )
                    if (queryResp.resultCode.isNotBlank()) {
                        finalResultCode = queryResp.resultCode
                        finalDesc = queryResp.resultDesc
                        if (finalResultCode == "0" || attempt == 3) {
                            return@repeat
                        }
                    }
                }

                val isSuccess = finalResultCode == "0"
                val tx = MpesaTransactionEntity(
                    userId = userId,
                    productId = product.id,
                    productName = product.name,
                    quantity = quantity,
                    amountKes = amountKes,
                    phoneNumber = normalizedPhone,
                    recipientNumber = POCHI_RECIPIENT_DISPLAY,
                    paymentChannel = PAYMENT_CHANNEL,
                    merchantRequestId = stkResp.merchantRequestId,
                    checkoutRequestId = stkResp.checkoutRequestId,
                    mpesaReceiptNumber = if (isSuccess) "MP${UUID.randomUUID().toString().take(8).uppercase()}" else "",
                    resultCode = finalResultCode,
                    resultDescription = finalDesc,
                    status = if (isSuccess) "SUCCESS" else "FAILED",
                    isSandboxSimulation = false
                )
                val savedId = transactionDao.insertTransaction(tx)
                val savedTx = tx.copy(id = savedId)
                if (isSuccess) {
                    emit(MpesaPaymentStatus.Completed(savedTx))
                } else {
                    emit(MpesaPaymentStatus.Failed(finalDesc, savedTx))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MpesaRepository", "Live Daraja STK push failed", e)
                emit(MpesaPaymentStatus.Failed("M-Pesa gateway error: ${e.localizedMessage ?: "Network failure"}"))
            }
        } else {
            // Transparent Daraja Sandbox Simulation Mode when API secrets are not set
            delay(650)
            val merchantReqId = "29115-${(100000..999999).random()}-1"
            val checkoutReqId = "ws_CO_${SimpleDateFormat("ddMMyyyyHHmmss", Locale.US).format(Date())}${(1000..9999).random()}"

            emit(
                MpesaPaymentStatus.StkPushSent(
                    normalizedPhone = normalizedPhone,
                    merchantRequestId = merchantReqId,
                    checkoutRequestId = checkoutReqId,
                    customerMessage = "STK Push prompt sent to $normalizedPhone. Enter M-Pesa PIN to pay KES $amountKes via $PAYMENT_CHANNEL to $POCHI_RECIPIENT_DISPLAY.",
                    isSandboxSimulation = true
                )
            )

            delay(1400)
            emit(MpesaPaymentStatus.PollingStatus(checkoutReqId, isSandboxSimulation = true))
            delay(1200)

            val (resultCode, resultDesc, status, receipt) = when (simulateOutcome) {
                "CANCELLED" -> listOf(
                    "1032",
                    "Request cancelled by user on handset.",
                    "CANCELLED",
                    ""
                )
                "INSUFFICIENT_FUNDS" -> listOf(
                    "1",
                    "The balance is insufficient for the transaction.",
                    "FAILED",
                    ""
                )
                else -> listOf(
                    "0",
                    "Paid KES $amountKes via $PAYMENT_CHANNEL to $POCHI_RECIPIENT_DISPLAY.",
                    "SUCCESS",
                    "QK${(10..99).random()}${UUID.randomUUID().toString().take(6).uppercase()}"
                )
            }

            val tx = MpesaTransactionEntity(
                userId = userId,
                productId = product.id,
                productName = product.name,
                quantity = quantity,
                amountKes = amountKes,
                phoneNumber = normalizedPhone,
                recipientNumber = POCHI_RECIPIENT_DISPLAY,
                paymentChannel = PAYMENT_CHANNEL,
                merchantRequestId = merchantReqId,
                checkoutRequestId = checkoutReqId,
                mpesaReceiptNumber = receipt,
                resultCode = resultCode,
                resultDescription = resultDesc,
                status = status,
                isSandboxSimulation = true
            )
            val savedId = transactionDao.insertTransaction(tx)
            val savedTx = tx.copy(id = savedId)
            if (status == "SUCCESS") {
                emit(MpesaPaymentStatus.Completed(savedTx))
            } else {
                emit(MpesaPaymentStatus.Failed(resultDesc, savedTx))
            }
        }
    }
}
