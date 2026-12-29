package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.ADMIN_BOOTSTRAP_EMAIL
import com.example.data.model.AppConfig
import com.example.data.model.LoanApplication
import com.example.data.model.LoanProduct
import com.example.data.model.PaymentTransaction
import com.example.data.model.UserProfile
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LoanRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // ------------------------------------------------------------------
    // Admin Check
    // ------------------------------------------------------------------
    suspend fun checkIsAdmin(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (uid.isBlank()) return false
        if (emailVerified && email.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)) {
            return true
        }
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    // ------------------------------------------------------------------
    // Real-time Observers
    // ------------------------------------------------------------------
    fun observeAppConfig(uid: String): Flow<AppConfig> =
        db.collection("app_config").document("global")
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(AppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: AppConfig()
            }
            .logFirestoreErrors(OperationType.GET, "app_config/global", uid)

    fun observeLoanProducts(uid: String): Flow<List<LoanProduct>> =
        db.collection("loan_products")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(LoanProduct::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logFirestoreErrors(OperationType.LIST, "loan_products", uid)

    fun observeUserProfile(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.GET, "users/$uid", uid)

    fun observeMyLoans(uid: String): Flow<List<LoanApplication>> =
        db.collection("loans")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(LoanApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "loans", uid)

    fun observeMyPayments(uid: String): Flow<List<PaymentTransaction>> =
        db.collection("payments")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(PaymentTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "payments", uid)

    // Admin-only observers
    fun observeAllLoans(adminUid: String): Flow<List<LoanApplication>> =
        db.collection("loans")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(LoanApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "loans", adminUid)

    fun observeAllPayments(adminUid: String): Flow<List<PaymentTransaction>> =
        db.collection("payments")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(PaymentTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "payments", adminUid)

    fun observeAllUsers(adminUid: String): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "users", adminUid)

    // ------------------------------------------------------------------
    // User Profile & KYC Mutations
    // ------------------------------------------------------------------
    suspend fun ensureUserProfile(
        fullName: String,
        email: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to fullName.take(100),
                    "email" to email.take(120),
                    "phone" to "",
                    "nidNumber" to "",
                    "occupation" to "",
                    "monthlyIncome" to 0L,
                    "address" to "",
                    "preferredWallet" to "bkash",
                    "walletNumber" to "",
                    "kycStatus" to "unverified",
                    "creditLimit" to 0L,
                    "totalBorrowed" to 0L,
                    "totalRepaid" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveUserProfile(
        existing: UserProfile,
        fullName: String,
        phone: String,
        nidNumber: String,
        occupation: String,
        monthlyIncome: Long,
        address: String,
        preferredWallet: String,
        walletNumber: String,
        submitForKyc: Boolean
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val isVerified = existing.kycStatus == "verified"
            val updates = if (isVerified) {
                mapOf(
                    "phone" to phone.trim().take(25),
                    "occupation" to occupation.trim().take(80),
                    "monthlyIncome" to monthlyIncome.coerceIn(0L, 100_000_000L),
                    "address" to address.trim().take(240),
                    "preferredWallet" to if (preferredWallet == "nagad") "nagad" else "bkash",
                    "walletNumber" to walletNumber.trim().take(25),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                val nextKyc = if (submitForKyc) "pending" else existing.kycStatus.ifBlank { "unverified" }
                mapOf(
                    "fullName" to fullName.trim().take(100),
                    "phone" to phone.trim().take(25),
                    "nidNumber" to nidNumber.trim().take(30),
                    "occupation" to occupation.trim().take(80),
                    "monthlyIncome" to monthlyIncome.coerceIn(0L, 100_000_000L),
                    "address" to address.trim().take(240),
                    "preferredWallet" to if (preferredWallet == "nagad") "nagad" else "bkash",
                    "walletNumber" to walletNumber.trim().take(25),
                    "kycStatus" to nextKyc,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ------------------------------------------------------------------
    // Borrower Loan & Payment Mutations
    // ------------------------------------------------------------------
    suspend fun submitLoanApplication(loan: LoanApplication): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("loans").document()
        return try {
            require(loan.principalAmount in 500L..10_000_000L) { "Invalid principal amount" }
            require(loan.purpose.trim().length in 2..300) { "Please enter a brief loan purpose" }
            require(loan.disbursementNumber.trim().length in 6..25) { "Please enter a valid bKash/Nagad number" }
            require(loan.applicantPhone.trim().length in 6..25) { "Please enter a valid contact phone number" }

            val payload = mapOf(
                "userId" to uid,
                "applicantName" to loan.applicantName.trim().ifBlank { "Borrower" }.take(100),
                "applicantPhone" to loan.applicantPhone.trim().take(25),
                "productId" to loan.productId,
                "productTitle" to loan.productTitle.take(80),
                "principalAmount" to loan.principalAmount,
                "interestRateAnnual" to loan.interestRateAnnual,
                "tenureMonths" to loan.tenureMonths.coerceIn(1L, 120L),
                "processingFee" to loan.processingFee.coerceAtLeast(0L),
                "monthlyEmi" to loan.monthlyEmi.coerceAtLeast(1L),
                "totalPayable" to loan.totalPayable.coerceAtLeast(loan.principalAmount),
                "paidAmount" to 0L,
                "remainingAmount" to loan.totalPayable.coerceAtLeast(loan.principalAmount),
                "purpose" to loan.purpose.trim().take(300),
                "disbursementMethod" to if (loan.disbursementMethod == "nagad") "nagad" else "bkash",
                "disbursementNumber" to loan.disbursementNumber.trim().take(25),
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun cancelLoan(loanId: String): Result<Unit> {
        val path = "loans/$loanId"
        return try {
            requireUserId()
            db.collection("loans").document(loanId).update(
                mapOf(
                    "status" to "cancelled",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createPaymentRecord(
        userName: String,
        loanId: String,
        gateway: String,
        paymentType: String,
        amount: Long,
        senderNumber: String,
        gatewayPaymentId: String,
        trxId: String,
        gatewayMode: String,
        status: String
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("payments").document()
        return try {
            require(amount in 1L..10_000_000L) { "Amount must be greater than zero" }
            val safeGateway = if (gateway == "nagad") "nagad" else "bkash"
            val safeType = if (paymentType == "processing_fee") "processing_fee" else "repayment"
            val safeMode = when (gatewayMode) {
                "api_gateway", "sandbox_api" -> gatewayMode
                else -> "manual_trx"
            }
            val safeStatus = if (status == "initiated") "initiated" else "submitted"
            val payload = mapOf(
                "userId" to uid,
                "userName" to userName.trim().ifBlank { "Borrower" }.take(100),
                "loanId" to loanId,
                "gateway" to safeGateway,
                "paymentType" to safeType,
                "amount" to amount,
                "senderNumber" to senderNumber.trim().take(25),
                "gatewayPaymentId" to gatewayPaymentId.trim().take(120),
                "trxId" to trxId.trim().take(100),
                "gatewayMode" to safeMode,
                "status" to safeStatus,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // ------------------------------------------------------------------
    // Admin Mutations (Full Live Control)
    // ------------------------------------------------------------------
    suspend fun saveAppConfig(config: AppConfig): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "app_config/global"
        return try {
            val payload = mapOf(
                "appName" to config.appName.trim().ifBlank { "Shohoj Loan" }.take(40),
                "tagline" to config.tagline.trim().take(120),
                "noticeBanner" to config.noticeBanner.trim().take(240),
                "maintenanceEnabled" to config.maintenanceEnabled,
                "supportPhone" to config.supportPhone.trim().take(25),
                "supportEmail" to config.supportEmail.trim().take(100),
                "minCreditScore" to config.minCreditScore.coerceIn(0L, 1000L),
                "processingFeePercent" to config.processingFeePercent.coerceIn(0.0, 25.0),
                "lateFeePercent" to config.lateFeePercent.coerceIn(0.0, 25.0),
                "bkashEnabled" to config.bkashEnabled,
                "bkashMerchantNumber" to config.bkashMerchantNumber.trim().take(25),
                "bkashMode" to if (config.bkashMode == "live") "live" else "sandbox",
                "bkashCallbackBaseUrl" to config.bkashCallbackBaseUrl.trim().take(300),
                "nagadEnabled" to config.nagadEnabled,
                "nagadMerchantNumber" to config.nagadMerchantNumber.trim().take(25),
                "nagadMode" to if (config.nagadMode == "live") "live" else "sandbox",
                "nagadCallbackBaseUrl" to config.nagadCallbackBaseUrl.trim().take(300),
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("global").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveLoanProduct(product: LoanProduct): Result<Unit> {
        val isNew = product.id.isBlank()
        val docRef = if (isNew) db.collection("loan_products").document()
        else db.collection("loan_products").document(product.id)
        return try {
            requireUserId()
            val minAmt = product.minAmount.coerceIn(500L, 10_000_000L)
            val maxAmt = product.maxAmount.coerceIn(minAmt, 10_000_000L)
            val minT = product.minTenureMonths.coerceIn(1L, 120L)
            val maxT = product.maxTenureMonths.coerceIn(minT, 120L)
            val safeCategory = if (product.category in listOf("personal", "business", "education", "emergency")) {
                product.category
            } else "personal"

            if (isNew) {
                val payload = mapOf(
                    "title" to product.title.trim().take(80),
                    "description" to product.description.trim().take(400),
                    "minAmount" to minAmt,
                    "maxAmount" to maxAmt,
                    "interestRateAnnual" to product.interestRateAnnual.coerceIn(0.0, 100.0),
                    "minTenureMonths" to minT,
                    "maxTenureMonths" to maxT,
                    "processingFeePercent" to product.processingFeePercent.coerceIn(0.0, 25.0),
                    "category" to safeCategory,
                    "active" to product.active,
                    "sortOrder" to product.sortOrder.coerceIn(0L, 1000L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "title" to product.title.trim().take(80),
                    "description" to product.description.trim().take(400),
                    "minAmount" to minAmt,
                    "maxAmount" to maxAmt,
                    "interestRateAnnual" to product.interestRateAnnual.coerceIn(0.0, 100.0),
                    "minTenureMonths" to minT,
                    "maxTenureMonths" to maxT,
                    "processingFeePercent" to product.processingFeePercent.coerceIn(0.0, 25.0),
                    "category" to safeCategory,
                    "active" to product.active,
                    "sortOrder" to product.sortOrder.coerceIn(0L, 1000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteLoanProduct(productId: String): Result<Unit> {
        val path = "loan_products/$productId"
        return try {
            requireUserId()
            db.collection("loan_products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateLoanStatus(
        loan: LoanApplication,
        newStatus: String,
        adminNote: String,
        trxRef: String
    ): Result<Unit> {
        val path = "loans/${loan.id}"
        return try {
            requireUserId()
            val batch = db.batch()
            val loanRef = db.collection("loans").document(loan.id)
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "adminNote" to adminNote.trim().take(300),
                "trxRef" to trxRef.trim().take(100),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.update(loanRef, updates)

            // When disbursing, update borrower's totalBorrowed safely if transitioning from non-disbursed
            if (newStatus == "disbursed" && loan.status != "disbursed" && loan.status != "repaid") {
                val userRef = db.collection("users").document(loan.userId)
                batch.update(
                    userRef,
                    mapOf(
                        "totalBorrowed" to FieldValue.increment(loan.principalAmount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminVerifyPayment(
        payment: PaymentTransaction,
        approve: Boolean,
        adminNote: String
    ): Result<Unit> {
        val path = "payments/${payment.id}"
        return try {
            requireUserId()
            val batch = db.batch()
            val paymentRef = db.collection("payments").document(payment.id)
            val nextStatus = if (approve) "verified" else "rejected"
            batch.update(
                paymentRef,
                mapOf(
                    "status" to nextStatus,
                    "adminNote" to adminNote.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (approve && payment.status != "verified" && payment.paymentType == "repayment") {
                val loanRef = db.collection("loans").document(payment.loanId)
                val loanSnap = loanRef.get().await()
                if (loanSnap.exists()) {
                    val paidSoFar = loanSnap.getLong("paidAmount") ?: 0L
                    val totalPayable = loanSnap.getLong("totalPayable") ?: 0L
                    val newPaid = paidSoFar + payment.amount
                    val newRemaining = (totalPayable - newPaid).coerceAtLeast(0L)
                    val newLoanStatus = if (newRemaining == 0L) "repaid" else (loanSnap.getString("status") ?: "disbursed")
                    batch.update(
                        loanRef,
                        mapOf(
                            "paidAmount" to newPaid,
                            "remainingAmount" to newRemaining,
                            "status" to newLoanStatus,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    val userRef = db.collection("users").document(payment.userId)
                    batch.update(
                        userRef,
                        mapOf(
                            "totalRepaid" to FieldValue.increment(payment.amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateUserKycAndLimit(
        userId: String,
        kycStatus: String,
        creditLimit: Long
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireUserId()
            val safeStatus = if (kycStatus in listOf("unverified", "pending", "verified", "rejected")) kycStatus else "pending"
            db.collection("users").document(userId).update(
                mapOf(
                    "kycStatus" to safeStatus,
                    "creditLimit" to creditLimit.coerceIn(0L, 50_000_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSeedInitialCatalog(): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        return try {
            val batch = db.batch()
            val configRef = db.collection("app_config").document("global")
            batch.set(
                configRef,
                mapOf(
                    "appName" to "Shohoj Loan",
                    "tagline" to "দ্রুত ও নিরাপদ ডিজিটাল লোন",
                    "noticeBanner" to "bKash ও Nagad এর মাধ্যমে সহজ কিস্তি পরিশোধ করুন। ২৪/৭ সাপোর্ট চালু আছে।",
                    "maintenanceEnabled" to false,
                    "supportPhone" to "+8801700000000",
                    "supportEmail" to ADMIN_BOOTSTRAP_EMAIL,
                    "minCreditScore" to 600L,
                    "processingFeePercent" to 1.5,
                    "lateFeePercent" to 2.0,
                    "bkashEnabled" to true,
                    "bkashMerchantNumber" to "01700000000",
                    "bkashMode" to "sandbox",
                    "bkashCallbackBaseUrl" to "",
                    "nagadEnabled" to true,
                    "nagadMerchantNumber" to "01800000000",
                    "nagadMode" to "sandbox",
                    "nagadCallbackBaseUrl" to "",
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val defaults = listOf(
                Triple(
                    "prod_instant",
                    mapOf(
                        "title" to "Instant Personal Loan",
                        "description" to "দৈনন্দিন প্রয়োজনে দ্রুত ব্যক্তিগত লোন — সরাসরি bKash বা Nagad এ।",
                        "minAmount" to 5000L,
                        "maxAmount" to 50000L,
                        "interestRateAnnual" to 12.0,
                        "minTenureMonths" to 3L,
                        "maxTenureMonths" to 12L,
                        "processingFeePercent" to 1.5,
                        "category" to "personal",
                        "active" to true,
                        "sortOrder" to 1L
                    ),
                    Unit
                ),
                Triple(
                    "prod_business",
                    mapOf(
                        "title" to "SME Business Growth",
                        "description" to "ক্ষুদ্র ও মাঝারি ব্যবসার প্রসারের জন্য সহজ শর্তে ব্যবসা লোন।",
                        "minAmount" to 20000L,
                        "maxAmount" to 250000L,
                        "interestRateAnnual" to 10.5,
                        "minTenureMonths" to 6L,
                        "maxTenureMonths" to 24L,
                        "processingFeePercent" to 1.0,
                        "category" to "business",
                        "active" to true,
                        "sortOrder" to 2L
                    ),
                    Unit
                ),
                Triple(
                    "prod_emergency",
                    mapOf(
                        "title" to "Emergency Quick Cash",
                        "description" to "চিকিৎসা বা জরুরি পরিস্থিতিতে অগ্রাধিকার ভিত্তিতে তাত্ক্ষণিক সহায়তা।",
                        "minAmount" to 3000L,
                        "maxAmount" to 30000L,
                        "interestRateAnnual" to 13.5,
                        "minTenureMonths" to 2L,
                        "maxTenureMonths" to 9L,
                        "processingFeePercent" to 1.5,
                        "category" to "emergency",
                        "active" to true,
                        "sortOrder" to 3L
                    ),
                    Unit
                )
            )
            defaults.forEach { (id, fields, _) ->
                val ref = db.collection("loan_products").document(id)
                batch.set(
                    ref,
                    fields + mapOf(
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed")
            Result.failure(e)
        }
    }
}
