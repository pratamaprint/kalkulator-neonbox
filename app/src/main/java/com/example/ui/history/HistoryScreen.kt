package com.example.ui.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.QuotationEntity
import com.example.domain.Formatters
import com.example.domain.MaterialsJsonCodec
import com.example.domain.QuotationStatus
import com.example.ui.components.LedgerMetricRow
import com.example.ui.components.SelectablePillChip
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PratamaTheme

@Composable
fun HistoryScreen(
    quotations: List<QuotationEntity>,
    onEdit: (QuotationEntity) -> Unit,
    onDuplicate: (QuotationEntity) -> Unit,
    onUpdateStatus: (Long, QuotationStatus) -> Unit,
    onDelete: (Long) -> Unit,
    onShareText: (QuotationEntity, Boolean) -> Unit,
    onShareWhatsApp: (QuotationEntity, Boolean) -> Unit,
    onSharePdf: (QuotationEntity, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<QuotationStatus?>(null) }
    var detailEntity by remember { mutableStateOf<QuotationEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<QuotationEntity?>(null) }

    val filtered = remember(quotations, searchQuery, selectedStatus) {
        quotations.filter { item ->
            val matchStatus = selectedStatus == null ||
                QuotationStatus.fromCode(item.status) == selectedStatus
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                item.customerName.lowercase().contains(q) ||
                item.productName.lowercase().contains(q) ||
                item.quoteNumber.lowercase().contains(q)
            matchStatus && matchQuery
        }
    }

    val totalValue = remember(filtered) { filtered.sumOf { it.grandTotal } }
    val totalProfit = remember(filtered) { filtered.sumOf { it.estimatedProfit } }
    val accents = PratamaTheme.accents

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // KPI Summary strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(accents.ledgerCard)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            KpiStat("Penawaran", filtered.size.toString(), Color.White)
            KpiStat("Total Nilai", Formatters.rupiahCompact(totalValue), AmberGlow)
            KpiStat("Est. Laba", Formatters.rupiahCompact(totalProfit), Color(0xFF34D399))
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari pelanggan, produk, atau nomor...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Bersihkan pencarian")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("history_search_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SelectablePillChip(
                label = "Semua",
                selected = selectedStatus == null,
                onClick = { selectedStatus = null }
            )
            QuotationStatus.entries.forEach { st ->
                SelectablePillChip(
                    label = st.label,
                    selected = selectedStatus == st,
                    onClick = { selectedStatus = st },
                    selectedContainerColor = accents.cyan,
                    selectedContentColor = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(accents.cyanContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = accents.cyan,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Text(
                        text = if (quotations.isEmpty()) stringResource(R.string.empty_history_title)
                        else "Tidak ada penawaran yang cocok",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (quotations.isEmpty()) stringResource(R.string.empty_history_subtitle)
                        else "Coba ubah kata kunci pencarian atau filter status.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    QuotationHistoryCard(
                        entity = item,
                        onClick = { detailEntity = item },
                        onQuickPdf = { onSharePdf(item, false) },
                        onQuickWa = { onShareWhatsApp(item, false) },
                        onDelete = { pendingDelete = item }
                    )
                }
            }
        }
    }

    detailEntity?.let { current ->
        val latest = quotations.firstOrNull { it.id == current.id } ?: current
        HistoryDetailSheet(
            entity = latest,
            onDismiss = { detailEntity = null },
            onEdit = {
                detailEntity = null
                onEdit(latest)
            },
            onDuplicate = {
                detailEntity = null
                onDuplicate(latest)
            },
            onUpdateStatus = { status -> onUpdateStatus(latest.id, status) },
            onDelete = {
                detailEntity = null
                pendingDelete = latest
            },
            onShareText = { includeInternal -> onShareText(latest, includeInternal) },
            onShareWhatsApp = { includeInternal -> onShareWhatsApp(latest, includeInternal) },
            onSharePdf = { includeInternal -> onSharePdf(latest, includeInternal) }
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Hapus Penawaran?") },
            text = {
                Text("Penawaran ${target.quoteNumber} untuk ${target.customerName} akan dihapus permanen dari perangkat ini.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(target.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accents.loss)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun KpiStat(label: String, value: String, valueColor: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8)
        )
        Text(
            text = value,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor
        )
    }
}

@Composable
private fun QuotationHistoryCard(
    entity: QuotationEntity,
    onClick: () -> Unit,
    onQuickPdf: () -> Unit,
    onQuickWa: () -> Unit,
    onDelete: () -> Unit
) {
    val accents = PratamaTheme.accents
    val status = QuotationStatus.fromCode(entity.status)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accents.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("history_card_${entity.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${entity.quoteNumber} • ${Formatters.dateOnly(entity.createdAt)}",
                    fontFamily = JetBrainsMono,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StatusBadge(status = status)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = entity.customerName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val isPerCm = entity.pricingMode.equals("CM", ignoreCase = true)
            val thickSuffix = if (entity.includeThicknessFactor) " • ${entity.thickness}" else ""
            Text(
                text = if (isPerCm) {
                    "${entity.productName} • ${Formatters.decimal(entity.letterHeightCm)} cm × ${entity.letterCount} huruf • ${entity.quantity} set$thickSuffix"
                } else {
                    "${entity.productName} • ${Formatters.decimal(entity.widthMeters)}×${Formatters.decimal(entity.heightMeters)} m • ${entity.quantity} unit$thickSuffix"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = Formatters.rupiah(entity.grandTotal),
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Laba: ${Formatters.rupiah(entity.estimatedProfit)}",
                        fontFamily = JetBrainsMono,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (entity.estimatedProfit < 0L) accents.loss else accents.profit
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onQuickWa) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                            contentDescription = "Kirim WhatsApp",
                            tint = Color(0xFF16A34A)
                        )
                    }
                    IconButton(onClick = onQuickPdf) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = "Bagikan PDF",
                            tint = accents.amber
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_item),
                            tint = accents.loss
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryDetailSheet(
    entity: QuotationEntity,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onUpdateStatus: (QuotationStatus) -> Unit,
    onDelete: () -> Unit,
    onShareText: (Boolean) -> Unit,
    onShareWhatsApp: (Boolean) -> Unit,
    onSharePdf: (Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var includeInternal by remember { mutableStateOf(false) }
    val accents = PratamaTheme.accents
    val materials = remember(entity.materialsJson) { MaterialsJsonCodec.decode(entity.materialsJson) }
    val currentStatus = QuotationStatus.fromCode(entity.status)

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
                    Text(entity.quoteNumber, fontFamily = JetBrainsMono, style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${entity.customerName} • ${Formatters.dateTime(entity.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                }
            }

            // Status switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuotationStatus.entries.forEach { st ->
                    SelectablePillChip(
                        label = st.label,
                        selected = currentStatus == st,
                        onClick = { onUpdateStatus(st) },
                        selectedContainerColor = accents.cyan,
                        selectedContentColor = Color.White
                    )
                }
            }

            // Summary ledger
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(14.dp)
            ) {
                val isPerCm = entity.pricingMode.equals("CM", ignoreCase = true)
                if (isPerCm) {
                    LedgerMetricRow("Produk", "${entity.productName} (Per cm)")
                    LedgerMetricRow("Tinggi Huruf", "${Formatters.decimal(entity.letterHeightCm)} cm × ${entity.letterCount} huruf")
                    LedgerMetricRow("Total Panjang", "${Formatters.decimal(entity.letterHeightCm * entity.letterCount * entity.quantity)} cm")
                    LedgerMetricRow("Jumlah Set", "${entity.quantity} set")
                } else {
                    LedgerMetricRow("Produk", "${entity.productName} (${entity.sides} sisi)")
                    LedgerMetricRow("Ukuran", "${Formatters.decimal(entity.widthMeters)} × ${Formatters.decimal(entity.heightMeters)} m")
                    LedgerMetricRow("Jumlah", "${entity.quantity} unit")
                }
                if (entity.includeThicknessFactor) {
                    LedgerMetricRow("Ketebalan", entity.thickness)
                }
                LedgerMetricRow("Finishing", entity.finishing)
                if (materials.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    materials.forEach { m ->
                        LedgerMetricRow(
                            "${m.name} (${Formatters.decimal(m.effectiveQty)} ${m.unitName})",
                            Formatters.rupiah(m.subtotal)
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                LedgerMetricRow("Biaya Produksi (HPP)", Formatters.rupiah(entity.productionCost), bold = true)
                LedgerMetricRow(
                    "Laba Bersih",
                    Formatters.rupiah(entity.estimatedProfit),
                    valueColor = if (entity.estimatedProfit < 0L) accents.loss else accents.profit,
                    bold = true
                )
                if (entity.discountAmount > 0L) {
                    LedgerMetricRow("Diskon", "-${Formatters.rupiah(entity.discountAmount)}", valueColor = accents.loss)
                }
                if (entity.includeTax && entity.taxAmount > 0L) {
                    LedgerMetricRow("PPN (${Formatters.decimal(entity.taxPercent)}%)", Formatters.rupiah(entity.taxAmount))
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                LedgerMetricRow(
                    "TOTAL PENAWARAN",
                    Formatters.rupiah(entity.grandTotal),
                    valueColor = accents.cyan,
                    bold = true
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Sertakan HPP & Laba saat ekspor", style = MaterialTheme.typography.labelLarge)
                Switch(checked = includeInternal, onCheckedChange = { includeInternal = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onShareText(includeInternal) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Teks")
                }
                Button(
                    onClick = { onShareWhatsApp(includeInternal) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A), contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("WA")
                }
                Button(
                    onClick = { onSharePdf(includeInternal) },
                    colors = ButtonDefaults.buttonColors(containerColor = accents.amber, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("PDF")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Edit")
                }
                OutlinedButton(
                    onClick = onDuplicate,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Duplikasi")
                }
                OutlinedButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accents.loss),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus")
                }
            }
        }
    }
}
