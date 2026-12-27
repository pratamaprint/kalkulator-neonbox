package com.example.ui.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.Formatters
import com.example.domain.MaterialLineCalculation
import com.example.domain.MaterialLineInput
import com.example.ui.components.SectionCard
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PratamaTheme

@Composable
fun MaterialBreakdownCard(
    materialLines: List<MaterialLineCalculation>,
    materialInputs: Map<String, MaterialLineInput>,
    materialsTotal: Long,
    onToggleMaterial: (id: String, enabled: Boolean) -> Unit,
    onManualQtyChange: (id: String, qtyText: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = PratamaTheme.accents

    SectionCard(
        title = "Rincian Komponen Bahan",
        subtitle = "Akrilik, LED, Trafo, Rangka, Flexi, ACP, Stiker",
        icon = Icons.Rounded.Layers,
        trailing = {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "TOTAL BAHAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = Formatters.rupiah(materialsTotal),
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    color = accents.cyan
                )
            }
        },
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            materialLines.forEach { line ->
                val input = materialInputs[line.id]
                val borderColor = if (line.enabled) {
                    accents.cyan.copy(alpha = 0.5f)
                } else {
                    accents.cardBorder
                }
                val bgColor = if (line.enabled) {
                    accents.cyanContainer.copy(alpha = 0.25f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = line.enabled,
                            onCheckedChange = { onToggleMaterial(line.id, it) },
                            colors = CheckboxDefaults.colors(checkedColor = accents.cyan),
                            modifier = Modifier.testTag("mat_check_${line.id}")
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = line.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (line.enabled) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${Formatters.rupiah(line.unitPrice)} / ${line.unitName}",
                                fontFamily = JetBrainsMono,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = Formatters.rupiah(line.subtotal),
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (line.enabled) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (line.isManualQty) "Manual" else "Otomatis",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (line.isManualQty) accents.amber else accents.cyan
                            )
                        }
                    }

                    AnimatedVisibility(visible = line.enabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 6.dp, bottom = 6.dp, top = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = input?.manualQtyOverride.orEmpty(),
                                onValueChange = { onManualQtyChange(line.id, it) },
                                label = { Text("Qty (${line.unitName})") },
                                placeholder = {
                                    Text(
                                        text = "Est. ${Formatters.decimal(line.autoQty)}",
                                        fontFamily = JetBrainsMono
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                textStyle = TextStyle(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mat_qty_${line.id}")
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Terpakai",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${Formatters.decimal(line.effectiveQty)} ${line.unitName}",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (line.isManualQty) {
                                IconButton(
                                    onClick = { onManualQtyChange(line.id, "") },
                                    modifier = Modifier.testTag("mat_reset_${line.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Gunakan estimasi otomatis",
                                        tint = accents.cyan
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Kosongkan kolom Qty agar jumlah bahan dihitung otomatis dari ukuran dan sisi produk. Ubah harga satuan bahan di tab Harga.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
