package com.example.ui.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.DefaultCatalogData
import com.example.data.local.ProductPriceEntity
import com.example.domain.Formatters
import com.example.domain.QuoteCalculation
import com.example.domain.QuoteDraft
import com.example.ui.MainUiState
import com.example.ui.components.BlueprintDimensionPreview
import com.example.ui.components.LetterSignBlueprintPreview
import com.example.ui.components.LabeledInputField
import com.example.ui.components.LedgerMetricRow
import com.example.ui.components.SectionCard
import com.example.ui.components.SelectablePillChip
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyObsidian
import com.example.ui.theme.PratamaTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalculatorScreen(
    state: MainUiState,
    onSelectProduct: (ProductPriceEntity) -> Unit,
    onUpdateDraft: ((QuoteDraft) -> QuoteDraft) -> Unit,
    onToggleMaterial: (String, Boolean) -> Unit,
    onManualQtyChange: (String, String) -> Unit,
    onOpenSummarySheet: () -> Unit,
    onQuickSave: () -> Unit,
    isTwoPane: Boolean = false,
    modifier: Modifier = Modifier
) {
    val draft = state.draft
    val calc = state.calculation
    val selectedProduct = state.products.firstOrNull { it.id == draft.productId }
        ?: state.products.first()
    val accents = PratamaTheme.accents

    val thicknessOptions = rememberFallbackOptions(
        options = DefaultCatalogData.thicknessOptionsByProduct[selectedProduct.id],
        defaultValue = selectedProduct.defaultThickness,
        fallbackList = listOf("2 mm", "3 mm", "5 mm", "8 mm", "280 gr", "440 gr")
    )
    val finishingOptions = rememberFallbackOptions(
        options = DefaultCatalogData.finishingOptionsByProduct[selectedProduct.id],
        defaultValue = selectedProduct.defaultFinishing,
        fallbackList = listOf("Standar Rapi", "List Aluminium", "Cat Duco", "Laminasi Doff", "Waterproof Outdoor")
    )

    if (isTwoPane) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CalculatorFormColumn(
                state = state,
                selectedProduct = selectedProduct,
                thicknessOptions = thicknessOptions,
                finishingOptions = finishingOptions,
                onSelectProduct = onSelectProduct,
                onUpdateDraft = onUpdateDraft,
                onToggleMaterial = onToggleMaterial,
                onManualQtyChange = onManualQtyChange,
                bottomPadding = 24.dp,
                modifier = Modifier.weight(1.35f)
            )
            SideLedgerPanel(
                draft = draft,
                calc = calc,
                onSave = onQuickSave,
                onOpenDetails = onOpenSummarySheet,
                modifier = Modifier
                    .weight(0.85f)
                    .padding(vertical = 12.dp)
            )
        }
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            CalculatorFormColumn(
                state = state,
                selectedProduct = selectedProduct,
                thicknessOptions = thicknessOptions,
                finishingOptions = finishingOptions,
                onSelectProduct = onSelectProduct,
                onUpdateDraft = onUpdateDraft,
                onToggleMaterial = onToggleMaterial,
                onManualQtyChange = onManualQtyChange,
                bottomPadding = 112.dp,
                modifier = Modifier.fillMaxSize()
            )
            StickySummaryDock(
                calc = calc,
                onOpenSummary = onOpenSummarySheet,
                onQuickSave = onQuickSave,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalculatorFormColumn(
    state: MainUiState,
    selectedProduct: ProductPriceEntity,
    thicknessOptions: List<String>,
    finishingOptions: List<String>,
    onSelectProduct: (ProductPriceEntity) -> Unit,
    onUpdateDraft: ((QuoteDraft) -> QuoteDraft) -> Unit,
    onToggleMaterial: (String, Boolean) -> Unit,
    onManualQtyChange: (String, String) -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val draft = state.draft
    val calc = state.calculation
    val accents = PratamaTheme.accents

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 10.dp,
            bottom = bottomPadding
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Workshop hero banner
        item(key = "hero_banner") {
            WorkshopHeroBanner(
                editingQuoteNumber = draft.editingQuoteNumber,
                totalSavedQuotes = state.quotations.size,
                businessName = state.workshopSettings.businessName
            )
        }

        // Product selector strip
        item(key = "product_selector") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Pilih Jenis Produk",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.products, key = { it.id }) { product ->
                        val selected = product.id == draft.productId
                        ProductChoiceCard(
                            product = product,
                            selected = selected,
                            onClick = { onSelectProduct(product) }
                        )
                    }
                }
            }
        }

        // Blueprint preview + dimensions
        item(key = "dimensions_card") {
            SectionCard(
                title = if (calc.isPerCm) "Tinggi & Jumlah Huruf" else "Ukuran & Spesifikasi",
                subtitle = if (calc.isPerCm) "Perhitungan huruf timbul akrilik per sentimeter (cm)" else "Masukkan dimensi dalam meter (m)",
                icon = Icons.Rounded.Straighten
            ) {
                if (calc.isPerCm) {
                    LetterSignBlueprintPreview(
                        productName = selectedProduct.name,
                        letterHeightCm = calc.letterHeightCm,
                        letterCount = calc.letterCount,
                        quantity = calc.quantity,
                        thickness = calc.thickness
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabeledInputField(
                            value = draft.letterHeightCmInput,
                            onValueChange = { v ->
                                onUpdateDraft { it.copy(letterHeightCmInput = v.filter { c -> c.isDigit() || c == '.' || c == ',' }) }
                            },
                            label = "Tinggi Huruf",
                            suffixText = "cm",
                            keyboardType = KeyboardType.Decimal,
                            useMonoFont = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_letter_height_cm")
                        )
                        LabeledInputField(
                            value = draft.letterCountInput,
                            onValueChange = { v ->
                                onUpdateDraft { it.copy(letterCountInput = v.filter(Char::isDigit)) }
                            },
                            label = "Jumlah Huruf",
                            suffixText = "huruf",
                            keyboardType = KeyboardType.Number,
                            useMonoFont = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_letter_count")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Pilihan Cepat Tinggi Huruf",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(10, 15, 20, 25, 30, 40, 50, 60).forEach { cm ->
                            SelectablePillChip(
                                label = "$cm cm",
                                selected = calc.letterHeightCm == cm.toDouble(),
                                onClick = { onUpdateDraft { it.copy(letterHeightCmInput = cm.toString()) } },
                                selectedContainerColor = accents.amber,
                                selectedContentColor = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    LabeledInputField(
                        value = draft.quantityInput,
                        onValueChange = { v ->
                            onUpdateDraft { it.copy(quantityInput = v.filter(Char::isDigit)) }
                        },
                        label = "Jumlah Set Tulisan",
                        suffixText = "set",
                        keyboardType = KeyboardType.Number,
                        useMonoFont = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_quantity")
                    )
                } else {
                    BlueprintDimensionPreview(
                        productId = selectedProduct.id,
                        productName = selectedProduct.name,
                        widthMeters = calc.widthMeters,
                        heightMeters = calc.heightMeters,
                        quantity = calc.quantity,
                        sides = calc.sides,
                        thickness = calc.thickness
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabeledInputField(
                            value = draft.widthInput,
                            onValueChange = { v ->
                                onUpdateDraft { it.copy(widthInput = v.filter { c -> c.isDigit() || c == '.' || c == ',' }) }
                            },
                            label = "Lebar",
                            suffixText = "m",
                            keyboardType = KeyboardType.Decimal,
                            useMonoFont = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_width")
                        )
                        LabeledInputField(
                            value = draft.heightInput,
                            onValueChange = { v ->
                                onUpdateDraft { it.copy(heightInput = v.filter { c -> c.isDigit() || c == '.' || c == ',' }) }
                            },
                            label = "Tinggi / Panjang",
                            suffixText = "m",
                            keyboardType = KeyboardType.Decimal,
                            useMonoFont = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_height")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LabeledInputField(
                            value = draft.quantityInput,
                            onValueChange = { v ->
                                onUpdateDraft { it.copy(quantityInput = v.filter(Char::isDigit)) }
                            },
                            label = "Jumlah Unit",
                            suffixText = "pcs",
                            keyboardType = KeyboardType.Number,
                            useMonoFont = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_quantity")
                        )
                        if (selectedProduct.allowTwoSides) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tampilan Sisi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SelectablePillChip(
                                        label = "1 Sisi",
                                        selected = draft.sides == 1,
                                        onClick = { onUpdateDraft { it.copy(sides = 1) } },
                                        modifier = Modifier.weight(1f)
                                    )
                                    SelectablePillChip(
                                        label = "2 Sisi",
                                        selected = draft.sides == 2,
                                        onClick = { onUpdateDraft { it.copy(sides = 2) } },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (draft.includeThicknessFactor) {
                                "Ketebalan / Gramasi (faktor ×${Formatters.decimal(calc.thicknessFactor)})"
                            } else {
                                "Ketebalan / Gramasi (Nonaktif)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (draft.includeThicknessFactor) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        if (!draft.includeThicknessFactor) {
                            Text(
                                text = "Pengali harga dinonaktifkan (faktor ×1)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = draft.includeThicknessFactor,
                        onCheckedChange = { enabled ->
                            onUpdateDraft { it.copy(includeThicknessFactor = enabled) }
                        },
                        modifier = Modifier.testTag("switch_thickness_enabled")
                    )
                }
                AnimatedVisibility(visible = draft.includeThicknessFactor) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        thicknessOptions.forEach { option ->
                            SelectablePillChip(
                                label = option,
                                selected = draft.thickness == option,
                                onClick = { onUpdateDraft { it.copy(thickness = option) } }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Finishing",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    finishingOptions.forEach { option ->
                        SelectablePillChip(
                            label = option,
                            selected = draft.finishing == option,
                            onClick = { onUpdateDraft { it.copy(finishing = option) } },
                            selectedContainerColor = accents.cyan,
                            selectedContentColor = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LabeledInputField(
                    value = draft.finishing,
                    onValueChange = { v -> onUpdateDraft { it.copy(finishing = v) } },
                    label = "Finishing Kustom / Tambahan",
                    placeholder = "Mis: List aluminium + cat duco hitam"
                )
            }
        }

        // Base per-meter / per-cm product price card
        item(key = "base_price_card") {
            val unitLabel = if (calc.isPerCm) "cm" else "m²"
            SectionCard(
                title = "Harga Dasar Produk / $unitLabel",
                subtitle = "Tersimpan: ${Formatters.rupiah(selectedProduct.pricePerMeter)} / $unitLabel",
                icon = Icons.Rounded.AutoAwesome,
                trailing = {
                    Switch(
                        checked = draft.includeBaseProductPrice,
                        onCheckedChange = { checked ->
                            onUpdateDraft { it.copy(includeBaseProductPrice = checked) }
                        }
                    )
                }
            ) {
                if (draft.includeBaseProductPrice) {
                    LabeledInputField(
                        value = draft.baseProductPriceOverride,
                        onValueChange = { v ->
                            onUpdateDraft { it.copy(baseProductPriceOverride = v.filter(Char::isDigit)) }
                        },
                        label = "Override Harga per $unitLabel (opsional)",
                        placeholder = Formatters.number(selectedProduct.pricePerMeter),
                        prefixText = "Rp ",
                        keyboardType = KeyboardType.Number,
                        useMonoFont = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LedgerMetricRow(
                        label = when {
                            calc.isPerCm && calc.includeThicknessFactor ->
                                "Subtotal Dasar (${Formatters.decimal(calc.totalCm)} cm × ${Formatters.decimal(calc.thicknessFactor)})"
                            calc.isPerCm ->
                                "Subtotal Dasar (${Formatters.decimal(calc.totalCm)} cm)"
                            calc.includeThicknessFactor ->
                                "Subtotal Dasar (${Formatters.area(calc.totalArea)} × ${Formatters.decimal(calc.sidesMultiplier)} × ${Formatters.decimal(calc.thicknessFactor)})"
                            else ->
                                "Subtotal Dasar (${Formatters.area(calc.totalArea)} × ${Formatters.decimal(calc.sidesMultiplier)})"
                        },
                        value = Formatters.rupiah(calc.baseProductTotal),
                        valueColor = accents.cyan,
                        bold = true
                    )
                } else {
                    Text(
                        text = "Harga dasar dinonaktifkan — total hanya dihitung dari komponen bahan, desain & pemasangan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 7-material component breakdown
        item(key = "materials_card") {
            MaterialBreakdownCard(
                materialLines = calc.materialLines,
                materialInputs = draft.materials,
                materialsTotal = calc.materialsTotal,
                onToggleMaterial = onToggleMaterial,
                onManualQtyChange = onManualQtyChange
            )
        }

        // Additional fees (Desain & Pemasangan)
        item(key = "fees_card") {
            SectionCard(
                title = "Biaya Desain & Pemasangan",
                subtitle = "Tambahkan ongkos setting layout & pasang",
                icon = Icons.Rounded.Build
            ) {
                LabeledInputField(
                    value = draft.designFeeInput,
                    onValueChange = { v -> onUpdateDraft { it.copy(designFeeInput = v.filter(Char::isDigit)) } },
                    label = "Biaya Desain",
                    prefixText = "Rp ",
                    keyboardType = KeyboardType.Number,
                    useMonoFont = true,
                    modifier = Modifier.testTag("input_design_fee")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0L, 50_000L, 100_000L, 150_000L, 250_000L).forEach { fee ->
                        SelectablePillChip(
                            label = if (fee == 0L) "Gratis" else Formatters.rupiahCompact(fee),
                            selected = Formatters.parseFlexibleLong(draft.designFeeInput, -1L) == fee,
                            onClick = { onUpdateDraft { it.copy(designFeeInput = fee.toString()) } }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                LabeledInputField(
                    value = draft.installationFeeInput,
                    onValueChange = { v -> onUpdateDraft { it.copy(installationFeeInput = v.filter(Char::isDigit)) } },
                    label = "Biaya Pemasangan",
                    prefixText = "Rp ",
                    keyboardType = KeyboardType.Number,
                    useMonoFont = true,
                    modifier = Modifier.testTag("input_install_fee")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0L, 150_000L, 350_000L, 500_000L, 1_000_000L).forEach { fee ->
                        SelectablePillChip(
                            label = if (fee == 0L) "Tanpa Pasang" else Formatters.rupiahCompact(fee),
                            selected = Formatters.parseFlexibleLong(draft.installationFeeInput, -1L) == fee,
                            onClick = { onUpdateDraft { it.copy(installationFeeInput = fee.toString()) } }
                        )
                    }
                }
            }
        }

        // Profit margin, discount & tax
        item(key = "margin_discount_tax_card") {
            SectionCard(
                title = "Margin, Diskon & Pajak",
                subtitle = "Atur target laba, potongan & PPN otomatis",
                icon = Icons.Rounded.Percent
            ) {
                Text(
                    text = "Margin Keuntungan (%)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LabeledInputField(
                    value = draft.marginPercentInput,
                    onValueChange = { v ->
                        onUpdateDraft { it.copy(marginPercentInput = v.filter { c -> c.isDigit() || c == '.' || c == ',' }) }
                    },
                    label = "Margin",
                    suffixText = "%",
                    keyboardType = KeyboardType.Decimal,
                    useMonoFont = true,
                    modifier = Modifier.testTag("input_margin")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(15, 20, 25, 30, 40, 50).forEach { pct ->
                        SelectablePillChip(
                            label = "$pct%",
                            selected = calc.marginPercent == pct.toDouble(),
                            onClick = { onUpdateDraft { it.copy(marginPercentInput = pct.toString()) } },
                            selectedContainerColor = accents.profit,
                            selectedContentColor = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Diskon Penawaran",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SelectablePillChip(
                            label = "%",
                            selected = draft.discountIsPercent,
                            onClick = { onUpdateDraft { it.copy(discountIsPercent = true, discountInput = "0") } }
                        )
                        SelectablePillChip(
                            label = "Rp",
                            selected = !draft.discountIsPercent,
                            onClick = { onUpdateDraft { it.copy(discountIsPercent = false, discountInput = "0") } }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LabeledInputField(
                    value = draft.discountInput,
                    onValueChange = { v ->
                        onUpdateDraft { it.copy(discountInput = v.filter { c -> c.isDigit() || c == '.' || c == ',' }) }
                    },
                    label = if (draft.discountIsPercent) "Diskon Persentase" else "Diskon Nominal",
                    prefixText = if (!draft.discountIsPercent) "Rp " else null,
                    suffixText = if (draft.discountIsPercent) "%" else null,
                    keyboardType = KeyboardType.Decimal,
                    useMonoFont = true,
                    modifier = Modifier.testTag("input_discount")
                )

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sertakan Pajak (PPN)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (draft.includeTax) "Aktif: ${Formatters.rupiah(calc.taxAmount)}"
                            else "Nonaktif (harga non-PPN)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = draft.includeTax,
                        onCheckedChange = { checked -> onUpdateDraft { it.copy(includeTax = checked) } }
                    )
                }
                if (draft.includeTax) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LabeledInputField(
                        value = draft.taxPercentInput,
                        onValueChange = { v ->
                            onUpdateDraft { it.copy(taxPercentInput = v.filter { c -> c.isDigit() || c == '.' || c == ',' }) }
                        },
                        label = "Tarif PPN",
                        suffixText = "%",
                        keyboardType = KeyboardType.Decimal,
                        useMonoFont = true
                    )
                }
            }
        }

        // Customer info & notes
        item(key = "customer_card") {
            SectionCard(
                title = "Data Pelanggan",
                subtitle = "Untuk surat penawaran & kirim WhatsApp",
                icon = Icons.Rounded.Person
            ) {
                LabeledInputField(
                    value = draft.customerName,
                    onValueChange = { v -> onUpdateDraft { it.copy(customerName = v) } },
                    label = "Nama Pelanggan / Toko",
                    placeholder = "Mis: Kopi Kenangan / Bpk. Budi",
                    modifier = Modifier.testTag("input_customer_name")
                )
                Spacer(modifier = Modifier.height(10.dp))
                LabeledInputField(
                    value = draft.customerWhatsapp,
                    onValueChange = { v ->
                        onUpdateDraft { it.copy(customerWhatsapp = v.filter { c -> c.isDigit() || c == '+' || c == '-' || c == ' ' }) }
                    },
                    label = "Nomor WhatsApp",
                    placeholder = "Mis: 0812-3456-7890",
                    keyboardType = KeyboardType.Phone,
                    useMonoFont = true,
                    modifier = Modifier.testTag("input_customer_wa")
                )
                Spacer(modifier = Modifier.height(10.dp))
                LabeledInputField(
                    value = draft.notes,
                    onValueChange = { v -> onUpdateDraft { it.copy(notes = v) } },
                    label = "Catatan Proyek (opsional)",
                    placeholder = "Mis: Termasuk bracket dinding & waktu kerja 5 hari",
                    singleLine = false
                )
            }
        }
    }
}

@Composable
private fun WorkshopHeroBanner(
    editingQuoteNumber: String?,
    totalSavedQuotes: Int,
    businessName: String
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_workshop_banner_1798383508029)
    } else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 7.2f)
            .clip(RoundedCornerShape(18.dp))
            .background(NavyObsidian)
            .border(1.dp, Color(0xFF23324B), RoundedCornerShape(18.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_workshop_banner_1798383508029,
            contentDescription = stringResource(R.string.cd_workshop_banner),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            NavyObsidian.copy(alpha = 0.94f),
                            NavyObsidian.copy(alpha = 0.72f),
                            Color.Transparent
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .fillMaxWidth(0.72f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(AmberGlow.copy(alpha = 0.2f))
                        .border(0.75.dp, AmberGlow.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (editingQuoteNumber != null) "EDIT $editingQuoteNumber" else "OFFLINE • LOKAL",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = AmberGlow
                    )
                }
            }
            Text(
                text = businessName,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Estimasi akurat biaya produksi, laba & penawaran PDF • $totalSavedQuotes arsip lokal",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProductChoiceCard(
    product: ProductPriceEntity,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accents = PratamaTheme.accents
    val icon: ImageVector = when (product.id) {
        DefaultCatalogData.PRODUCT_NEONBOX -> Icons.Rounded.Lightbulb
        DefaultCatalogData.PRODUCT_REKLAME -> Icons.Rounded.Campaign
        DefaultCatalogData.PRODUCT_HURUF_TIMBUL -> Icons.Rounded.TextFields
        DefaultCatalogData.PRODUCT_BANNER -> Icons.Rounded.Flag
        DefaultCatalogData.PRODUCT_BALIHO -> Icons.Rounded.ViewQuilt
        else -> Icons.Rounded.Print
    }

    val containerColor = if (selected) accents.ledgerCard else MaterialTheme.colorScheme.surface
    val borderColor = if (selected) CyanNeon else accents.cardBorder
    val titleColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
    val subColor = if (selected) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant
    val priceColor = if (selected) AmberGlow else accents.cyan

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .width(154.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("product_card_${product.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) CyanNeon.copy(alpha = 0.2f) else accents.cyanContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) CyanNeon else accents.cyan,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = product.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = subColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val priceUnit = if (product.pricingMode.equals(DefaultCatalogData.PRICING_MODE_CM, ignoreCase = true)) "cm" else "m²"
            Text(
                text = "${Formatters.rupiahCompact(product.pricePerMeter)}/$priceUnit",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium,
                color = priceColor
            )
        }
    }
}

@Composable
private fun StickySummaryDock(
    calc: QuoteCalculation,
    onOpenSummary: () -> Unit,
    onQuickSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = PratamaTheme.accents

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenSummary)
            .testTag("sticky_summary_dock"),
        shape = RoundedCornerShape(18.dp),
        color = accents.ledgerCard,
        border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.45f)),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "HPP ${Formatters.rupiahCompact(calc.productionCost)}",
                        fontFamily = JetBrainsMono,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8)
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF64748B)
                    )
                    Text(
                        text = "Laba ${Formatters.rupiahCompact(calc.estimatedProfit)}",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (calc.isLoss) Color(0xFFF87171) else Color(0xFF34D399)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = Formatters.rupiah(calc.grandTotal),
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandLess,
                        contentDescription = stringResource(R.string.cd_expand_summary),
                        tint = AmberGlow,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Button(
                onClick = onQuickSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberGlow,
                    contentColor = NavyObsidian
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("quick_save_button")
            ) {
                Text(
                    text = "Rincian",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun SideLedgerPanel(
    draft: QuoteDraft,
    calc: QuoteCalculation,
    onSave: () -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = PratamaTheme.accents
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = accents.ledgerCard,
        border = BorderStroke(1.dp, accents.ledgerCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = AmberGlow
                )
                Text(
                    text = "RINGKASAN PENAWARAN",
                    style = MaterialTheme.typography.labelMedium,
                    color = AmberGlow,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = Formatters.rupiah(calc.grandTotal),
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
            Text(
                text = if (calc.isPerCm) {
                    "${calc.productName} • ${Formatters.decimal(calc.totalCm)} cm (${calc.letterCount} huruf)"
                } else {
                    "${calc.productName} • ${Formatters.area(calc.totalArea)} • ${calc.quantity} unit"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF94A3B8)
            )
            HorizontalDivider(color = Color(0xFF24334C))
            LedgerMetricRow("Produk Dasar", Formatters.rupiah(calc.baseProductTotal), valueColor = Color.White)
            LedgerMetricRow("Komponen Bahan", Formatters.rupiah(calc.materialsTotal), valueColor = Color.White)
            LedgerMetricRow("Desain & Pasang", Formatters.rupiah(calc.designFee + calc.installationFee), valueColor = Color.White)
            LedgerMetricRow("Biaya Produksi (HPP)", Formatters.rupiah(calc.productionCost), valueColor = CyanNeon, bold = true)
            LedgerMetricRow(
                "Estimasi Laba",
                Formatters.rupiah(calc.estimatedProfit),
                valueColor = if (calc.isLoss) Color(0xFFF87171) else Color(0xFF34D399),
                bold = true
            )
            if (calc.discountAmount > 0L) {
                LedgerMetricRow("Diskon", "-${Formatters.rupiah(calc.discountAmount)}", valueColor = Color(0xFFF87171))
            }
            if (calc.includeTax) {
                LedgerMetricRow("PPN (${Formatters.decimal(calc.taxPercent)}%)", Formatters.rupiah(calc.taxAmount), valueColor = Color.White)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onOpenDetails,
                colors = ButtonDefaults.buttonColors(containerColor = AmberGlow, contentColor = NavyObsidian),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Bagikan / Ekspor PDF", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onSave,
                colors = ButtonDefaults.buttonColors(containerColor = CyanNeon, contentColor = NavyObsidian),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(if (draft.editingQuoteId != null) "Simpan Perubahan" else "Simpan Riwayat", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun rememberFallbackOptions(
    options: List<String>?,
    defaultValue: String,
    fallbackList: List<String>
): List<String> {
    val base = if (!options.isNullOrEmpty()) options else fallbackList
    val trimmed = defaultValue.trim()
    return if (trimmed.isNotEmpty() && base.none { it.equals(trimmed, ignoreCase = true) }) {
        listOf(trimmed) + base
    } else {
        base
    }
}
