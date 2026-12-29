package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppConfig
import com.example.data.model.LoanApplication
import com.example.data.model.LoanProduct
import com.example.data.model.PaymentTransaction
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.remote.GatewayInitResult
import com.example.data.remote.PaymentGatewayService
import com.example.data.repository.LoanRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

sealed interface UIEvent {
    data class Message(val text: String, val isError: Boolean = false) : UIEvent
    data class OpenCheckoutUrl(val url: String, val gateway: String) : UIEvent
}

class MainViewModel(
    private val repository: LoanRepository,
    private val gatewayService: PaymentGatewayService,
    private val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String,
    private val isEmailVerified: Boolean
) : ViewModel() {

    private val _events = MutableSharedFlow<UIEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UIEvent> = _events.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _selectedProductForApply = MutableStateFlow<LoanProduct?>(null)
    val selectedProductForApply: StateFlow<LoanProduct?> = _selectedProductForApply.asStateFlow()

    private val _selectedLoanForPayment = MutableStateFlow<LoanApplication?>(null)
    val selectedLoanForPayment: StateFlow<LoanApplication?> = _selectedLoanForPayment.asStateFlow()

    private val _adminPanelOpen = MutableStateFlow(false)
    val adminPanelOpen: StateFlow<Boolean> = _adminPanelOpen.asStateFlow()

    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val appConfig: StateFlow<UiState<AppConfig>> =
        repository.observeAppConfig(currentUserId).asUiState("app config")

    val loanProducts: StateFlow<UiState<List<LoanProduct>>> =
        repository.observeLoanProducts(currentUserId).asUiState("loan products")

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).asUiState("profile")

    val myLoans: StateFlow<UiState<List<LoanApplication>>> =
        repository.observeMyLoans(currentUserId).asUiState("loans")

    val myPayments: StateFlow<UiState<List<PaymentTransaction>>> =
        repository.observeMyPayments(currentUserId).asUiState("payments")

    @Suppress("OPT_IN_USAGE")
    val adminAllLoans: StateFlow<UiState<List<LoanApplication>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllLoans(currentUserId) else flowOf(emptyList())
        }.asUiState("all loans")

    @Suppress("OPT_IN_USAGE")
    val adminAllPayments: StateFlow<UiState<List<PaymentTransaction>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllPayments(currentUserId) else flowOf(emptyList())
        }.asUiState("all payments")

    @Suppress("OPT_IN_USAGE")
    val adminAllUsers: StateFlow<UiState<List<UserProfile>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllUsers(currentUserId) else flowOf(emptyList())
        }.asUiState("all users")

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                fullName = userDisplayName.ifBlank { userEmail.substringBefore("@") },
                email = userEmail
            )
            _isAdmin.value = repository.checkIsAdmin(currentUserId, userEmail, isEmailVerified)
        }
    }

    fun selectProductForApply(product: LoanProduct?) {
        _selectedProductForApply.value = product
    }

    fun selectLoanForPayment(loan: LoanApplication?) {
        _selectedLoanForPayment.value = loan
    }

    fun setAdminPanelOpen(open: Boolean) {
        if (open && !_isAdmin.value) return
        _adminPanelOpen.value = open
    }

    fun isBkashApiConfigured(config: AppConfig): Boolean =
        gatewayService.isBkashApiConfigured(config.bkashCallbackBaseUrl)

    fun isNagadApiConfigured(config: AppConfig): Boolean =
        gatewayService.isNagadApiConfigured(config.nagadCallbackBaseUrl)

    // ------------------------------------------------------------------
    // Borrower Actions
    // ------------------------------------------------------------------
    fun saveProfile(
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
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveUserProfile(
                existing = existing,
                fullName = fullName,
                phone = phone,
                nidNumber = nidNumber,
                occupation = occupation,
                monthlyIncome = monthlyIncome,
                address = address,
                preferredWallet = preferredWallet,
                walletNumber = walletNumber,
                submitForKyc = submitForKyc
            )
            _isBusy.value = false
            if (result.isSuccess) {
                val msg = if (submitForKyc) "KYC verification submitted for admin review."
                else "Profile updated successfully."
                _events.emit(UIEvent.Message(msg))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to update profile", true))
            }
        }
    }

    fun applyForLoan(loan: LoanApplication, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitLoanApplication(loan)
            _isBusy.value = false
            if (result.isSuccess) {
                _selectedProductForApply.value = null
                _events.emit(UIEvent.Message("Loan application submitted! Pending admin review."))
                onSuccess()
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to submit loan", true))
            }
        }
    }

    fun cancelLoan(loanId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.cancelLoan(loanId)
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("Loan application cancelled."))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Could not cancel loan", true))
            }
        }
    }

    fun initiateGatewayCheckout(
        loan: LoanApplication,
        gateway: String,
        amount: Long,
        payerPhone: String,
        config: AppConfig
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val idToken = try {
                Firebase.auth.currentUser?.getIdToken(false)?.await()?.token
            } catch (_: Exception) {
                null
            }
            val invoice = "SL-${UUID.randomUUID().toString().take(8).uppercase()}"
            val result = if (gateway == "nagad") {
                gatewayService.initiateNagadPayment(
                    loanId = loan.id,
                    amount = amount,
                    payerPhone = payerPhone,
                    invoiceNumber = invoice,
                    firebaseIdToken = idToken,
                    adminProxyBaseUrl = config.nagadCallbackBaseUrl,
                    mode = config.nagadMode
                )
            } else {
                gatewayService.initiateBkashPayment(
                    loanId = loan.id,
                    amount = amount,
                    payerPhone = payerPhone,
                    invoiceNumber = invoice,
                    firebaseIdToken = idToken,
                    adminProxyBaseUrl = config.bkashCallbackBaseUrl,
                    mode = config.bkashMode
                )
            }

            when (result) {
                is GatewayInitResult.RedirectRequired -> {
                    val saveResult = repository.createPaymentRecord(
                        userName = loan.applicantName,
                        loanId = loan.id,
                        gateway = gateway,
                        paymentType = "repayment",
                        amount = amount,
                        senderNumber = payerPhone,
                        gatewayPaymentId = result.gatewayPaymentId,
                        trxId = "",
                        gatewayMode = result.mode,
                        status = "initiated"
                    )
                    _isBusy.value = false
                    if (saveResult.isSuccess) {
                        _events.emit(UIEvent.OpenCheckoutUrl(result.checkoutUrl, gateway))
                    } else {
                        _events.emit(UIEvent.Message(saveResult.exceptionOrNull()?.localizedMessage ?: "Could not log gateway payment", true))
                    }
                }
                is GatewayInitResult.NotConfigured -> {
                    _isBusy.value = false
                    _events.emit(UIEvent.Message(result.reason, isError = false))
                }
                is GatewayInitResult.Failed -> {
                    _isBusy.value = false
                    _events.emit(UIEvent.Message(result.message, isError = true))
                }
            }
        }
    }

    fun submitManualTrxPayment(
        loan: LoanApplication,
        gateway: String,
        amount: Long,
        senderNumber: String,
        trxId: String,
        paymentType: String = "repayment",
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createPaymentRecord(
                userName = loan.applicantName,
                loanId = loan.id,
                gateway = gateway,
                paymentType = paymentType,
                amount = amount,
                senderNumber = senderNumber,
                gatewayPaymentId = "",
                trxId = trxId.uppercase(),
                gatewayMode = "manual_trx",
                status = "submitted"
            )
            _isBusy.value = false
            if (result.isSuccess) {
                _selectedLoanForPayment.value = null
                _events.emit(UIEvent.Message("${if (gateway == "nagad") "Nagad" else "bKash"} payment submitted for verification!"))
                onSuccess()
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Payment submission failed", true))
            }
        }
    }

    // ------------------------------------------------------------------
    // Admin Actions
    // ------------------------------------------------------------------
    fun saveAppConfig(config: AppConfig) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveAppConfig(config)
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("App & payment gateway settings saved live."))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to save settings", true))
            }
        }
    }

    fun saveLoanProduct(product: LoanProduct, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveLoanProduct(product)
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("Loan product saved live."))
                onSuccess()
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to save product", true))
            }
        }
    }

    fun deleteLoanProduct(productId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteLoanProduct(productId)
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("Loan product deleted."))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to delete product", true))
            }
        }
    }

    fun updateLoanStatus(loan: LoanApplication, status: String, adminNote: String, trxRef: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.adminUpdateLoanStatus(loan, status, adminNote, trxRef)
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("Loan marked as ${status.uppercase()}."))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to update loan", true))
            }
        }
    }

    fun verifyPayment(payment: PaymentTransaction, approve: Boolean, adminNote: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.adminVerifyPayment(payment, approve, adminNote)
            _isBusy.value = false
            if (result.isSuccess) {
                val msg = if (approve) "Payment verified & loan balance updated."
                else "Payment rejected."
                _events.emit(UIEvent.Message(msg))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to verify payment", true))
            }
        }
    }

    fun updateUserKycAndLimit(userId: String, kycStatus: String, creditLimit: Long) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.adminUpdateUserKycAndLimit(userId, kycStatus, creditLimit)
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("User KYC & credit limit updated."))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to update user", true))
            }
        }
    }

    fun seedInitialCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.adminSeedInitialCatalog()
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("Default live config & loan products initialized!"))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to initialize defaults", true))
            }
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
