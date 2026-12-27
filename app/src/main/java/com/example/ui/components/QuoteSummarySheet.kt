package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.Formatters
import com.example.domain.QuoteCalculation
import com.example.domain.QuoteDraft
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PratamaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteSummarySheet(
    draft: QuoteDraft,
    calc: QuoteCalculation,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onShareText: (includeInternal: Boolean) -> Unit,
    onShareWhatsApp: (includeInternal: Boolean) -> Unit,
    onSharePdf: (includeInternal: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var includeInternalOnExport by remember { mutableStateOf(false) }
    val accents = PratamaTheme.accents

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Rincian Penawaran",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = if (calc.isPerCm) {
                            "${calc.productName} • ${Formatters.decimal(calc.letterHeightCm)} cm × ${calc.letterCount} huruf • ${calc.quantity} set"
                        } else {
                            "${calc.productName} • ${Formatters.decimal(calc.widthMeters)}×${Formatters.decimal(calc.heightMeters)} m • ${calc.quantity} unit"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                }
            }

            // Hero total box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(accents.ledgerCard)
                    .border(1.dp, accents.ledgerCardBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "TOTAL PENAWARAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberGlow,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = Formatters.rupiah(calc.grandTotal),
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "HPP: ${Formatters.rupiah(calc.productionCost)}",
                        fontFamily = JetBrainsMono,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFCBD5E1)
                    )
                    Text(
                        text = "Laba: ${Formatters.rupiah(calc.estimatedProfit)}",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (calc.isLoss) Color(0xFFF87171) else Color(0xFF34D399)
                    )
                }
                if (calc.quantity > 1) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Harga per unit: ${Formatters.rupiah(calc.pricePerUnit)}",
                        fontFamily = JetBrainsMono,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            if (calc.isLoss) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(accents.lossContainer)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = accents.loss
                    )
                    Text(
                        text = "Diskon melebihi margin keuntungan! Estimasi penawaran ini rugi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = accents.loss,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Customer preview
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Pelanggan: ${draft.customerName.ifBlank { "Pelanggan Umum" }}",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = if (calc.includeThicknessFactor) {
                        "WA: ${draft.customerWhatsapp.ifBlank { "-" }}  •  Tebal: ${calc.thickness}  •  ${calc.finishing}"
                    } else {
                        "WA: ${draft.customerWhatsapp.ifBlank { "-" }}  •  ${calc.finishing}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Cost items
            Column {
                if (calc.includeBaseProductPrice) {
                    LedgerMetricRow(
                        label = if (calc.isPerCm) {
                            "Produk Dasar (${Formatters.decimal(calc.totalCm)} cm)"
                        } else {
                            "Produk Dasar (${Formatters.area(calc.totalArea)})"
                        },
                        value = Formatters.rupiah(calc.baseProductTotal)
                    )
                }
                val activeMaterials = calc.materialLines.filter { it.enabled && it.effectiveQty > 0.0 }
                activeMaterials.forEach { m ->
                    LedgerMetricRow(
                        label = "${m.name} (${Formatters.decimal(m.effectiveQty)} ${m.unitName})",
                        value = Formatters.rupiah(m.subtotal)
                    )
                }
                if (calc.designFee > 0L) {
                    LedgerMetricRow("Biaya Desain", Formatters.rupiah(calc.designFee))
                }
                if (calc.installationFee > 0L) {
                    LedgerMetricRow("Biaya Pemasangan", Formatters.rupiah(calc.installationFee))
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                LedgerMetricRow(
                    label = "Total Biaya Produksi (HPP)",
                    value = Formatters.rupiah(calc.productionCost),
                    bold = true
                )
                LedgerMetricRow(
                    label = "Margin (${Formatters.decimal(calc.marginPercent)}%)",
                    value = "+${Formatters.rupiah(calc.grossProfit)}",
                    valueColor = accents.profit
                )
                if (calc.discountAmount > 0L) {
                    val dTag = if (calc.discountIsPercent) "${Formatters.decimal(calc.discountInput)}%" else "Nominal"
                    LedgerMetricRow(
                        label = "Diskon ($dTag)",
                        value = "-${Formatters.rupiah(calc.discountAmount)}",
                        valueColor = accents.loss
                    )
                }
                LedgerMetricRow(
                    label = "Laba Bersih (Estimasi)",
                    value = Formatters.rupiah(calc.estimatedProfit),
                    valueColor = if (calc.isLoss) accents.loss else accents.profit,
                    bold = true
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                LedgerMetricRow(
                    label = "Subtotal Sebelum Pajak",
                    value = Formatters.rupiah(calc.subtotalBeforeTax)
                )
                if (calc.includeTax) {
                    LedgerMetricRow(
                        label = "PPN (${Formatters.decimal(calc.taxPercent)}%)",
                        value = Formatters.rupiah(calc.taxAmount)
                    )
                }
            }

            // Internal toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sertakan HPP & Laba saat ekspor",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "Nonaktifkan untuk surat penawaran pelanggan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = includeInternalOnExport,
                    onCheckedChange = { includeInternalOnExport = it }
                )
            }

            // Primary Save Button
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sheet_save_quote_button")
            ) {
                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (draft.editingQuoteId != null) "Simpan Perubahan Penawaran" else "Simpan ke Riwayat Lokal")
            }

            // Share Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onShareText(includeInternalOnExport) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sheet_share_text_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Teks")
                }
                Button(
                    onClick = { onShareWhatsApp(includeInternalOnExport) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF16A34A),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(48.dp)
                        .testTag("sheet_share_wa_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WA")
                }
                Button(
                    onClick = { onSharePdf(includeInternalOnExport) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accents.amber,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sheet_share_pdf_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF")
                }
            }
        }
    }
}
