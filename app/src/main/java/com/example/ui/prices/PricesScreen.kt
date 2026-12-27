package com.example.ui.prices

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MaterialPriceEntity
import com.example.data.local.ProductPriceEntity
import com.example.domain.Formatters
import com.example.ui.components.LabeledInputField
import com.example.ui.components.SelectablePillChip
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PratamaTheme

@Composable
fun PricesScreen(
    products: List<ProductPriceEntity>,
    materials: List<MaterialPriceEntity>,
    onSaveProduct: (ProductPriceEntity, Boolean) -> Unit,
    onDeleteProduct: (ProductPriceEntity) -> Unit,
    onResetProducts: () -> Unit,
    onSaveMaterial: (MaterialPriceEntity, Boolean) -> Unit,
    onDeleteMaterial: (MaterialPriceEntity) -> Unit,
    onResetMaterials: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSegment by remember { mutableIntStateOf(0) } // 0 = Produk, 1 = Bahan
    var showProductSheet by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductPriceEntity?>(null) }

    var showMaterialSheet by remember { mutableStateOf(false) }
    var editingMaterial by remember { mutableStateOf<MaterialPriceEntity?>(null) }

    var showResetConfirm by remember { mutableStateOf(false) }
    var pendingDeleteProduct by remember { mutableStateOf<ProductPriceEntity?>(null) }
    var pendingDeleteMaterial by remember { mutableStateOf<MaterialPriceEntity?>(null) }
    val accents = PratamaTheme.accents

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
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
                    Text("Produk (${products.size})")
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
                    text = if (selectedSegment == 0) "Ketuk item untuk edit, atau tambah produk baru"
                    else "Ketuk item untuk edit, atau tambah bahan baru",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.testTag("prices_reset_default_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Default")
                }
            }

            if (selectedSegment == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 92.dp),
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
                                .clickable {
                                    editingProduct = product
                                    showProductSheet = true
                                }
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
                                    Text(
                                        text = product.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${product.subtitle.ifBlank { "Produk kustom" }} • Margin ${Formatters.decimal(product.defaultMarginPercent)}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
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
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = if (product.pricingMode.equals("CM", ignoreCase = true)) "per cm" else "per m²",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit produk",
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
                    contentPadding = PaddingValues(bottom = 92.dp),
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
                                .clickable {
                                    editingMaterial = mat
                                    showMaterialSheet = true
                                }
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
                                    Text(
                                        text = mat.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = mat.description.ifBlank { "Komponen tambahan" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "per ${mat.unitName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit bahan",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = {
                if (selectedSegment == 0) {
                    editingProduct = null
                    showProductSheet = true
                } else {
                    editingMaterial = null
                    showMaterialSheet = true
                }
            },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = {
                Text(
                    text = if (selectedSegment == 0) "Tambah Produk" else "Tambah Bahan",
                    fontWeight = FontWeight.Bold
                )
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp)
                .testTag(if (selectedSegment == 0) "fab_add_product" else "fab_add_material")
        )
    }

    if (showProductSheet) {
        ProductEditorSheet(
            existing = editingProduct,
            allMaterials = materials,
            canDelete = editingProduct != null && products.size > 1,
            nextSortOrder = (products.maxOfOrNull { it.sortOrder } ?: 0) + 1,
            onDismiss = {
                showProductSheet = false
                editingProduct = null
            },
            onSave = { entity, isNew ->
                onSaveProduct(entity, isNew)
                showProductSheet = false
                editingProduct = null
            },
            onDelete = { entity ->
                showProductSheet = false
                editingProduct = null
                pendingDeleteProduct = entity
            }
        )
    }

    if (showMaterialSheet) {
        MaterialEditorSheet(
            existing = editingMaterial,
            nextSortOrder = (materials.maxOfOrNull { it.sortOrder } ?: 0) + 1,
            onDismiss = {
                showMaterialSheet = false
                editingMaterial = null
            },
            onSave = { entity, isNew ->
                onSaveMaterial(entity, isNew)
                showMaterialSheet = false
                editingMaterial = null
            },
            onDelete = { entity ->
                showMaterialSheet = false
                editingMaterial = null
                pendingDeleteMaterial = entity
            }
        )
    }

    pendingDeleteProduct?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteProduct = null },
            title = { Text("Hapus Produk?") },
            text = {
                Text("Produk \"${target.name}\" akan dihapus dari daftar harga & pilihan kalkulator. Riwayat penawaran lama tetap aman.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(target)
                        pendingDeleteProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accents.loss),
                    modifier = Modifier.testTag("confirm_delete_product")
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteProduct = null }) {
                    Text("Batal")
                }
            }
        )
    }

    pendingDeleteMaterial?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteMaterial = null },
            title = { Text("Hapus Komponen Bahan?") },
            text = {
                Text("Bahan \"${target.name}\" akan dihapus dari daftar harga & rincian kalkulator. Riwayat penawaran lama tetap aman.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMaterial(target)
                        pendingDeleteMaterial = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accents.loss),
                    modifier = Modifier.testTag("confirm_delete_material")
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteMaterial = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Harga Bawaan?") },
            text = {
                Text(
                    if (selectedSegment == 0) "Harga produk bawaan akan dikembalikan ke daftar awal. Produk tambahan buatan Anda tidak akan terhapus."
                    else "Harga bahan bawaan akan dikembalikan ke daftar awal. Bahan tambahan buatan Anda tidak akan terhapus."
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorSheet(
    existing: ProductPriceEntity?,
    allMaterials: List<MaterialPriceEntity>,
    canDelete: Boolean,
    nextSortOrder: Int,
    onDismiss: () -> Unit,
    onSave: (ProductPriceEntity, Boolean) -> Unit,
    onDelete: (ProductPriceEntity) -> Unit
) {
    val isNew = existing == null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accents = PratamaTheme.accents

    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var subtitle by remember(existing) { mutableStateOf(existing?.subtitle.orEmpty()) }
    var priceText by remember(existing) { mutableStateOf(existing?.pricePerMeter?.toString().orEmpty()) }
    var marginText by remember(existing) {
        mutableStateOf(
            if (existing != null) Formatters.decimal(existing.defaultMarginPercent).replace(",", ".")
            else "30"
        )
    }
    var allowTwoSides by remember(existing) { mutableStateOf(existing?.allowTwoSides ?: true) }
    var defaultThickness by remember(existing) { mutableStateOf(existing?.defaultThickness ?: "3 mm") }
    var defaultFinishing by remember(existing) { mutableStateOf(existing?.defaultFinishing ?: "List Aluminium") }
    var pricingMode by remember(existing) { mutableStateOf(existing?.pricingMode ?: "M2") }
    val isPerCm = pricingMode.equals("CM", ignoreCase = true)
    var selectedMatIds by remember(existing) {
        mutableStateOf(
            existing?.defaultMaterialIdsCsv
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toSet()
                ?: emptySet()
        )
    }
    var errorText by remember { mutableStateOf<String?>(null) }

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
                Column {
                    Text(
                        text = if (isNew) "Tambah Produk Baru" else "Edit Produk",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Tersimpan lokal & langsung muncul di tab Hitung",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                }
            }

            LabeledInputField(
                value = name,
                onValueChange = {
                    name = it
                    errorText = null
                },
                label = "Nama Produk *",
                placeholder = "Mis: Running Text LED / Papan Nama ACP",
                modifier = Modifier.testTag("product_name_input")
            )
            LabeledInputField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = "Deskripsi Singkat",
                placeholder = "Mis: Outdoor tahan air & rangka hollow",
                modifier = Modifier.testTag("product_subtitle_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Satuan Perhitungan",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectablePillChip(
                        label = "Per m² (Luas)",
                        selected = !isPerCm,
                        onClick = { pricingMode = "M2" },
                        selectedContainerColor = accents.cyan,
                        selectedContentColor = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    SelectablePillChip(
                        label = "Per cm (Huruf Timbul)",
                        selected = isPerCm,
                        onClick = { pricingMode = "CM" },
                        selectedContainerColor = accents.amber,
                        selectedContentColor = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LabeledInputField(
                    value = priceText,
                    onValueChange = {
                        priceText = it.filter(Char::isDigit)
                        errorText = null
                    },
                    label = if (isPerCm) "Harga / cm *" else "Harga / m² *",
                    prefixText = "Rp ",
                    keyboardType = KeyboardType.Number,
                    useMonoFont = true,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("product_price_input")
                )
                LabeledInputField(
                    value = marginText,
                    onValueChange = { marginText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                    label = "Margin",
                    suffixText = "%",
                    keyboardType = KeyboardType.Decimal,
                    useMonoFont = true,
                    modifier = Modifier
                        .weight(0.7f)
                        .testTag("product_margin_input")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LabeledInputField(
                    value = defaultThickness,
                    onValueChange = { defaultThickness = it },
                    label = "Ketebalan Default",
                    placeholder = "Mis: 3 mm",
                    modifier = Modifier.weight(1f)
                )
                LabeledInputField(
                    value = defaultFinishing,
                    onValueChange = { defaultFinishing = it },
                    label = "Finishing Default",
                    placeholder = "Mis: Cat Duco",
                    modifier = Modifier.weight(1f)
                )
            }

            if (!isPerCm) {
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
                            text = "Izinkan Opsi 2 Sisi",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Aktifkan bila produk bisa dicetak bolak-balik",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = allowTwoSides,
                        onCheckedChange = { allowTwoSides = it }
                    )
                }
            }

            if (allMaterials.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Komponen Bahan Otomatis",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        allMaterials.forEach { mat ->
                            val selected = selectedMatIds.contains(mat.id)
                            SelectablePillChip(
                                label = mat.name,
                                selected = selected,
                                onClick = {
                                    selectedMatIds = if (selected) {
                                        selectedMatIds - mat.id
                                    } else {
                                        selectedMatIds + mat.id
                                    }
                                },
                                selectedContainerColor = accents.cyan,
                                selectedContentColor = Color.White
                            )
                        }
                    }
                }
            }

            if (errorText != null) {
                Text(
                    text = errorText.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = accents.loss,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val parsedPrice = Formatters.parseFlexibleLong(priceText, 0L)
                    if (trimmedName.isEmpty()) {
                        errorText = "Nama produk wajib diisi."
                        return@Button
                    }
                    if (parsedPrice <= 0L) {
                        errorText = if (isPerCm) "Harga per cm harus lebih dari 0." else "Harga per m² harus lebih dari 0."
                        return@Button
                    }
                    val entity = ProductPriceEntity(
                        id = existing?.id ?: "custom_prod_${System.currentTimeMillis()}",
                        name = trimmedName,
                        subtitle = subtitle.trim().ifBlank { if (isPerCm) "Hitung per cm" else "Produk kustom" },
                        pricePerMeter = parsedPrice,
                        defaultMarginPercent = Formatters.parseFlexibleDouble(marginText, 30.0).coerceIn(0.0, 500.0),
                        defaultSides = existing?.defaultSides?.takeIf { allowTwoSides || it == 1 } ?: 1,
                        allowTwoSides = if (isPerCm) false else allowTwoSides,
                        defaultThickness = defaultThickness.trim().ifBlank { "Standar" },
                        defaultFinishing = defaultFinishing.trim().ifBlank { "Standar Rapi" },
                        defaultMaterialIdsCsv = selectedMatIds.joinToString(","),
                        sortOrder = existing?.sortOrder ?: nextSortOrder,
                        pricingMode = pricingMode
                    )
                    onSave(entity, isNew)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_save_product_price")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isNew) "Tambah Produk" else "Simpan Perubahan")
            }

            if (canDelete && existing != null) {
                OutlinedButton(
                    onClick = { onDelete(existing) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accents.loss),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("delete_product_button")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hapus Produk Ini")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun MaterialEditorSheet(
    existing: MaterialPriceEntity?,
    nextSortOrder: Int,
    onDismiss: () -> Unit,
    onSave: (MaterialPriceEntity, Boolean) -> Unit,
    onDelete: (MaterialPriceEntity) -> Unit
) {
    val isNew = existing == null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accents = PratamaTheme.accents

    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var priceText by remember(existing) { mutableStateOf(existing?.unitPrice?.toString().orEmpty()) }
    var unitName by remember(existing) { mutableStateOf(existing?.unitName ?: "m²") }
    var description by remember(existing) { mutableStateOf(existing?.description.orEmpty()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val unitSuggestions = listOf("m²", "m", "unit", "modul", "lembar", "pcs", "btg")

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
                Column {
                    Text(
                        text = if (isNew) "Tambah Bahan Baru" else "Edit Komponen Bahan",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Langsung tersedia di rincian bahan tab Hitung",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                }
            }

            LabeledInputField(
                value = name,
                onValueChange = {
                    name = it
                    errorText = null
                },
                label = "Nama Bahan *",
                placeholder = "Mis: Kabel NYM / Bracket Besi / Lem Sealant",
                modifier = Modifier.testTag("material_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LabeledInputField(
                    value = priceText,
                    onValueChange = {
                        priceText = it.filter(Char::isDigit)
                        errorText = null
                    },
                    label = "Harga Satuan *",
                    prefixText = "Rp ",
                    keyboardType = KeyboardType.Number,
                    useMonoFont = true,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("material_price_input")
                )
                LabeledInputField(
                    value = unitName,
                    onValueChange = { unitName = it },
                    label = "Satuan",
                    placeholder = "m²",
                    modifier = Modifier
                        .weight(0.7f)
                        .testTag("material_unit_input")
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                unitSuggestions.forEach { unit ->
                    SelectablePillChip(
                        label = unit,
                        selected = unitName.equals(unit, ignoreCase = true),
                        onClick = { unitName = unit },
                        selectedContainerColor = accents.amber,
                        selectedContentColor = Color.White
                    )
                }
            }

            LabeledInputField(
                value = description,
                onValueChange = { description = it },
                label = "Keterangan Bahan",
                placeholder = "Mis: Ukuran standar / merek / estimasi pakai",
                singleLine = false,
                modifier = Modifier.testTag("material_description_input")
            )

            if (errorText != null) {
                Text(
                    text = errorText.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = accents.loss,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val parsedPrice = Formatters.parseFlexibleLong(priceText, 0L)
                    if (trimmedName.isEmpty()) {
                        errorText = "Nama bahan wajib diisi."
                        return@Button
                    }
                    if (parsedPrice <= 0L) {
                        errorText = "Harga satuan harus lebih dari 0."
                        return@Button
                    }
                    val entity = MaterialPriceEntity(
                        id = existing?.id ?: "custom_mat_${System.currentTimeMillis()}",
                        name = trimmedName,
                        unitName = unitName.trim().ifBlank { "unit" },
                        unitPrice = parsedPrice,
                        description = description.trim().ifBlank { "Komponen tambahan" },
                        sortOrder = existing?.sortOrder ?: nextSortOrder
                    )
                    onSave(entity, isNew)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_save_material_price")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isNew) "Tambah Bahan" else "Simpan Perubahan")
            }

            if (!isNew && existing != null) {
                OutlinedButton(
                    onClick = { onDelete(existing) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accents.loss),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("delete_material_button")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hapus Bahan Ini")
                }
            }
        }
    }
}
