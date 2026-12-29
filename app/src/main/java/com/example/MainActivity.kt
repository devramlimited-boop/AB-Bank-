package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.auth.signOutUser
import com.example.data.remote.PaymentGatewayService
import com.example.data.repository.LoanRepository
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoansScreen
import com.example.ui.screens.PaymentsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.ShohojLoanTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UIEvent
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private data class NavDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainDestinations = listOf(
    NavDestination("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination("Loans", Icons.Rounded.RequestQuote, Icons.Outlined.RequestQuote, "nav_loans"),
    NavDestination("Pay", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_pay"),
    NavDestination("Profile", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShohojLoanTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedAppShell(user = user)
        }
    }
}

@Composable
private fun AuthenticatedAppShell(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: MainViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = LoanRepository(db),
                    gatewayService = PaymentGatewayService(),
                    currentUserId = user.uid,
                    userDisplayName = user.displayName.orEmpty(),
                    userEmail = user.email.orEmpty(),
                    isEmailVerified = user.isEmailVerified
                )
            }
        }
    )

    val appConfigState by viewModel.appConfig.collectAsStateWithLifecycle()
    val productsState by viewModel.loanProducts.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val myLoansState by viewModel.myLoans.collectAsStateWithLifecycle()
    val myPaymentsState by viewModel.myPayments.collectAsStateWithLifecycle()
    val adminLoansState by viewModel.adminAllLoans.collectAsStateWithLifecycle()
    val adminPaymentsState by viewModel.adminAllPayments.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminAllUsers.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val adminPanelOpen by viewModel.adminPanelOpen.collectAsStateWithLifecycle()
    val preselectedProduct by viewModel.selectedProductForApply.collectAsStateWithLifecycle()
    val preselectedLoan by viewModel.selectedLoanForPayment.collectAsStateWithLifecycle()

    var currentTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UIEvent.Message -> {
                    snackbarHostState.showSnackbar(event.text)
                }
                is UIEvent.OpenCheckoutUrl -> {
                    if (event.url.startsWith("https://")) {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(event.url))
                            context.startActivity(intent)
                            snackbarHostState.showSnackbar("Opened ${event.gateway.uppercase()} checkout.")
                        } catch (_: Exception) {
                            snackbarHostState.showSnackbar("Could not open browser for checkout.")
                        }
                    } else {
                        snackbarHostState.showSnackbar("Blocked non-HTTPS checkout URL.")
                    }
                }
            }
        }
    }

    val currentConfig = (appConfigState as? com.example.data.model.UiState.Success)?.data
        ?: com.example.data.model.AppConfig()
    val bkashApiConfigured = viewModel.isBkashApiConfigured(currentConfig)
    val nagadApiConfigured = viewModel.isNagadApiConfigured(currentConfig)

    if (adminPanelOpen && isAdmin) {
        AdminPanelScreen(
            appConfigState = appConfigState,
            productsState = productsState,
            allLoansState = adminLoansState,
            allPaymentsState = adminPaymentsState,
            allUsersState = adminUsersState,
            isBusy = isBusy,
            isBkashApiConfigured = bkashApiConfigured,
            isNagadApiConfigured = nagadApiConfigured,
            onClose = { viewModel.setAdminPanelOpen(false) },
            onSeedDefaults = { viewModel.seedInitialCatalog() },
            onUpdateLoanStatus = { loan, status, note, ref ->
                viewModel.updateLoanStatus(loan, status, note, ref)
            },
            onVerifyPayment = { tx, approve, note ->
                viewModel.verifyPayment(tx, approve, note)
            },
            onSaveProduct = { prod, onDone ->
                viewModel.saveLoanProduct(prod, onDone)
            },
            onDeleteProduct = { id ->
                viewModel.deleteLoanProduct(id)
            },
            onUpdateUser = { uid, kyc, limit ->
                viewModel.updateUserKycAndLimit(uid, kyc, limit)
            },
            onSaveConfig = { cfg ->
                viewModel.saveAppConfig(cfg)
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        mainDestinations.forEachIndexed { index, dest ->
                            NavigationBarItem(
                                selected = currentTab == index,
                                onClick = { currentTab = index },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == index) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        mainDestinations.forEachIndexed { index, dest ->
                            NavigationRailItem(
                                selected = currentTab == index,
                                onClick = { currentTab = index },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == index) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentTab) {
                        0 -> HomeScreen(
                            appConfigState = appConfigState,
                            productsState = productsState,
                            profileState = profileState,
                            loansState = myLoansState,
                            isAdmin = isAdmin,
                            onApplyProduct = { product ->
                                viewModel.selectProductForApply(product)
                                currentTab = 1
                            },
                            onGoToLoans = { currentTab = 1 },
                            onPayLoan = { loan ->
                                viewModel.selectLoanForPayment(loan)
                                currentTab = 2
                            },
                            onGoToProfile = { currentTab = 3 },
                            onOpenAdminPanel = { viewModel.setAdminPanelOpen(true) }
                        )
                        1 -> LoansScreen(
                            appConfigState = appConfigState,
                            productsState = productsState,
                            profileState = profileState,
                            loansState = myLoansState,
                            preselectedProduct = preselectedProduct,
                            isBusy = isBusy,
                            onClearPreselected = { viewModel.selectProductForApply(null) },
                            onSubmitLoan = { loan, onDone ->
                                viewModel.applyForLoan(loan, onDone)
                            },
                            onCancelLoan = { loanId ->
                                viewModel.cancelLoan(loanId)
                            },
                            onPayLoan = { loan ->
                                viewModel.selectLoanForPayment(loan)
                                currentTab = 2
                            }
                        )
                        2 -> PaymentsScreen(
                            appConfigState = appConfigState,
                            loansState = myLoansState,
                            paymentsState = myPaymentsState,
                            preselectedLoan = preselectedLoan,
                            isBusy = isBusy,
                            isBkashApiConfigured = bkashApiConfigured,
                            isNagadApiConfigured = nagadApiConfigured,
                            onInitiateGateway = { loan, gateway, amount, phone, cfg ->
                                viewModel.initiateGatewayCheckout(loan, gateway, amount, phone, cfg)
                            },
                            onSubmitManualTrx = { loan, gateway, amount, sender, trx, onDone ->
                                viewModel.submitManualTrxPayment(loan, gateway, amount, sender, trx, "repayment", onDone)
                            },
                            onShowMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                        3 -> ProfileScreen(
                            appConfigState = appConfigState,
                            profileState = profileState,
                            userEmail = user.email.orEmpty(),
                            isAdmin = isAdmin,
                            isBusy = isBusy,
                            onSaveProfile = { existing, name, phone, nid, occ, inc, addr, pref, wallet, submit ->
                                viewModel.saveProfile(existing, name, phone, nid, occ, inc, addr, pref, wallet, submit)
                            },
                            onOpenAdminPanel = { viewModel.setAdminPanelOpen(true) },
                            onSignOut = {
                                signOutUser(credentialManager, scope)
                            }
                        )
                    }
                }
            }
        }
    }
}
