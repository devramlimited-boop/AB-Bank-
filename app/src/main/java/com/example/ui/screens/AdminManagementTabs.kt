package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConfig
import com.example.data.model.LoanCategories
import com.example.data.model.LoanProduct
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.ErrorPane
import com.example.ui.components.LoadingPane
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBdt
import com.example.ui.theme.BkashPink
import com.example.ui.theme.NagadOrange

@Composable
fun AdminProductsTab(
    productsState: UiState<List<LoanProduct>>,
    isBusy: Boolean,
    onSaveProduct: (LoanProduct, onSuccess: () -> Unit) -> Unit,
    onDeleteProduct: (String) -> Unit
) {
    var editingProduct by remember { mutableStateOf<LoanProduct?>(null) }

    when (productsState) {
        is UiState.Loading -> LoadingPane("Loading products...")
        is UiState.Error -> ErrorPane(productsState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val products = productsState.data
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Button(
                        onClick = { editingProduct = LoanProduct() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_add_product_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create New Loan Package")
                    }
                }
                items(products, key = { it.id }) { product ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(product.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${formatBdt(product.minAmount)}–${formatBdt(product.maxAmount)} • ${product.interestRateAnnual}%/yr • ${product.minTenureMonths}-${product.maxTenureMonths}m",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusBadge(if (product.active) "verified" else "rejected")
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(onClick = { editingProduct = product }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit product")
                                }
                                IconButton(onClick = { onDeleteProduct(product.id) }, enabled = !isBusy) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete product", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingProduct?.let { product ->
        var title by remember { mutableStateOf(product.title) }
        var desc by remember { mutableStateOf(product.description) }
        var minAmt by remember { mutableStateOf(product.minAmount.toString()) }
        var maxAmt by remember { mutableStateOf(product.maxAmount.toString()) }
        var rate by remember { mutableStateOf(product.interestRateAnnual.toString()) }
        var fee by remember { mutableStateOf(product.processingFeePercent.toString()) }
        var minT by remember { mutableStateOf(product.minTenureMonths.toString()) }
        var maxT by remember { mutableStateOf(product.maxTenureMonths.toString()) }
        var category by remember { mutableStateOf(product.category) }
        var active by remember { mutableStateOf(product.active) }
        var sortOrder by remember { mutableStateOf(product.sortOrder.toString()) }

        AlertDialog(
            onDismissRequest = { editingProduct = null },
            title = { Text(if (product.id.isBlank()) "New Loan Package" else "Edit Loan Package") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, maxLines = 2)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minAmt,
                            onValueChange = { minAmt = it.filter(Char::isDigit) },
                            label = { Text("Min ৳") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maxAmt,
                            onValueChange = { maxAmt = it.filter(Char::isDigit) },
                            label = { Text("Max ৳") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = rate,
                            onValueChange = { rate = it },
                            label = { Text("APR %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = fee,
                            onValueChange = { fee = it },
                            label = { Text("Fee %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minT,
                            onValueChange = { minT = it.filter(Char::isDigit) },
                            label = { Text("Min Mo") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maxT,
                            onValueChange = { maxT = it.filter(Char::isDigit) },
                            label = { Text("Max Mo") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = sortOrder,
                        onValueChange = { sortOrder = it.filter(Char::isDigit) },
                        label = { Text("Sort Order") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LoanCategories.all.take(2).forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LoanCategories.all.drop(2).forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Active & Visible to Borrowers")
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val saved = product.copy(
                        title = title.trim().ifBlank { "Loan Package" },
                        description = desc.trim(),
                        minAmount = minAmt.toLongOrNull() ?: 5000L,
                        maxAmount = maxAmt.toLongOrNull() ?: 50000L,
                        interestRateAnnual = rate.toDoubleOrNull() ?: 12.0,
                        processingFeePercent = fee.toDoubleOrNull() ?: 1.5,
                        minTenureMonths = minT.toLongOrNull() ?: 3L,
                        maxTenureMonths = maxT.toLongOrNull() ?: 12L,
                        category = category,
                        active = active,
                        sortOrder = sortOrder.toLongOrNull() ?: 1L
                    )
                    onSaveProduct(saved) { editingProduct = null }
                }) { Text("Save Live") }
            },
            dismissButton = { TextButton(onClick = { editingProduct = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminUsersTab(
    usersState: UiState<List<UserProfile>>,
    isBusy: Boolean,
    onUpdateUser: (String, String, Long) -> Unit
) {
    var editingUser by remember { mutableStateOf<UserProfile?>(null) }

    when (usersState) {
        is UiState.Loading -> LoadingPane("Loading borrowers...")
        is UiState.Error -> ErrorPane(usersState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val users = usersState.data
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(users, key = { it.userId.ifBlank { it.id } }) { user ->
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
                                Text(user.fullName.ifBlank { user.email }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                StatusBadge(user.kycStatus)
                            }
                            Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("NID: ${user.nidNumber.ifBlank { "—" }} • Phone: ${user.phone.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                            Text("Limit: ${formatBdt(user.creditLimit)} • Borrowed: ${formatBdt(user.totalBorrowed)} • Repaid: ${formatBdt(user.totalRepaid)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Button(
                                onClick = { editingUser = user },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Manage KYC & Credit Limit") }
                        }
                    }
                }
            }
        }
    }

    editingUser?.let { user ->
        var kyc by remember { mutableStateOf(user.kycStatus) }
        var limit by remember { mutableStateOf(user.creditLimit.toString()) }
        AlertDialog(
            onDismissRequest = { editingUser = null },
            title = { Text("Manage ${user.fullName.ifBlank { "Borrower" }}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("pending", "verified", "rejected").forEach { st ->
                            FilterChip(selected = kyc == st, onClick = { kyc = st }, label = { Text(st) })
                        }
                    }
                    OutlinedTextField(
                        value = limit,
                        onValueChange = { limit = it.filter(Char::isDigit) },
                        label = { Text("Approved Credit Limit (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateUser(user.userId.ifBlank { user.id }, kyc, limit.toLongOrNull() ?: 0L)
                    editingUser = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingUser = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminSettingsTab(
    appConfigState: UiState<AppConfig>,
    isBusy: Boolean,
    isBkashApiConfigured: Boolean,
    isNagadApiConfigured: Boolean,
    onSaveConfig: (AppConfig) -> Unit
) {
    val config = (appConfigState as? UiState.Success)?.data ?: AppConfig()
    var appName by remember(config.updatedAt, config.appName) { mutableStateOf(config.appName) }
    var tagline by remember(config.updatedAt, config.tagline) { mutableStateOf(config.tagline) }
    var notice by remember(config.updatedAt, config.noticeBanner) { mutableStateOf(config.noticeBanner) }
    var maintenance by remember(config.updatedAt, config.maintenanceEnabled) { mutableStateOf(config.maintenanceEnabled) }
    var supportPhone by remember(config.updatedAt, config.supportPhone) { mutableStateOf(config.supportPhone) }
    var supportEmail by remember(config.updatedAt, config.supportEmail) { mutableStateOf(config.supportEmail) }
    var processingFee by remember(config.updatedAt, config.processingFeePercent) { mutableStateOf(config.processingFeePercent.toString()) }
    var lateFee by remember(config.updatedAt, config.lateFeePercent) { mutableStateOf(config.lateFeePercent.toString()) }

    var bkashEnabled by remember(config.updatedAt, config.bkashEnabled) { mutableStateOf(config.bkashEnabled) }
    var bkashNumber by remember(config.updatedAt, config.bkashMerchantNumber) { mutableStateOf(config.bkashMerchantNumber) }
    var bkashMode by remember(config.updatedAt, config.bkashMode) { mutableStateOf(config.bkashMode) }
    var bkashProxyUrl by remember(config.updatedAt, config.bkashCallbackBaseUrl) { mutableStateOf(config.bkashCallbackBaseUrl) }

    var nagadEnabled by remember(config.updatedAt, config.nagadEnabled) { mutableStateOf(config.nagadEnabled) }
    var nagadNumber by remember(config.updatedAt, config.nagadMerchantNumber) { mutableStateOf(config.nagadMerchantNumber) }
    var nagadMode by remember(config.updatedAt, config.nagadMode) { mutableStateOf(config.nagadMode) }
    var nagadProxyUrl by remember(config.updatedAt, config.nagadCallbackBaseUrl) { mutableStateOf(config.nagadCallbackBaseUrl) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("App Branding & Global Rules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = appName, onValueChange = { appName = it }, label = { Text("App Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notice, onValueChange = { notice = it }, label = { Text("Home Notice Banner") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = supportPhone, onValueChange = { supportPhone = it }, label = { Text("Support Phone") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = supportEmail, onValueChange = { supportEmail = it }, label = { Text("Support Email") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = processingFee,
                            onValueChange = { processingFee = it },
                            label = { Text("Default Fee %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lateFee,
                            onValueChange = { lateFee = it },
                            label = { Text("Late Fee %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Maintenance Mode (Pause new loans)")
                        Switch(checked = maintenance, onCheckedChange = { maintenance = it })
                    }
                }
            }
        }

        // bKash Gateway Controls
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("bKash Gateway Settings", style = MaterialTheme.typography.titleMedium, color = BkashPink, fontWeight = FontWeight.Bold)
                            Text(
                                if (isBkashApiConfigured) "API Credentials Ready" else "Direct Merchant TrxID Mode",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = bkashEnabled, onCheckedChange = { bkashEnabled = it })
                    }
                    OutlinedTextField(
                        value = bkashNumber,
                        onValueChange = { bkashNumber = it },
                        label = { Text("bKash Merchant / Agent Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = bkashMode == "sandbox", onClick = { bkashMode = "sandbox" }, label = { Text("Sandbox") })
                        FilterChip(selected = bkashMode == "live", onClick = { bkashMode = "live" }, label = { Text("Live") })
                    }
                    OutlinedTextField(
                        value = bkashProxyUrl,
                        onValueChange = { bkashProxyUrl = it },
                        label = { Text("Optional HTTPS Backend Proxy URL") },
                        placeholder = { Text("https://your-server.example/api/") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Nagad Gateway Controls
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Nagad Gateway Settings", style = MaterialTheme.typography.titleMedium, color = NagadOrange, fontWeight = FontWeight.Bold)
                            Text(
                                if (isNagadApiConfigured) "Proxy/API Ready" else "Direct Merchant TrxID Mode",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = nagadEnabled, onCheckedChange = { nagadEnabled = it })
                    }
                    OutlinedTextField(
                        value = nagadNumber,
                        onValueChange = { nagadNumber = it },
                        label = { Text("Nagad Merchant / Agent Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = nagadMode == "sandbox", onClick = { nagadMode = "sandbox" }, label = { Text("Sandbox") })
                        FilterChip(selected = nagadMode == "live", onClick = { nagadMode = "live" }, label = { Text("Live") })
                    }
                    OutlinedTextField(
                        value = nagadProxyUrl,
                        onValueChange = { nagadProxyUrl = it },
                        label = { Text("Optional HTTPS Backend Proxy URL") },
                        placeholder = { Text("https://your-server.example/api/") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    onSaveConfig(
                        config.copy(
                            appName = appName,
                            tagline = tagline,
                            noticeBanner = notice,
                            maintenanceEnabled = maintenance,
                            supportPhone = supportPhone,
                            supportEmail = supportEmail,
                            processingFeePercent = processingFee.toDoubleOrNull() ?: 1.5,
                            lateFeePercent = lateFee.toDoubleOrNull() ?: 2.0,
                            bkashEnabled = bkashEnabled,
                            bkashMerchantNumber = bkashNumber,
                            bkashMode = bkashMode,
                            bkashCallbackBaseUrl = bkashProxyUrl,
                            nagadEnabled = nagadEnabled,
                            nagadMerchantNumber = nagadNumber,
                            nagadMode = nagadMode,
                            nagadCallbackBaseUrl = nagadProxyUrl
                        )
                    )
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("admin_save_settings_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isBusy) "Saving..." else "Save All Settings Live")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
