package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppConfig
import com.example.data.model.EmiCalculator
import com.example.data.model.LoanApplication
import com.example.data.model.LoanProduct
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyIllustrationCard
import com.example.ui.components.ErrorPane
import com.example.ui.components.GatewayBadge
import com.example.ui.components.LoadingPane
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBdt
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BkashPink
import com.example.ui.theme.NagadOrange
import kotlin.math.roundToLong

@Composable
fun LoansScreen(
    appConfigState: UiState<AppConfig>,
    productsState: UiState<List<LoanProduct>>,
    profileState: UiState<UserProfile?>,
    loansState: UiState<List<LoanApplication>>,
    preselectedProduct: LoanProduct?,
    isBusy: Boolean,
    onClearPreselected: () -> Unit,
    onSubmitLoan: (LoanApplication, onSuccess: () -> Unit) -> Unit,
    onCancelLoan: (String) -> Unit,
    onPayLoan: (LoanApplication) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(preselectedProduct) {
        if (preselectedProduct != null) {
            selectedTab = 0
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Apply Loan") },
                modifier = Modifier.testTag("loans_tab_apply")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("My Loans") },
                modifier = Modifier.testTag("loans_tab_history")
            )
        }

        if (selectedTab == 0) {
            ApplyLoanTab(
                appConfigState = appConfigState,
                productsState = productsState,
                profile = (profileState as? UiState.Success)?.data,
                preselectedProduct = preselectedProduct,
                isBusy = isBusy,
                onClearPreselected = onClearPreselected,
                onSubmitLoan = { loan ->
                    onSubmitLoan(loan) { selectedTab = 1 }
                }
            )
        } else {
            MyLoansTab(
                loansState = loansState,
                isBusy = isBusy,
                onCancelLoan = onCancelLoan,
                onPayLoan = onPayLoan
            )
        }
    }
}

@Composable
private fun ApplyLoanTab(
    appConfigState: UiState<AppConfig>,
    productsState: UiState<List<LoanProduct>>,
    profile: UserProfile?,
    preselectedProduct: LoanProduct?,
    isBusy: Boolean,
    onClearPreselected: () -> Unit,
    onSubmitLoan: (LoanApplication) -> Unit
) {
    val config = (appConfigState as? UiState.Success)?.data ?: AppConfig()

    when (productsState) {
        is UiState.Loading -> LoadingPane("Loading loan packages...")
        is UiState.Error -> ErrorPane(productsState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val activeProducts = productsState.data.filter { it.active }
            if (activeProducts.isEmpty()) {
                EmptyIllustrationCard(
                    drawableRes = R.drawable.img_empty_loans,
                    title = "No loan packages available",
                    subtitle = "Admin needs to publish at least one loan package before applications can be submitted."
                )
                return
            }

            var selectedProduct by remember(activeProducts, preselectedProduct) {
                mutableStateOf(
                    activeProducts.firstOrNull { it.id == preselectedProduct?.id } ?: activeProducts.first()
                )
            }

            var amountSlider by remember(selectedProduct.id) {
                mutableFloatStateOf(
                    ((selectedProduct.minAmount + selectedProduct.maxAmount) / 2f)
                        .coerceIn(selectedProduct.minAmount.toFloat(), selectedProduct.maxAmount.toFloat())
                )
            }
            var tenureSlider by remember(selectedProduct.id) {
                mutableFloatStateOf(selectedProduct.minTenureMonths.toFloat())
            }

            var applicantName by remember(profile?.fullName) { mutableStateOf(profile?.fullName.orEmpty()) }
            var applicantPhone by remember(profile?.phone) { mutableStateOf(profile?.phone.orEmpty()) }
            var purpose by remember { mutableStateOf("") }
            var walletMethod by remember(profile?.preferredWallet) {
                mutableStateOf(profile?.preferredWallet ?: if (config.bkashEnabled) "bkash" else "nagad")
            }
            var walletNumber by remember(profile?.walletNumber, profile?.phone) {
                mutableStateOf(profile?.walletNumber?.ifBlank { profile.phone }.orEmpty())
            }
            var formError by remember { mutableStateOf<String?>(null) }

            val principal = ((amountSlider / 500f).roundToLong() * 500L)
                .coerceIn(selectedProduct.minAmount, selectedProduct.maxAmount)
            val tenure = tenureSlider.roundToLong()
                .coerceIn(selectedProduct.minTenureMonths, selectedProduct.maxTenureMonths)
                .toInt()
            val emi = remember(principal, tenure, selectedProduct) {
                EmiCalculator.calculate(
                    principal = principal,
                    annualInterestRatePercent = selectedProduct.interestRateAnnual,
                    tenureMonths = tenure,
                    processingFeePercent = selectedProduct.processingFeePercent
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "Select Loan Package",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(activeProducts, key = { it.id }) { product ->
                            FilterChip(
                                selected = selectedProduct.id == product.id,
                                onClick = {
                                    selectedProduct = product
                                    onClearPreselected()
                                },
                                label = { Text(product.title) }
                            )
                        }
                    }
                }

                // Live EMI Calculator Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Calculate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Live EMI Calculator",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Loan Amount", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    formatBdt(principal),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = amountSlider,
                                onValueChange = { amountSlider = it },
                                valueRange = selectedProduct.minAmount.toFloat()..selectedProduct.maxAmount.toFloat(),
                                enabled = selectedProduct.maxAmount > selectedProduct.minAmount
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tenure (মেয়াদ)", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "$tenure Months",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = tenureSlider,
                                onValueChange = { tenureSlider = it },
                                valueRange = selectedProduct.minTenureMonths.toFloat()..selectedProduct.maxTenureMonths.toFloat(),
                                enabled = selectedProduct.maxTenureMonths > selectedProduct.minTenureMonths
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Monthly EMI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatBdt(emi.monthlyEmi), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Total Payable", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatBdt(emi.totalPayable), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Interest (${selectedProduct.interestRateAnnual}%/yr)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatBdt(emi.totalInterest), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Processing Fee (${selectedProduct.processingFeePercent}%)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatBdt(emi.processingFee), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Estimated Disbursal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatBdt(emi.netDisbursal), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                // Applicant & Disbursement Form
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Applicant & Payout Details",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedTextField(
                                value = applicantName,
                                onValueChange = { applicantName = it },
                                label = { Text("Full Name (পূর্ণ নাম)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("loan_name_input")
                            )
                            OutlinedTextField(
                                value = applicantPhone,
                                onValueChange = { applicantPhone = it },
                                label = { Text("Contact Phone (মোবাইল নম্বর)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("loan_phone_input")
                            )
                            OutlinedTextField(
                                value = purpose,
                                onValueChange = { purpose = it },
                                label = { Text("Loan Purpose (লোনের উদ্দেশ্য)") },
                                minLines = 2,
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth().testTag("loan_purpose_input")
                            )

                            Text(
                                text = "Disbursement Method (টাকা গ্রহণের মাধ্যম)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GatewaySelectCard(
                                    label = "bKash",
                                    selected = walletMethod == "bkash",
                                    accent = BkashPink,
                                    enabled = config.bkashEnabled,
                                    onClick = { walletMethod = "bkash" },
                                    modifier = Modifier.weight(1f)
                                )
                                GatewaySelectCard(
                                    label = "Nagad",
                                    selected = walletMethod == "nagad",
                                    accent = NagadOrange,
                                    enabled = config.nagadEnabled,
                                    onClick = { walletMethod = "nagad" },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = walletNumber,
                                onValueChange = { walletNumber = it },
                                label = { Text("${if (walletMethod == "nagad") "Nagad" else "bKash"} Account Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("loan_wallet_input")
                            )

                            if (formError != null) {
                                ErrorPane(formError!!)
                            }

                            Button(
                                onClick = {
                                    when {
                                        config.maintenanceEnabled -> formError = "Applications are paused during maintenance."
                                        applicantName.trim().length < 2 -> formError = "Please enter your full name."
                                        applicantPhone.trim().length < 6 -> formError = "Please enter a valid contact phone number."
                                        purpose.trim().length < 2 -> formError = "Please describe the loan purpose."
                                        walletNumber.trim().length < 6 -> formError = "Please enter your bKash/Nagad wallet number."
                                        else -> {
                                            formError = null
                                            onSubmitLoan(
                                                LoanApplication(
                                                    applicantName = applicantName.trim(),
                                                    applicantPhone = applicantPhone.trim(),
                                                    productId = selectedProduct.id,
                                                    productTitle = selectedProduct.title,
                                                    principalAmount = principal,
                                                    interestRateAnnual = selectedProduct.interestRateAnnual,
                                                    tenureMonths = tenure.toLong(),
                                                    processingFee = emi.processingFee,
                                                    monthlyEmi = emi.monthlyEmi,
                                                    totalPayable = emi.totalPayable,
                                                    paidAmount = 0L,
                                                    remainingAmount = emi.totalPayable,
                                                    purpose = purpose.trim(),
                                                    disbursementMethod = walletMethod,
                                                    disbursementNumber = walletNumber.trim()
                                                )
                                            )
                                        }
                                    }
                                },
                                enabled = !isBusy && !config.maintenanceEnabled,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("submit_loan_button")
                            ) {
                                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isBusy) "Submitting..." else "Submit Loan Application")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyLoansTab(
    loansState: UiState<List<LoanApplication>>,
    isBusy: Boolean,
    onCancelLoan: (String) -> Unit,
    onPayLoan: (LoanApplication) -> Unit
) {
    when (loansState) {
        is UiState.Loading -> LoadingPane("Loading your applications...")
        is UiState.Error -> ErrorPane(loansState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val loans = loansState.data
            if (loans.isEmpty()) {
                EmptyIllustrationCard(
                    drawableRes = R.drawable.img_empty_loans,
                    title = "No loan applications yet",
                    subtitle = "Choose a package in Apply Loan to calculate your EMI and submit your first application."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(loans, key = { it.id }) { loan ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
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
                                    Text(
                                        text = loan.productTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusBadge(status = loan.status)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    GatewayBadge(gateway = loan.disbursementMethod)
                                    Text(
                                        text = loan.disbursementNumber,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Principal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatBdt(loan.principalAmount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Column {
                                        Text("EMI (${loan.tenureMonths}m)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatBdt(loan.monthlyEmi), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Remaining", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatBdt(loan.remainingAmount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Purpose: ${loan.purpose}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Applied: ${formatTimestamp(loan.createdAt)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!loan.trxRef.isNullOrBlank()) {
                                    Text(
                                        text = "Disbursal Ref: ${loan.trxRef}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (!loan.adminNote.isNullOrBlank()) {
                                    Text(
                                        text = "Admin Note: ${loan.adminNote}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (loan.status == "pending") {
                                        OutlinedButton(
                                            onClick = { onCancelLoan(loan.id) },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(Icons.Rounded.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Cancel")
                                        }
                                    }
                                    if (loan.status == "disbursed" && loan.remainingAmount > 0L) {
                                        Button(
                                            onClick = { onPayLoan(loan) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Pay Installment")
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
}

@Composable
fun GatewaySelectCard(
    label: String,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            if (!enabled) {
                Spacer(modifier = Modifier.width(4.dp))
                Text("(Off)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
