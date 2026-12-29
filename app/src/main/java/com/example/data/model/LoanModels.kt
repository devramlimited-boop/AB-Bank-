package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.pow
import kotlin.math.roundToLong

const val ADMIN_BOOTSTRAP_EMAIL = "devramlimited@gmail.com"

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "global",
    val appName: String = "Shohoj Loan",
    val tagline: String = "দ্রুত ও নিরাপদ ডিজিটাল লোন",
    val noticeBanner: String = "",
    val maintenanceEnabled: Boolean = false,
    val supportPhone: String = "",
    val supportEmail: String = ADMIN_BOOTSTRAP_EMAIL,
    val minCreditScore: Long = 600L,
    val processingFeePercent: Double = 1.5,
    val lateFeePercent: Double = 2.0,
    val bkashEnabled: Boolean = true,
    val bkashMerchantNumber: String = "",
    val bkashMode: String = "sandbox",
    val bkashCallbackBaseUrl: String = "",
    val nagadEnabled: Boolean = true,
    val nagadMerchantNumber: String = "",
    val nagadMode: String = "sandbox",
    val nagadCallbackBaseUrl: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LoanProduct(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val minAmount: Long = 5000L,
    val maxAmount: Long = 50000L,
    val interestRateAnnual: Double = 12.0,
    val minTenureMonths: Long = 3L,
    val maxTenureMonths: Long = 12L,
    val processingFeePercent: Double = 1.5,
    val category: String = "personal",
    val active: Boolean = true,
    val sortOrder: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val nidNumber: String = "",
    val occupation: String = "",
    val monthlyIncome: Long = 0L,
    val address: String = "",
    val preferredWallet: String = "bkash",
    val walletNumber: String = "",
    val kycStatus: String = "unverified",
    val creditLimit: Long = 0L,
    val totalBorrowed: Long = 0L,
    val totalRepaid: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LoanApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val applicantName: String = "",
    val applicantPhone: String = "",
    val productId: String = "",
    val productTitle: String = "",
    val principalAmount: Long = 0L,
    val interestRateAnnual: Double = 0.0,
    val tenureMonths: Long = 3L,
    val processingFee: Long = 0L,
    val monthlyEmi: Long = 0L,
    val totalPayable: Long = 0L,
    val paidAmount: Long = 0L,
    val remainingAmount: Long = 0L,
    val purpose: String = "",
    val disbursementMethod: String = "bkash",
    val disbursementNumber: String = "",
    val status: String = "pending",
    val adminNote: String? = null,
    val trxRef: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val loanId: String = "",
    val gateway: String = "bkash",
    val paymentType: String = "repayment",
    val amount: Long = 0L,
    val senderNumber: String = "",
    val gatewayPaymentId: String = "",
    val trxId: String = "",
    val gatewayMode: String = "manual_trx",
    val status: String = "submitted",
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class EmiCalculation(
    val principal: Long,
    val processingFee: Long,
    val totalInterest: Long,
    val monthlyEmi: Long,
    val totalPayable: Long,
    val netDisbursal: Long
)

object EmiCalculator {
    fun calculate(
        principal: Long,
        annualInterestRatePercent: Double,
        tenureMonths: Int,
        processingFeePercent: Double
    ): EmiCalculation {
        val safePrincipal = principal.coerceAtLeast(0L)
        val safeMonths = tenureMonths.coerceAtLeast(1)
        val fee = (safePrincipal * (processingFeePercent.coerceAtLeast(0.0) / 100.0)).roundToLong()

        val monthlyRate = (annualInterestRatePercent.coerceAtLeast(0.0) / 12.0) / 100.0
        val emiDouble = if (monthlyRate == 0.0) {
            safePrincipal.toDouble() / safeMonths
        } else {
            val factor = (1.0 + monthlyRate).pow(safeMonths.toDouble())
            safePrincipal * monthlyRate * factor / (factor - 1.0)
        }
        val monthlyEmi = emiDouble.roundToLong().coerceAtLeast(1L)
        val totalPayable = (monthlyEmi * safeMonths).coerceAtLeast(safePrincipal)
        val totalInterest = (totalPayable - safePrincipal).coerceAtLeast(0L)
        val netDisbursal = (safePrincipal - fee).coerceAtLeast(0L)

        return EmiCalculation(
            principal = safePrincipal,
            processingFee = fee,
            totalInterest = totalInterest,
            monthlyEmi = monthlyEmi,
            totalPayable = totalPayable,
            netDisbursal = netDisbursal
        )
    }
}

object LoanCategories {
    const val PERSONAL = "personal"
    const val BUSINESS = "business"
    const val EDUCATION = "education"
    const val EMERGENCY = "emergency"

    val all = listOf(PERSONAL, BUSINESS, EDUCATION, EMERGENCY)

    fun label(category: String): String = when (category) {
        PERSONAL -> "Personal (ব্যক্তিগত)"
        BUSINESS -> "Business (ব্যবসা)"
        EDUCATION -> "Education (শিক্ষা)"
        EMERGENCY -> "Emergency (জরুরি)"
        else -> "Personal"
    }
}
