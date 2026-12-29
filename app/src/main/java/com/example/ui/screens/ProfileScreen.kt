package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConfig
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.ErrorPane
import com.example.ui.components.LoadingPane
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBdt
import com.example.ui.theme.BkashPink
import com.example.ui.theme.NagadOrange

@Composable
fun ProfileScreen(
    appConfigState: UiState<AppConfig>,
    profileState: UiState<UserProfile?>,
    userEmail: String,
    isAdmin: Boolean,
    isBusy: Boolean,
    onSaveProfile: (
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
    ) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit
) {
    val config = (appConfigState as? UiState.Success)?.data ?: AppConfig()

    when (profileState) {
        is UiState.Loading -> LoadingPane("Loading profile...")
        is UiState.Error -> ErrorPane(profileState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val profile = profileState.data ?: UserProfile(email = userEmail)
            var fullName by remember(profile.updatedAt, profile.fullName) { mutableStateOf(profile.fullName) }
            var phone by remember(profile.updatedAt, profile.phone) { mutableStateOf(profile.phone) }
            var nid by remember(profile.updatedAt, profile.nidNumber) { mutableStateOf(profile.nidNumber) }
            var occupation by remember(profile.updatedAt, profile.occupation) { mutableStateOf(profile.occupation) }
            var income by remember(profile.updatedAt, profile.monthlyIncome) {
                mutableStateOf(if (profile.monthlyIncome > 0L) profile.monthlyIncome.toString() else "")
            }
            var address by remember(profile.updatedAt, profile.address) { mutableStateOf(profile.address) }
            var preferredWallet by remember(profile.updatedAt, profile.preferredWallet) {
                mutableStateOf(profile.preferredWallet.ifBlank { "bkash" })
            }
            var walletNumber by remember(profile.updatedAt, profile.walletNumber) { mutableStateOf(profile.walletNumber) }
            val isVerified = profile.kycStatus == "verified"

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Account Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "User avatar",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.fullName.ifBlank { userEmail.substringBefore("@") },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(status = profile.kycStatus)
                                    Text(
                                        text = "Limit: ${formatBdt(profile.creditLimit)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Admin Panel Launcher (Visible ONLY to verified admins)
                if (isAdmin) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Admin Control Panel",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Manage loans, bKash/Nagad, products & app settings",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = onOpenAdminPanel,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.onPrimary,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("open_admin_panel_button")
                                ) {
                                    Text("Open")
                                }
                            }
                        }
                    }
                }

                // KYC & Wallet Form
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
                                text = "KYC & Wallet Verification",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (isVerified) {
                                Text(
                                    text = "Your identity is verified. Name & NID are locked; you may update contact/wallet details.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full Name (as on NID)") },
                                enabled = !isVerified,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Mobile Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = nid,
                                onValueChange = { nid = it },
                                label = { Text("NID Number (জাতীয় পরিচয়পত্র)") },
                                enabled = !isVerified,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = occupation,
                                onValueChange = { occupation = it },
                                label = { Text("Occupation (পেশা)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = income,
                                onValueChange = { income = it.filter(Char::isDigit) },
                                label = { Text("Monthly Income (৳)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = { Text("Present Address") },
                                maxLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("Preferred Payout Wallet", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                GatewaySelectCard(
                                    label = "bKash",
                                    selected = preferredWallet == "bkash",
                                    accent = BkashPink,
                                    enabled = true,
                                    onClick = { preferredWallet = "bkash" },
                                    modifier = Modifier.weight(1f)
                                )
                                GatewaySelectCard(
                                    label = "Nagad",
                                    selected = preferredWallet == "nagad",
                                    accent = NagadOrange,
                                    enabled = true,
                                    onClick = { preferredWallet = "nagad" },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = walletNumber,
                                onValueChange = { walletNumber = it },
                                label = { Text("Preferred Wallet Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        onSaveProfile(
                                            profile, fullName, phone, nid, occupation,
                                            income.toLongOrNull() ?: 0L, address, preferredWallet, walletNumber, false
                                        )
                                    },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("save_profile_button")
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save")
                                }
                                if (!isVerified) {
                                    Button(
                                        onClick = {
                                            onSaveProfile(
                                                profile, fullName, phone, nid, occupation,
                                                income.toLongOrNull() ?: 0L, address, preferredWallet, walletNumber, true
                                            )
                                        },
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).testTag("submit_kyc_button")
                                    ) {
                                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Submit KYC")
                                    }
                                }
                            }
                        }
                    }
                }

                // Live Support Info (controlled by Admin)
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Customer Support", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (config.supportPhone.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(config.supportPhone, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            if (config.supportEmail.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(config.supportEmail, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                // Sign Out
                item {
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
