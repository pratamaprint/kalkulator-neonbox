package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.WorkshopSettingsEntity
import com.example.domain.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkshopSettingsSheet(
    currentSettings: WorkshopSettingsEntity,
    onDismiss: () -> Unit,
    onSave: (WorkshopSettingsEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var businessName by remember(currentSettings) { mutableStateOf(currentSettings.businessName) }
    var tagline by remember(currentSettings) { mutableStateOf(currentSettings.tagline) }
    var phone by remember(currentSettings) { mutableStateOf(currentSettings.phone) }
    var address by remember(currentSettings) { mutableStateOf(currentSettings.address) }
    var email by remember(currentSettings) { mutableStateOf(currentSettings.email) }
    var bankInfo by remember(currentSettings) { mutableStateOf(currentSettings.bankInfo) }
    var defaultTax by remember(currentSettings) { mutableStateOf(Formatters.decimal(currentSettings.defaultTaxPercent)) }
    var defaultMargin by remember(currentSettings) { mutableStateOf(Formatters.decimal(currentSettings.defaultMarginPercent)) }
    var validityDays by remember(currentSettings) { mutableStateOf(currentSettings.quoteValidityDays.toString()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Column {
                        Text(
                            text = "Profil Workshop",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Dipakai pada header PDF & teks penawaran",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                }
            }

            LabeledInputField(
                value = businessName,
                onValueChange = { businessName = it },
                label = "Nama Usaha",
                placeholder = "PRATAMA PRINT"
            )
            LabeledInputField(
                value = tagline,
                onValueChange = { tagline = it },
                label = "Tagline Usaha"
            )
            LabeledInputField(
                value = phone,
                onValueChange = { phone = it },
                label = "No. Telepon / WhatsApp Workshop",
                keyboardType = KeyboardType.Phone
            )
            LabeledInputField(
                value = address,
                onValueChange = { address = it },
                label = "Alamat Workshop",
                singleLine = false
            )
            LabeledInputField(
                value = email,
                onValueChange = { email = it },
                label = "Email Usaha",
                keyboardType = KeyboardType.Email
            )
            LabeledInputField(
                value = bankInfo,
                onValueChange = { bankInfo = it },
                label = "Info Rekening Pembayaran"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LabeledInputField(
                    value = defaultMargin,
                    onValueChange = { defaultMargin = it },
                    label = "Margin Default",
                    suffixText = "%",
                    keyboardType = KeyboardType.Decimal,
                    useMonoFont = true,
                    modifier = Modifier.weight(1f)
                )
                LabeledInputField(
                    value = defaultTax,
                    onValueChange = { defaultTax = it },
                    label = "PPN Default",
                    suffixText = "%",
                    keyboardType = KeyboardType.Decimal,
                    useMonoFont = true,
                    modifier = Modifier.weight(1f)
                )
            }

            LabeledInputField(
                value = validityDays,
                onValueChange = { validityDays = it.filter(Char::isDigit) },
                label = "Masa Berlaku Penawaran",
                suffixText = "hari",
                keyboardType = KeyboardType.Number,
                useMonoFont = true
            )

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    onSave(
                        currentSettings.copy(
                            businessName = businessName.trim().ifBlank { "PRATAMA PRINT" },
                            tagline = tagline.trim().ifBlank { "Spesialis Neon Box, Reklame & Digital Printing" },
                            phone = phone.trim(),
                            address = address.trim(),
                            email = email.trim(),
                            bankInfo = bankInfo.trim(),
                            defaultMarginPercent = Formatters.parseFlexibleDouble(defaultMargin, 30.0).coerceIn(0.0, 500.0),
                            defaultTaxPercent = Formatters.parseFlexibleDouble(defaultTax, 11.0).coerceIn(0.0, 50.0),
                            quoteValidityDays = Formatters.parseFlexibleLong(validityDays, 14L).toInt().coerceIn(1, 365)
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_workshop_settings_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.height(0.dp).padding(start = 8.dp))
                Text("Simpan Profil Workshop")
            }
        }
    }
}
