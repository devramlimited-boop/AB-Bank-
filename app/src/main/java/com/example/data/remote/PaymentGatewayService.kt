package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

// ------------------------------------------------------------------
// bKash Tokenized Checkout API Models & Retrofit Service
// ------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class BkashTokenRequest(
    val app_key: String,
    val app_secret: String
)

@JsonClass(generateAdapter = true)
data class BkashTokenResponse(
    val id_token: String? = null,
    val token_type: String? = null,
    val expires_in: Long? = null,
    val statusCode: String? = null,
    val statusMessage: String? = null
)

@JsonClass(generateAdapter = true)
data class BkashCreatePaymentRequest(
    val mode: String = "0011",
    val payerReference: String,
    val callbackURL: String,
    val amount: String,
    val currency: String = "BDT",
    val intent: String = "sale",
    val merchantInvoiceNumber: String
)

@JsonClass(generateAdapter = true)
data class BkashCreatePaymentResponse(
    val paymentID: String? = null,
    val bkashURL: String? = null,
    val transactionStatus: String? = null,
    val statusCode: String? = null,
    val statusMessage: String? = null
)

@JsonClass(generateAdapter = true)
data class BkashExecuteRequest(val paymentID: String)

@JsonClass(generateAdapter = true)
data class BkashExecuteResponse(
    val paymentID: String? = null,
    val trxID: String? = null,
    val transactionStatus: String? = null,
    val amount: String? = null,
    val statusCode: String? = null,
    val statusMessage: String? = null
)

interface BkashApiService {
    @POST("tokenized/checkout/token/grant")
    suspend fun grantToken(
        @Header("username") username: String,
        @Header("password") password: String,
        @Body body: BkashTokenRequest
    ): Response<BkashTokenResponse>

    @POST("tokenized/checkout/create")
    suspend fun createPayment(
        @Header("Authorization") idToken: String,
        @Header("X-App-Key") appKey: String,
        @Body body: BkashCreatePaymentRequest
    ): Response<BkashCreatePaymentResponse>

    @POST("tokenized/checkout/execute")
    suspend fun executePayment(
        @Header("Authorization") idToken: String,
        @Header("X-App-Key") appKey: String,
        @Body body: BkashExecuteRequest
    ): Response<BkashExecuteResponse>

    @POST("tokenized/checkout/payment/status")
    suspend fun queryPaymentStatus(
        @Header("Authorization") idToken: String,
        @Header("X-App-Key") appKey: String,
        @Body body: BkashExecuteRequest
    ): Response<BkashExecuteResponse>
}

// ------------------------------------------------------------------
// Nagad Payment Gateway API Models & Retrofit Service
// ------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class NagadInitRequest(
    val accountNumber: String,
    val dateTime: String,
    val sensitiveData: String,
    val signature: String
)

@JsonClass(generateAdapter = true)
data class NagadInitResponse(
    val sensitiveData: String? = null,
    val signature: String? = null,
    val paymentReferenceId: String? = null,
    val reason: String? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class NagadVerifyResponse(
    val merchantId: String? = null,
    val orderId: String? = null,
    val paymentRefId: String? = null,
    val amount: String? = null,
    val status: String? = null,
    val issuerPaymentRefNo: String? = null,
    val message: String? = null
)

interface NagadApiService {
    @POST("check-out/initialize/{merchantId}/{orderId}")
    suspend fun initializePayment(
        @Path("merchantId") merchantId: String,
        @Path("orderId") orderId: String,
        @Body request: NagadInitRequest
    ): Response<NagadInitResponse>

    @GET("verify/payment/{paymentRefId}")
    suspend fun verifyPayment(
        @Path("paymentRefId") paymentRefId: String
    ): Response<NagadVerifyResponse>
}

// ------------------------------------------------------------------
// Secure Backend Proxy Service (recommended for production secrets)
// ------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class ProxyInitiateRequest(
    val gateway: String,
    val loanId: String,
    val amount: Long,
    val payerPhone: String,
    val invoiceNumber: String,
    val mode: String
)

@JsonClass(generateAdapter = true)
data class ProxyInitiateResponse(
    val success: Boolean = false,
    val paymentId: String? = null,
    val checkoutUrl: String? = null,
    val trxId: String? = null,
    val message: String? = null
)

interface PaymentProxyApiService {
    @POST("payments/initiate")
    suspend fun initiatePayment(
        @Header("Authorization") bearerIdToken: String,
        @Body body: ProxyInitiateRequest
    ): Response<ProxyInitiateResponse>

    @GET("payments/verify/{gateway}/{paymentId}")
    suspend fun verifyPayment(
        @Header("Authorization") bearerIdToken: String,
        @Path("gateway") gateway: String,
        @Path("paymentId") paymentId: String
    ): Response<ProxyInitiateResponse>
}

sealed interface GatewayInitResult {
    data class RedirectRequired(
        val gatewayPaymentId: String,
        val checkoutUrl: String,
        val mode: String
    ) : GatewayInitResult

    data class NotConfigured(
        val reason: String
    ) : GatewayInitResult

    data class Failed(
        val message: String
    ) : GatewayInitResult
}

/**
 * Real Retrofit-backed bKash & Nagad gateway orchestrator.
 * - Prefers Admin-configured or Secrets HTTPS backend proxy URL so merchant secrets stay server-side.
 * - Supports direct bKash Tokenized Checkout API when credentials are provided via AI Studio Secrets.
 * - Never fabricates fake success responses; falls back cleanly to NotConfigured so UI directs the user
 *   to Direct Merchant TrxID submission.
 */
class PaymentGatewayService {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                // Keep BASIC so auth headers / secrets / tokens are never logged
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .build()

    private fun isConfiguredSecret(value: String): Boolean =
        value.isNotBlank() && !value.startsWith("YOUR_")

    private fun normalizeHttpsBaseUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || !trimmed.startsWith("https://")) return null
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    fun isBkashApiConfigured(proxyBaseUrl: String): Boolean {
        if (normalizeHttpsBaseUrl(proxyBaseUrl) != null) return true
        if (normalizeHttpsBaseUrl(BuildConfig.PAYMENT_BACKEND_PROXY_URL) != null) return true
        return isConfiguredSecret(BuildConfig.BKASH_APP_KEY) &&
            isConfiguredSecret(BuildConfig.BKASH_APP_SECRET) &&
            isConfiguredSecret(BuildConfig.BKASH_USERNAME) &&
            isConfiguredSecret(BuildConfig.BKASH_PASSWORD)
    }

    fun isNagadApiConfigured(proxyBaseUrl: String): Boolean {
        if (normalizeHttpsBaseUrl(proxyBaseUrl) != null) return true
        if (normalizeHttpsBaseUrl(BuildConfig.PAYMENT_BACKEND_PROXY_URL) != null) return true
        return isConfiguredSecret(BuildConfig.NAGAD_MERCHANT_ID) &&
            isConfiguredSecret(BuildConfig.NAGAD_BASE_URL)
    }

    suspend fun initiateBkashPayment(
        loanId: String,
        amount: Long,
        payerPhone: String,
        invoiceNumber: String,
        firebaseIdToken: String?,
        adminProxyBaseUrl: String,
        mode: String
    ): GatewayInitResult = withContext(Dispatchers.IO) {
        val effectiveProxy = normalizeHttpsBaseUrl(adminProxyBaseUrl)
            ?: normalizeHttpsBaseUrl(BuildConfig.PAYMENT_BACKEND_PROXY_URL)

        if (effectiveProxy != null) {
            return@withContext callBackendProxy(
                baseUrl = effectiveProxy,
                gateway = "bkash",
                loanId = loanId,
                amount = amount,
                payerPhone = payerPhone,
                invoiceNumber = invoiceNumber,
                mode = mode,
                firebaseIdToken = firebaseIdToken
            )
        }

        val appKey = BuildConfig.BKASH_APP_KEY
        val appSecret = BuildConfig.BKASH_APP_SECRET
        val username = BuildConfig.BKASH_USERNAME
        val password = BuildConfig.BKASH_PASSWORD
        val baseUrl = normalizeHttpsBaseUrl(BuildConfig.BKASH_BASE_URL)
            ?: "https://tokenized.sandbox.bka.sh/v1.2.0-beta/"

        if (!isConfiguredSecret(appKey) || !isConfiguredSecret(appSecret) ||
            !isConfiguredSecret(username) || !isConfiguredSecret(password)
        ) {
            return@withContext GatewayInitResult.NotConfigured(
                "bKash API credentials are not configured yet. Pay to the merchant number below and submit your real TrxID."
            )
        }

        try {
            val api = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(BkashApiService::class.java)

            val tokenResponse = api.grantToken(
                username = username,
                password = password,
                body = BkashTokenRequest(app_key = appKey, app_secret = appSecret)
            )
            val idToken = tokenResponse.body()?.id_token
            if (!tokenResponse.isSuccessful || idToken.isNullOrBlank()) {
                val msg = tokenResponse.body()?.statusMessage ?: "bKash token grant failed (HTTP ${tokenResponse.code()})"
                return@withContext GatewayInitResult.Failed(msg)
            }

            val createResponse = api.createPayment(
                idToken = idToken,
                appKey = appKey,
                body = BkashCreatePaymentRequest(
                    payerReference = payerPhone,
                    callbackURL = "${baseUrl}callback",
                    amount = amount.toString(),
                    merchantInvoiceNumber = invoiceNumber
                )
            )
            val body = createResponse.body()
            val checkoutUrl = body?.bkashURL
            val paymentId = body?.paymentID
            if (!createResponse.isSuccessful || paymentId.isNullOrBlank() || checkoutUrl.isNullOrBlank() || !checkoutUrl.startsWith("https://")) {
                val msg = body?.statusMessage ?: "bKash payment creation failed (HTTP ${createResponse.code()})"
                return@withContext GatewayInitResult.Failed(msg)
            }

            val apiMode = if (mode == "live" && baseUrl.contains("pay.bka.sh")) "api_gateway" else "sandbox_api"
            GatewayInitResult.RedirectRequired(
                gatewayPaymentId = paymentId,
                checkoutUrl = checkoutUrl,
                mode = apiMode
            )
        } catch (e: Exception) {
            GatewayInitResult.Failed(e.localizedMessage ?: "Network error contacting bKash gateway")
        }
    }

    suspend fun initiateNagadPayment(
        loanId: String,
        amount: Long,
        payerPhone: String,
        invoiceNumber: String,
        firebaseIdToken: String?,
        adminProxyBaseUrl: String,
        mode: String
    ): GatewayInitResult = withContext(Dispatchers.IO) {
        val effectiveProxy = normalizeHttpsBaseUrl(adminProxyBaseUrl)
            ?: normalizeHttpsBaseUrl(BuildConfig.PAYMENT_BACKEND_PROXY_URL)

        if (effectiveProxy != null) {
            return@withContext callBackendProxy(
                baseUrl = effectiveProxy,
                gateway = "nagad",
                loanId = loanId,
                amount = amount,
                payerPhone = payerPhone,
                invoiceNumber = invoiceNumber,
                mode = mode,
                firebaseIdToken = firebaseIdToken
            )
        }

        // Nagad DFS checkout signing requires the merchant RSA private key, which MUST remain on a backend server.
        GatewayInitResult.NotConfigured(
            "Nagad DFS checkout requires your HTTPS backend proxy URL (configured in Admin Panel → Settings) to sign requests with your merchant private key. You can still pay to the Nagad merchant number and submit your real TrxID."
        )
    }

    suspend fun verifyNagadDirect(paymentRefId: String): Result<NagadVerifyResponse> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeHttpsBaseUrl(BuildConfig.NAGAD_BASE_URL)
            ?: return@withContext Result.failure(IllegalStateException("Nagad HTTPS base URL not configured"))
        return@withContext try {
            val api = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(NagadApiService::class.java)
            val response = api.verifyPayment(paymentRefId)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(IllegalStateException(body?.message ?: "Nagad verify failed (HTTP ${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun callBackendProxy(
        baseUrl: String,
        gateway: String,
        loanId: String,
        amount: Long,
        payerPhone: String,
        invoiceNumber: String,
        mode: String,
        firebaseIdToken: String?
    ): GatewayInitResult {
        if (firebaseIdToken.isNullOrBlank()) {
            return GatewayInitResult.Failed("Authentication token missing. Please sign in again.")
        }
        return try {
            val api = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(PaymentProxyApiService::class.java)

            val response = api.initiatePayment(
                bearerIdToken = "Bearer $firebaseIdToken",
                body = ProxyInitiateRequest(
                    gateway = gateway,
                    loanId = loanId,
                    amount = amount,
                    payerPhone = payerPhone,
                    invoiceNumber = invoiceNumber,
                    mode = mode
                )
            )
            val body = response.body()
            val checkoutUrl = body?.checkoutUrl
            val paymentId = body?.paymentId
            if (response.isSuccessful && body?.success == true && !paymentId.isNullOrBlank() &&
                !checkoutUrl.isNullOrBlank() && checkoutUrl.startsWith("https://")
            ) {
                GatewayInitResult.RedirectRequired(
                    gatewayPaymentId = paymentId,
                    checkoutUrl = checkoutUrl,
                    mode = if (mode == "live") "api_gateway" else "sandbox_api"
                )
            } else {
                GatewayInitResult.Failed(body?.message ?: "Gateway proxy error (HTTP ${response.code()})")
            }
        } catch (e: Exception) {
            GatewayInitResult.Failed(e.localizedMessage ?: "Failed to connect to payment gateway proxy")
        }
    }
}
