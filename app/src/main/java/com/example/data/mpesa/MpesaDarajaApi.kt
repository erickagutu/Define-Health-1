package com.example.data.mpesa

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class MpesaAccessTokenResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "expires_in") val expiresIn: String
)

@JsonClass(generateAdapter = true)
data class StkPushRequest(
    @Json(name = "BusinessShortCode") val businessShortCode: String,
    @Json(name = "Password") val password: String,
    @Json(name = "Timestamp") val timestamp: String,
    @Json(name = "TransactionType") val transactionType: String = "CustomerPayBillOnline",
    @Json(name = "Amount") val amount: Int,
    @Json(name = "PartyA") val partyA: String,
    @Json(name = "PartyB") val partyB: String,
    @Json(name = "PhoneNumber") val phoneNumber: String,
    @Json(name = "CallBackURL") val callBackUrl: String,
    @Json(name = "AccountReference") val accountReference: String,
    @Json(name = "TransactionDesc") val transactionDesc: String
)

@JsonClass(generateAdapter = true)
data class StkPushResponse(
    @Json(name = "MerchantRequestID") val merchantRequestId: String = "",
    @Json(name = "CheckoutRequestID") val checkoutRequestId: String = "",
    @Json(name = "ResponseCode") val responseCode: String = "",
    @Json(name = "ResponseDescription") val responseDescription: String = "",
    @Json(name = "CustomerMessage") val customerMessage: String = ""
)

@JsonClass(generateAdapter = true)
data class StkQueryRequest(
    @Json(name = "BusinessShortCode") val businessShortCode: String,
    @Json(name = "Password") val password: String,
    @Json(name = "Timestamp") val timestamp: String,
    @Json(name = "CheckoutRequestID") val checkoutRequestId: String
)

@JsonClass(generateAdapter = true)
data class StkQueryResponse(
    @Json(name = "ResponseCode") val responseCode: String = "",
    @Json(name = "ResponseDescription") val responseDescription: String = "",
    @Json(name = "MerchantRequestID") val merchantRequestId: String = "",
    @Json(name = "CheckoutRequestID") val checkoutRequestId: String = "",
    @Json(name = "ResultCode") val resultCode: String = "",
    @Json(name = "ResultDesc") val resultDesc: String = ""
)

interface MpesaDarajaApi {
    @GET("oauth/v1/generate")
    suspend fun getAccessToken(
        @Header("Authorization") basicAuth: String,
        @Query("grant_type") grantType: String = "client_credentials"
    ): MpesaAccessTokenResponse

    @POST("mpesa/stkpush/v1/processrequest")
    suspend fun initiateStkPush(
        @Header("Authorization") bearerAuth: String,
        @Body request: StkPushRequest
    ): StkPushResponse

    @POST("mpesa/stkpushquery/v1/query")
    suspend fun queryStkStatus(
        @Header("Authorization") bearerAuth: String,
        @Body request: StkQueryRequest
    ): StkQueryResponse
}
