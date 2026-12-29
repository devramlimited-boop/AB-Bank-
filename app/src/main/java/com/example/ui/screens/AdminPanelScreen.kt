package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConfig
import com.example.data.model.LoanApplication
import com.example.data.model.LoanProduct
import com.example.data.model.PaymentTransaction
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.ErrorPane
import com.example.ui.components.GatewayBadge
import com.example.ui.components.LoadingPane
import com.example.ui.components.MetricPill
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBdt
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    appConfigState: UiState<AppConfig>,
    productsState: UiState<List<LoanProduct>>,
    allLoansState: UiState<List<LoanApplication>>,
    allPaymentsState: UiState<List<PaymentTransaction>>,
    allUsersState: UiState<List<UserProfile>>,
    isBusy: Boolean,
    isBkashApiConfigured: Boolean,
    isNagadApiConfigured: Boolean,
    onClose: () -> Unit,
    onSeedDefaults: () -> Unit,
    onUpdateLoanStatus: (LoanApplication, String, String, String) -> Unit,
    onVerifyPayment: (PaymentTransaction, Boolean, String) -> Unit,
    onSaveProduct: (LoanProduct, onSuccess: () -> Unit) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateUser: (String, String, Long) -> Unit,
    onSaveConfig: (AppConfig) -> Unit
) {
    BackHandler(onBack = onClose)

    val tabs = listOf("Overview", "Loans", "Payments", "Products", "Users", "Settings")
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Control Panel", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) },
                        modifier = Modifier.testTag("admin_tab_${title.lowercase()}")
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminOverviewTab(
                    loans = (allLoansState as? UiState.Success)?.data.orEmpty(),
                    payments = (allPaymentsState as? UiState.Success)?.data.orEmpty(),
                    users = (allUsersState as? UiState.Success)?.data.orEmpty(),
                    products = (productsState as? UiState.Success)?.data.orEmpty(),
                    isBusy = isBusy,
                    onSeedDefaults = onSeedDefaults
                )
                1 -> AdminLoansTab(
                    loansState = allLoansState,
                    isBusy = isBusy,
                    onUpdateLoanStatus = onUpdateLoanStatus
                )
                2 -> AdminPaymentsTab(
                    paymentsState = allPaymentsState,
                    isBusy = isBusy,
                    onVerifyPayment = onVerifyPayment
                )
                3 -> AdminProductsTab(
                    productsState = productsState,
                    isBusy = isBusy,
                    onSaveProduct = onSaveProduct,
                    onDeleteProduct = onDeleteProduct
                )
                4 -> AdminUsersTab(
                    usersState = allUsersState,
                    isBusy = isBusy,
                    onUpdateUser = onUpdateUser
                )
                5 -> AdminSettingsTab(
                    appConfigState = appConfigState,
                    isBusy = isBusy,
                    isBkashApiConfigured = isBkashApiConfigured,
                    isNagadApiConfigured = isNagadApiConfigured,
                    onSaveConfig = onSaveConfig
                )
            }
        }
    }
}

@Composable
private fun AdminOverviewTab(
    loans: List<LoanApplication>,
    payments: List<PaymentTransaction>,
    users: List<UserProfile>,
    products: List<LoanProduct>,
    isBusy: Boolean,
    onSeedDefaults: () -> Unit
) {
    val totalDisbursed = loans.filter { it.status == "disbursed" || it.status == "repaid" }.sumOf { it.principalAmount }
    val totalPayable = loans.filter { it.status == "disbursed" || it.status == "repaid" }.sumOf { it.totalPayable }
    val totalRepaid = loans.sumOf { it.paidAmount }
    val pendingLoans = loans.count { it.status == "pending" }
    val pendingPayments = payments.count { it.status == "submitted" }
    val recoveryRate = if (totalPayable > 0L) (totalRepaid.toFloat() / totalPayable.toFloat()).coerceIn(0f, 1f) else 0f

    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (products.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("First-Time Setup", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Your database has no loan packages yet. Tap below to publish default App Config and 3 starter loan products live to Firestore.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = onSeedDefaults,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("admin_seed_defaults_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Initialize Default Config & Products")
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricPill("Borrowers", "${users.size}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                MetricPill("Pending Loans", "$pendingLoans", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                MetricPill("Pending Pay", "$pendingPayments", StatusError, Modifier.weight(1f))
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricPill("Total Disbursed", formatBdt(totalDisbursed), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                MetricPill("Total Repaid", formatBdt(totalRepaid), StatusSuccess, Modifier.weight(1f))
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Canvas(modifier = Modifier.size(84.dp)) {
                        val stroke = 10.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(stroke / 2, stroke / 2),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = primaryColor,
                            startAngle = -90f,
                            sweepAngle = 360f * recoveryRate,
                            useCenter = false,
                            topLeft = Offset(stroke / 2, stroke / 2),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Spacer(modifier = Modifier.width(18.dp))
                    Column {
                        Text("Repayment Collection Rate", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${(recoveryRate * 100).toInt()}%",
                            style = MaterialTheme.typography.displaySmall,
                            color = primaryColor
                        )
                        Text(
                            text = "${products.count { it.active }} active loan packages live",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminLoansTab(
    loansState: UiState<List<LoanApplication>>,
    isBusy: Boolean,
    onUpdateLoanStatus: (LoanApplication, String, String, String) -> Unit
) {
    var filter by remember { mutableStateOf("all") }
    var activeLoanDialog by remember { mutableStateOf<Pair<LoanApplication, String>?>(null) }

    when (loansState) {
        is UiState.Loading -> LoadingPane("Loading all loans...")
        is UiState.Error -> ErrorPane(loansState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val statuses = listOf("all", "pending", "approved", "disbursed", "repaid", "rejected")
            val filtered = loansState.data.filter { filter == "all" || it.status == filter }

            Column(modifier = Modifier.fillMaxSize()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(statuses) { s ->
                        FilterChip(
                            selected = filter == s,
                            onClick = { filter = s },
                            label = { Text(s.replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            Text(
                                "No loans matching '$filter'.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { loan ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(loan.applicantName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        StatusBadge(loan.status)
                                    }
                                    Text("${loan.productTitle} • ${formatBdt(loan.principalAmount)} (${loan.tenureMonths}m)", style = MaterialTheme.typography.bodyMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        GatewayBadge(loan.disbursementMethod)
                                        Text(loan.disbursementNumber, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text("Remaining: ${formatBdt(loan.remainingAmount)} • Paid: ${formatBdt(loan.paidAmount)}", style = MaterialTheme.typography.bodySmall)
                                    Text("Purpose: ${loan.purpose}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        if (loan.status == "pending") {
                                            Button(
                                                onClick = { activeLoanDialog = loan to "approved" },
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Approve") }
                                            OutlinedButton(
                                                onClick = { activeLoanDialog = loan to "rejected" },
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Reject") }
                                        } else if (loan.status == "approved") {
                                            Button(
                                                onClick = { activeLoanDialog = loan to "disbursed" },
                                                enabled = !isBusy,
                                                modifier = Modifier.fillMaxWidth()
                                            ) { Text("Mark Disbursed (Enter TrxRef)") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeLoanDialog?.let { (loan, targetStatus) ->
        var note by remember { mutableStateOf(loan.adminNote.orEmpty()) }
        var trxRef by remember { mutableStateOf(loan.trxRef.orEmpty()) }
        AlertDialog(
            onDismissRequest = { activeLoanDialog = null },
            title = { Text("Set Loan → ${targetStatus.uppercase()}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${loan.applicantName} • ${formatBdt(loan.principalAmount)}")
                    if (targetStatus == "disbursed") {
                        OutlinedTextField(
                            value = trxRef,
                            onValueChange = { trxRef = it },
                            label = { Text("bKash / Nagad Payout TrxRef") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Admin Note (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateLoanStatus(loan, targetStatus, note, trxRef)
                    activeLoanDialog = null
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { activeLoanDialog = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AdminPaymentsTab(
    paymentsState: UiState<List<PaymentTransaction>>,
    isBusy: Boolean,
    onVerifyPayment: (PaymentTransaction, Boolean, String) -> Unit
) {
    var verifyDialog by remember { mutableStateOf<Pair<PaymentTransaction, Boolean>?>(null) }

    when (paymentsState) {
        is UiState.Loading -> LoadingPane("Loading all payments...")
        is UiState.Error -> ErrorPane(paymentsState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val payments = paymentsState.data
            if (payments.isEmpty()) {
                Text(
                    "No bKash / Nagad payments received yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(payments, key = { it.id }) { tx ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GatewayBadge(tx.gateway)
                                    StatusBadge(tx.status)
                                }
                                Text("${tx.userName} • ${formatBdt(tx.amount)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Sender: ${tx.senderNumber}", style = MaterialTheme.typography.bodySmall)
                                if (tx.trxId.isNotBlank()) {
                                    Text("TrxID: ${tx.trxId}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                                Text(formatTimestamp(tx.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (tx.status == "submitted" || tx.status == "initiated") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { verifyDialog = tx to true },
                                            enabled = !isBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Verify & Credit")
                                        }
                                        OutlinedButton(
                                            onClick = { verifyDialog = tx to false },
                                            enabled = !isBusy,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Reject")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    verifyDialog?.let { (tx, approve) ->
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { verifyDialog = null },
            title = { Text(if (approve) "Verify & Credit Loan?" else "Reject Payment?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${tx.gateway.uppercase()} • ${formatBdt(tx.amount)} • TrxID: ${tx.trxId.ifBlank { "N/A" }}")
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Verification Note") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onVerifyPayment(tx, approve, note)
                    verifyDialog = null
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { verifyDialog = null }) { Text("Cancel") }
            }
        )
    }
}
