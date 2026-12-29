package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppConfig
import com.example.data.model.LoanApplication
import com.example.data.model.PaymentTransaction
import com.example.data.model.UiState
import com.example.ui.components.EmptyIllustrationCard
import com.example.ui.components.ErrorPane
import com.example.ui.components.GatewayBadge
import com.example.ui.components.LoadingPane
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBdt
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BkashPink
import com.example.ui.theme.NagadOrange

@Composable
fun PaymentsScreen(
    appConfigState: UiState<AppConfig>,
    loansState: UiState<List<LoanApplication>>,
    paymentsState: UiState<List<PaymentTransaction>>,
    preselectedLoan: LoanApplication?,
    isBusy: Boolean,
    isBkashApiConfigured: Boolean,
    isNagadApiConfigured: Boolean,
    onInitiateGateway: (loan: LoanApplication, gateway: String, amount: Long, payerPhone: String, config: AppConfig) -> Unit,
    onSubmitManualTrx: (loan: LoanApplication, gateway: String, amount: Long, senderNumber: String, trxId: String, onSuccess: () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(preselectedLoan) {
        if (preselectedLoan != null) selectedTab = 0
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Pay EMI") },
                modifier = Modifier.testTag("payments_tab_pay")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("History") },
                modifier = Modifier.testTag("payments_tab_history")
            )
        }

        if (selectedTab == 0) {
            MakePaymentTab(
                config = (appConfigState as? UiState.Success)?.data ?: AppConfig(),
                loansState = loansState,
                preselectedLoan = preselectedLoan,
                isBusy = isBusy,
                isBkashApiConfigured = isBkashApiConfigured,
                isNagadApiConfigured = isNagadApiConfigured,
                onInitiateGateway = onInitiateGateway,
                onSubmitManualTrx = { loan, gw, amt, sender, trx ->
                    onSubmitManualTrx(loan, gw, amt, sender, trx) { selectedTab = 1 }
                },
                onShowMessage = onShowMessage
            )
        } else {
            PaymentHistoryTab(paymentsState = paymentsState)
        }
    }
}

@Composable
private fun MakePaymentTab(
    config: AppConfig,
    loansState: UiState<List<LoanApplication>>,
    preselectedLoan: LoanApplication?,
    isBusy: Boolean,
    isBkashApiConfigured: Boolean,
    isNagadApiConfigured: Boolean,
    onInitiateGateway: (LoanApplication, String, Long, String, AppConfig) -> Unit,
    onSubmitManualTrx: (LoanApplication, String, Long, String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    when (loansState) {
        is UiState.Loading -> LoadingPane("Loading payable loans...")
        is UiState.Error -> ErrorPane(loansState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val payableLoans = loansState.data.filter {
                (it.status == "disbursed" || it.status == "approved") && it.remainingAmount > 0L
            }
            if (payableLoans.isEmpty()) {
                EmptyIllustrationCard(
                    drawableRes = R.drawable.img_empty_loans,
                    title = "No pending repayments",
                    subtitle = "Once a loan is approved or disbursed, you can repay installments securely via bKash or Nagad here."
                )
                return
            }

            var selectedLoan by remember(payableLoans, preselectedLoan) {
                mutableStateOf(
                    payableLoans.firstOrNull { it.id == preselectedLoan?.id } ?: payableLoans.first()
                )
            }
            var selectedGateway by remember(config.bkashEnabled, config.nagadEnabled) {
                mutableStateOf(if (config.bkashEnabled) "bkash" else "nagad")
            }
            var amountText by remember(selectedLoan.id) {
                mutableStateOf(selectedLoan.monthlyEmi.coerceAtMost(selectedLoan.remainingAmount).toString())
            }
            var senderPhone by remember(selectedLoan.id) {
                mutableStateOf(selectedLoan.disbursementNumber)
            }
            var trxId by remember { mutableStateOf("") }
            var formError by remember { mutableStateOf<String?>(null) }

            val isNagad = selectedGateway == "nagad"
            val accent = if (isNagad) NagadOrange else BkashPink
            val gatewayEnabled = if (isNagad) config.nagadEnabled else config.bkashEnabled
            val merchantNumber = if (isNagad) config.nagadMerchantNumber else config.bkashMerchantNumber
            val apiConfigured = if (isNagad) isNagadApiConfigured else isBkashApiConfigured
            val gatewayMode = if (isNagad) config.nagadMode else config.bkashMode

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "Select Loan to Repay",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(payableLoans, key = { it.id }) { loan ->
                            FilterChip(
                                selected = selectedLoan.id == loan.id,
                                onClick = { selectedLoan = loan },
                                label = { Text("${loan.productTitle} • ${formatBdt(loan.remainingAmount)}") }
                            )
                        }
                    }
                }

                // Gateway Selector Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Payment Gateway",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = accent.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (apiConfigured) "API • ${gatewayMode.uppercase()}" else "DIRECT MERCHANT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GatewaySelectCard(
                                    label = "bKash",
                                    selected = selectedGateway == "bkash",
                                    accent = BkashPink,
                                    enabled = config.bkashEnabled,
                                    onClick = { selectedGateway = "bkash" },
                                    modifier = Modifier.weight(1f)
                                )
                                GatewaySelectCard(
                                    label = "Nagad",
                                    selected = selectedGateway == "nagad",
                                    accent = NagadOrange,
                                    enabled = config.nagadEnabled,
                                    onClick = { selectedGateway = "nagad" },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (!gatewayEnabled) {
                                ErrorPane("${if (isNagad) "Nagad" else "bKash"} is currently disabled by Admin.")
                            } else {
                                // Live Merchant Number Display
                                Surface(
                                    color = accent.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${if (isNagad) "Nagad" else "bKash"} Merchant / Agent Number",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = merchantNumber.ifBlank { "Set in Admin Panel → Settings" },
                                                style = MaterialTheme.typography.titleMedium,
                                                color = accent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (merchantNumber.isNotBlank()) {
                                            IconButton(
                                                onClick = {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    clipboard.setPrimaryClip(ClipData.newPlainText("Merchant Number", merchantNumber))
                                                    onShowMessage("Copied $merchantNumber")
                                                },
                                                modifier = Modifier.testTag("copy_merchant_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ContentCopy,
                                                    contentDescription = "Copy merchant number",
                                                    tint = accent
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Remaining Balance", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatBdt(selectedLoan.remainingAmount), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }

                                OutlinedTextField(
                                    value = amountText,
                                    onValueChange = { amountText = it.filter(Char::isDigit) },
                                    label = { Text("Payment Amount (৳ BDT)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("payment_amount_input")
                                )

                                OutlinedTextField(
                                    value = senderPhone,
                                    onValueChange = { senderPhone = it },
                                    label = { Text("Your ${if (isNagad) "Nagad" else "bKash"} Number") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("payment_sender_input")
                                )

                                // Option 1: Real Gateway API Checkout (when configured)
                                OutlinedButton(
                                    onClick = {
                                        val amount = amountText.toLongOrNull() ?: 0L
                                        when {
                                            amount <= 0L -> formError = "Enter a valid amount."
                                            senderPhone.trim().length < 6 -> formError = "Enter your mobile wallet number."
                                            else -> {
                                                formError = null
                                                onInitiateGateway(selectedLoan, selectedGateway, amount, senderPhone.trim(), config)
                                            }
                                        }
                                    },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("gateway_api_checkout_button")
                                ) {
                                    Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (apiConfigured) "Pay Online via ${if (isNagad) "Nagad" else "bKash"} API"
                                        else "Check ${if (isNagad) "Nagad" else "bKash"} API Gateway"
                                    )
                                }

                                HorizontalDivider()

                                Text(
                                    text = "Direct Merchant Payment Verification (TrxID)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "বিকাশ/নগদে উপরের মার্চেন্ট নম্বরে টাকা পাঠিয়ে নিচে আপনার Transaction ID (TrxID) লিখুন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedTextField(
                                    value = trxId,
                                    onValueChange = { trxId = it },
                                    label = { Text("${if (isNagad) "Nagad" else "bKash"} TrxID") },
                                    placeholder = { Text("e.g. BL8A92KLPQ") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("payment_trxid_input")
                                )

                                if (formError != null) {
                                    ErrorPane(formError!!)
                                }

                                Button(
                                    onClick = {
                                        val amount = amountText.toLongOrNull() ?: 0L
                                        when {
                                            amount <= 0L -> formError = "Enter a valid payment amount."
                                            amount > selectedLoan.remainingAmount -> formError = "Amount cannot exceed remaining balance (${formatBdt(selectedLoan.remainingAmount)})."
                                            senderPhone.trim().length < 6 -> formError = "Enter the sender wallet number."
                                            trxId.trim().length < 4 -> formError = "Enter a valid ${if (isNagad) "Nagad" else "bKash"} TrxID."
                                            else -> {
                                                formError = null
                                                onSubmitManualTrx(
                                                    selectedLoan,
                                                    selectedGateway,
                                                    amount,
                                                    senderPhone.trim(),
                                                    trxId.trim()
                                                )
                                            }
                                        }
                                    },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("submit_trx_payment_button")
                                ) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (isBusy) "Submitting..." else "Submit ${if (isNagad) "Nagad" else "bKash"} Payment")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentHistoryTab(paymentsState: UiState<List<PaymentTransaction>>) {
    when (paymentsState) {
        is UiState.Loading -> LoadingPane("Loading payment history...")
        is UiState.Error -> ErrorPane(paymentsState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val payments = paymentsState.data
            if (payments.isEmpty()) {
                EmptyIllustrationCard(
                    drawableRes = R.drawable.img_empty_loans,
                    title = "No payment transactions yet",
                    subtitle = "Your bKash and Nagad repayments and gateway receipts will appear here."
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
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GatewayBadge(gateway = tx.gateway)
                                    StatusBadge(status = tx.status)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = formatBdt(tx.amount),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = tx.gatewayMode.replace("_", " ").uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                if (tx.trxId.isNotBlank()) {
                                    Text("TrxID: ${tx.trxId}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                }
                                if (tx.gatewayPaymentId.isNotBlank()) {
                                    Text("Payment ID: ${tx.gatewayPaymentId}", style = MaterialTheme.typography.bodySmall)
                                }
                                Text("From: ${tx.senderNumber}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatTimestamp(tx.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (!tx.adminNote.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Note: ${tx.adminNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
