package com.example.ui.prices

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.local.MaterialPriceEntity
import com.example.data.local.ProductPriceEntity
import com.example.domain.Formatters
import com.example.ui.components.LabeledInputField
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PratamaTheme

@Composable
fun PricesScreen(
    products: List<ProductPriceEntity>,
    materials: List<MaterialPriceEntity>,
    onSaveProduct: (ProductPriceEntity) -> Unit,
    onResetProducts: () -> Unit,
    onSaveMaterial: (MaterialPriceEntity) -> Unit,
    onResetMaterials: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSegment by remember { mutableIntStateOf(0) } // 0 = Produk, 1 = Bahan
    var editingProduct by remember { mutableStateOf<ProductPriceEntity?>(null) }
    var editingMaterial by remember { mutableStateOf<MaterialPriceEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }
    val accents = PratamaTheme.accents

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = selectedSegment == 0,
                onClick = { selectedSegment = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("prices_tab_products")
            ) {
                Text("Produk / m² (${products.size})")
            }
            SegmentedButton(
                selected = selectedSegment == 1,
                onClick = { selectedSegment = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("prices_tab_materials")
            ) {
                Text("Bahan (${materials.size})")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (selectedSegment == 0) "Ketuk produk untuk ubah harga per m²"
                else "Ketuk komponen untuk ubah harga satuan",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { showResetConfirm = true }) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text("Default")
            }
        }

        if (selectedSegment == 0) {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(products, key = { it.id }) { product ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, accents.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { editingProduct = product }
                            .testTag("edit_product_${product.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accents.cyanContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = accents.cyan
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${product.subtitle} • Margin default ${Formatters.decimal(product.defaultMarginPercent)}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Formatters.rupiah(product.pricePerMeter),
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = accents.cyan
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "per m²",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Ubah harga",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(materials, key = { it.id }) { mat ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, accents.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { editingMaterial = mat }
                            .testTag("edit_material_${mat.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accents.amberContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Inventory2,
                                    contentDescription = null,
                                    tint = accents.amber
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mat.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    mat.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Formatters.rupiah(mat.unitPrice),
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = accents.amber
                                )
                                Text(
                                    text = "per ${mat.unitName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingProduct?.let { product ->
        var priceText by remember(product) { mutableStateOf(product.pricePerMeter.toString()) }
        var marginText by remember(product) {
            mutableStateOf(Formatters.decimal(product.defaultMarginPercent).replace(",", "."))
        }
        AlertDialog(
            onDismissRequest = { editingProduct = null },
            title = { Text("Ubah Harga ${product.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LabeledInputField(
                        value = priceText,
                        onValueChange = { priceText = it.filter(Char::isDigit) },
                        label = "Harga per m²",
                        prefixText = "Rp ",
                        keyboardType = KeyboardType.Number,
                        useMonoFont = true
                    )
                    LabeledInputField(
                        value = marginText,
                        onValueChange = { marginText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                        label = "Margin Default",
                        suffixText = "%",
                        keyboardType = KeyboardType.Decimal,
                        useMonoFont = true
                    )
                    Text(
                        text = "Perubahan tersimpan permanen di perangkat dan langsung dipakai kalkulator.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveProduct(
                            product.copy(
                                pricePerMeter = Formatters.parseFlexibleLong(priceText, product.pricePerMeter),
                                defaultMarginPercent = Formatters.parseFlexibleDouble(marginText, product.defaultMarginPercent).coerceIn(0.0, 500.0)
                            )
                        )
                        editingProduct = null
                    },
                    modifier = Modifier.testTag("confirm_save_product_price")
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { editingProduct = null }) {
                    Text("Batal")
                }
            }
        )
    }

    editingMaterial?.let { mat ->
        var priceText by remember(mat) { mutableStateOf(mat.unitPrice.toString()) }
        var unitText by remember(mat) { mutableStateOf(mat.unitName) }
        AlertDialog(
            onDismissRequest = { editingMaterial = null },
            title = { Text("Ubah Harga ${mat.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LabeledInputField(
                        value = priceText,
                        onValueChange = { priceText = it.filter(Char::isDigit) },
                        label = "Harga Satuan",
                        prefixText = "Rp ",
                        keyboardType = KeyboardType.Number,
                        useMonoFont = true
                    )
                    LabeledInputField(
                        value = unitText,
                        onValueChange = { unitText = it },
                        label = "Satuan",
                        placeholder = "m², modul, unit, m"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveMaterial(
                            mat.copy(
                                unitPrice = Formatters.parseFlexibleLong(priceText, mat.unitPrice),
                                unitName = unitText.trim().ifBlank { mat.unitName }
                            )
                        )
                        editingMaterial = null
                    },
                    modifier = Modifier.testTag("confirm_save_material_price")
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { editingMaterial = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Harga ke Default?") },
            text = {
                Text(
                    if (selectedSegment == 0) "Semua harga produk per m² akan dikembalikan ke daftar harga awal."
                    else "Semua harga satuan komponen bahan akan dikembalikan ke daftar harga awal."
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (selectedSegment == 0) onResetProducts() else onResetMaterials()
                    showResetConfirm = false
                }) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
