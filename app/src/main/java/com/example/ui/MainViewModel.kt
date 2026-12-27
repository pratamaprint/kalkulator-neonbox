package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.DefaultCatalogData
import com.example.data.local.MaterialPriceEntity
import com.example.data.local.ProductPriceEntity
import com.example.data.local.QuotationEntity
import com.example.data.local.QuotationRepository
import com.example.data.local.WorkshopSettingsEntity
import com.example.domain.Formatters
import com.example.domain.MaterialLineInput
import com.example.domain.MaterialsJsonCodec
import com.example.domain.PricingCalculator
import com.example.domain.QuotationStatus
import com.example.domain.QuoteCalculation
import com.example.domain.QuoteDraft
import com.example.domain.toEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    CALCULATOR,
    HISTORY,
    PRICES
}

data class MainUiState(
    val activeTab: AppTab = AppTab.CALCULATOR,
    val products: List<ProductPriceEntity> = DefaultCatalogData.defaultProducts,
    val materials: List<MaterialPriceEntity> = DefaultCatalogData.defaultMaterials,
    val workshopSettings: WorkshopSettingsEntity = DefaultCatalogData.defaultWorkshopSettings,
    val quotations: List<QuotationEntity> = emptyList(),
    val draft: QuoteDraft = QuoteDraft(),
    val calculation: QuoteCalculation = PricingCalculator.calculate(
        QuoteDraft(),
        DefaultCatalogData.defaultProducts,
        DefaultCatalogData.defaultMaterials
    ),
    val isReady: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = QuotationRepository(
        productDao = db.productPriceDao(),
        materialDao = db.materialPriceDao(),
        settingsDao = db.workshopSettingsDao(),
        quotationDao = db.quotationDao()
    )

    private val _activeTab = MutableStateFlow(AppTab.CALCULATOR)
    private val _draft = MutableStateFlow(
        buildDefaultDraft(
            product = DefaultCatalogData.defaultProducts.first(),
            materialsCatalog = DefaultCatalogData.defaultMaterials,
            settings = DefaultCatalogData.defaultWorkshopSettings
        )
    )
    private val _isReady = MutableStateFlow(false)

    private val _snackbar = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbar: SharedFlow<String> = _snackbar.asSharedFlow()

    val uiState: StateFlow<MainUiState> = combine(
        _activeTab,
        repository.products,
        repository.materials,
        repository.workshopSettings,
        repository.quotations,
        _draft,
        _isReady
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val tab = values[0] as AppTab
        @Suppress("UNCHECKED_CAST")
        val products = (values[1] as List<ProductPriceEntity>).ifEmpty { DefaultCatalogData.defaultProducts }
        @Suppress("UNCHECKED_CAST")
        val materials = (values[2] as List<MaterialPriceEntity>).ifEmpty { DefaultCatalogData.defaultMaterials }
        val settings = (values[3] as WorkshopSettingsEntity?) ?: DefaultCatalogData.defaultWorkshopSettings
        @Suppress("UNCHECKED_CAST")
        val quotations = values[4] as List<QuotationEntity>
        val draft = values[5] as QuoteDraft
        val ready = values[6] as Boolean

        // Keep material inputs synced with latest catalog unit prices
        val syncedDraft = draft.copy(
            materials = materials.associate { mat ->
                val existing = draft.materials[mat.id]
                mat.id to (existing?.copy(
                    name = mat.name,
                    unitName = mat.unitName,
                    unitPrice = mat.unitPrice,
                    description = mat.description
                ) ?: MaterialLineInput(
                    id = mat.id,
                    name = mat.name,
                    unitName = mat.unitName,
                    unitPrice = mat.unitPrice,
                    description = mat.description,
                    enabled = false
                ))
            }
        )

        val calc = PricingCalculator.calculate(syncedDraft, products, materials)
        MainUiState(
            activeTab = tab,
            products = products,
            materials = materials,
            workshopSettings = settings,
            quotations = quotations,
            draft = syncedDraft,
            calculation = calc,
            isReady = ready
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isReady.value = true
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun selectProduct(product: ProductPriceEntity) {
        val currentState = uiState.value
        val defaultMatIds = product.defaultMaterialIdsCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

        val updatedMaterials = currentState.materials.associate { mat ->
            mat.id to MaterialLineInput(
                id = mat.id,
                name = mat.name,
                unitName = mat.unitName,
                unitPrice = mat.unitPrice,
                description = mat.description,
                enabled = defaultMatIds.contains(mat.id),
                manualQtyOverride = ""
            )
        }

        val defaultDesign = when (product.id) {
            DefaultCatalogData.PRODUCT_BANNER -> "25000"
            DefaultCatalogData.PRODUCT_DIGITAL_PRINTING -> "25000"
            DefaultCatalogData.PRODUCT_BALIHO -> "100000"
            else -> "100000"
        }
        val defaultInstall = when (product.id) {
            DefaultCatalogData.PRODUCT_BANNER -> "0"
            DefaultCatalogData.PRODUCT_DIGITAL_PRINTING -> "0"
            DefaultCatalogData.PRODUCT_BALIHO -> "500000"
            DefaultCatalogData.PRODUCT_HURUF_TIMBUL -> "450000"
            else -> "350000"
        }
        val defaultWidth = when (product.id) {
            DefaultCatalogData.PRODUCT_BANNER -> "3"
            DefaultCatalogData.PRODUCT_BALIHO -> "4"
            DefaultCatalogData.PRODUCT_DIGITAL_PRINTING -> "1"
            else -> "2"
        }
        val defaultHeight = when (product.id) {
            DefaultCatalogData.PRODUCT_BANNER -> "1"
            DefaultCatalogData.PRODUCT_BALIHO -> "6"
            DefaultCatalogData.PRODUCT_DIGITAL_PRINTING -> "1"
            else -> "1"
        }

        _draft.update { old ->
            old.copy(
                productId = product.id,
                widthInput = defaultWidth,
                heightInput = defaultHeight,
                sides = product.defaultSides,
                thickness = product.defaultThickness,
                finishing = product.defaultFinishing,
                baseProductPriceOverride = "",
                materials = updatedMaterials,
                designFeeInput = defaultDesign,
                installationFeeInput = defaultInstall,
                marginPercentInput = Formatters.decimal(product.defaultMarginPercent)
            )
        }
    }

    fun updateDraft(transform: (QuoteDraft) -> QuoteDraft) {
        _draft.update(transform)
    }

    fun toggleMaterial(materialId: String, enabled: Boolean) {
        _draft.update { draft ->
            val current = draft.materials[materialId] ?: return@update draft
            draft.copy(
                materials = draft.materials + (materialId to current.copy(enabled = enabled))
            )
        }
    }

    fun updateMaterialManualQty(materialId: String, qtyText: String) {
        _draft.update { draft ->
            val current = draft.materials[materialId] ?: return@update draft
            val filtered = qtyText.filter { it.isDigit() || it == '.' || it == ',' }
            draft.copy(
                materials = draft.materials + (materialId to current.copy(
                    enabled = if (filtered.isNotBlank()) true else current.enabled,
                    manualQtyOverride = filtered
                ))
            )
        }
    }

    fun resetDraft() {
        val state = uiState.value
        val product = state.products.firstOrNull { it.id == state.draft.productId }
            ?: state.products.first()
        _draft.value = buildDefaultDraft(product, state.materials, state.workshopSettings)
        viewModelScope.launch { _snackbar.emit("Formulir direset") }
    }

    fun saveCurrentQuotation(onSaved: ((QuotationEntity) -> Unit)? = null) {
        val state = uiState.value
        viewModelScope.launch {
            val number = state.draft.editingQuoteNumber
                ?: repository.nextQuoteNumber(Formatters.quotePrefixNow())
            val entity = state.calculation.toEntity(
                quoteNumber = number,
                draft = state.draft,
                status = QuotationStatus.DRAFT,
                existingId = state.draft.editingQuoteId ?: 0L
            )
            val savedId = repository.saveQuotation(entity)
            val finalEntity = entity.copy(id = if (entity.id == 0L) savedId else entity.id)
            _draft.update { it.copy(editingQuoteId = finalEntity.id, editingQuoteNumber = finalEntity.quoteNumber) }
            _snackbar.emit("Penawaran ${finalEntity.quoteNumber} disimpan secara lokal")
            onSaved?.invoke(finalEntity)
        }
    }

    suspend fun buildTemporaryQuoteEntity(): QuotationEntity {
        val state = uiState.value
        val number = state.draft.editingQuoteNumber
            ?: repository.nextQuoteNumber(Formatters.quotePrefixNow())
        return state.calculation.toEntity(
            quoteNumber = number,
            draft = state.draft,
            status = QuotationStatus.DRAFT,
            existingId = state.draft.editingQuoteId ?: 0L
        )
    }

    fun loadQuotationIntoCalculator(entity: QuotationEntity, asDuplicate: Boolean = false) {
        val state = uiState.value
        val savedMaterials = MaterialsJsonCodec.decode(entity.materialsJson).associateBy { it.id }
        val materialMap = state.materials.associate { mat ->
            val saved = savedMaterials[mat.id]
            mat.id to MaterialLineInput(
                id = mat.id,
                name = mat.name,
                unitName = mat.unitName,
                unitPrice = saved?.unitPrice ?: mat.unitPrice,
                description = mat.description,
                enabled = saved != null,
                manualQtyOverride = if (saved?.isManualQty == true) Formatters.decimal(saved.effectiveQty) else ""
            )
        }
        _draft.value = QuoteDraft(
            editingQuoteId = if (asDuplicate) null else entity.id,
            editingQuoteNumber = if (asDuplicate) null else entity.quoteNumber,
            productId = entity.productId,
            customerName = entity.customerName.takeIf { it != "Pelanggan Umum" }.orEmpty(),
            customerWhatsapp = entity.customerWhatsapp,
            widthInput = Formatters.decimal(entity.widthMeters).replace(",", "."),
            heightInput = Formatters.decimal(entity.heightMeters).replace(",", "."),
            letterHeightCmInput = if (entity.letterHeightCm > 0.0) Formatters.decimal(entity.letterHeightCm).replace(",", ".") else "30",
            letterCountInput = if (entity.letterCount > 0) entity.letterCount.toString() else "10",
            quantityInput = entity.quantity.toString(),
            sides = entity.sides,
            includeThicknessFactor = entity.includeThicknessFactor,
            thickness = entity.thickness,
            finishing = entity.finishing,
            notes = entity.notes,
            includeBaseProductPrice = entity.includeBaseProductPrice,
            baseProductPriceOverride = entity.baseProductPricePerMeter.toString(),
            materials = materialMap,
            designFeeInput = entity.designFee.toString(),
            installationFeeInput = entity.installationFee.toString(),
            discountIsPercent = entity.discountIsPercent,
            discountInput = Formatters.decimal(entity.discountInput).replace(",", "."),
            marginPercentInput = Formatters.decimal(entity.marginPercent).replace(",", "."),
            includeTax = entity.includeTax,
            taxPercentInput = Formatters.decimal(entity.taxPercent).replace(",", ".")
        )
        _activeTab.value = AppTab.CALCULATOR
        viewModelScope.launch {
            _snackbar.emit(
                if (asDuplicate) "Penawaran diduplikasi ke kalkulator"
                else "Membuka ${entity.quoteNumber} untuk diedit"
            )
        }
    }

    fun updateQuotationStatus(id: Long, status: QuotationStatus) {
        viewModelScope.launch {
            repository.updateQuotationStatus(id, status.code)
            _snackbar.emit("Status diubah ke ${status.label}")
        }
    }

    fun deleteQuotation(id: Long) {
        viewModelScope.launch {
            repository.deleteQuotation(id)
            if (_draft.value.editingQuoteId == id) {
                _draft.update { it.copy(editingQuoteId = null, editingQuoteNumber = null) }
            }
            _snackbar.emit("Penawaran dihapus dari perangkat")
        }
    }

    fun saveProductPrice(product: ProductPriceEntity, isNew: Boolean = false) {
        viewModelScope.launch {
            repository.saveProductPrice(product)
            _snackbar.emit(
                if (isNew) "Produk ${product.name} ditambahkan"
                else "Produk ${product.name} diperbarui"
            )
        }
    }

    fun deleteProductPrice(product: ProductPriceEntity) {
        val currentProducts = uiState.value.products
        if (currentProducts.size <= 1) {
            viewModelScope.launch { _snackbar.emit("Minimal harus ada 1 produk di daftar harga") }
            return
        }
        viewModelScope.launch {
            repository.deleteProductPrice(product.id)
            if (_draft.value.productId == product.id) {
                val fallback = currentProducts.firstOrNull { it.id != product.id }
                if (fallback != null) {
                    _draft.update {
                        it.copy(
                            productId = fallback.id,
                            sides = fallback.defaultSides,
                            thickness = fallback.defaultThickness,
                            finishing = fallback.defaultFinishing,
                            baseProductPriceOverride = ""
                        )
                    }
                }
            }
            _snackbar.emit("Produk ${product.name} dihapus")
        }
    }

    fun resetProductPrices() {
        viewModelScope.launch {
            repository.resetProductPrices()
            _snackbar.emit("Harga produk bawaan dikembalikan ke default")
        }
    }

    fun saveMaterialPrice(material: MaterialPriceEntity, isNew: Boolean = false) {
        viewModelScope.launch {
            repository.saveMaterialPrice(material)
            _snackbar.emit(
                if (isNew) "Bahan ${material.name} ditambahkan"
                else "Bahan ${material.name} diperbarui"
            )
        }
    }

    fun deleteMaterialPrice(material: MaterialPriceEntity) {
        viewModelScope.launch {
            repository.deleteMaterialPrice(material.id)
            _draft.update { old -> old.copy(materials = old.materials - material.id) }
            _snackbar.emit("Bahan ${material.name} dihapus")
        }
    }

    fun resetMaterialPrices() {
        viewModelScope.launch {
            repository.resetMaterialPrices()
            _snackbar.emit("Harga bahan bawaan dikembalikan ke default")
        }
    }

    fun saveWorkshopSettings(settings: WorkshopSettingsEntity) {
        viewModelScope.launch {
            repository.saveWorkshopSettings(settings)
            _snackbar.emit("Profil workshop disimpan")
        }
    }

    private fun buildDefaultDraft(
        product: ProductPriceEntity,
        materialsCatalog: List<MaterialPriceEntity>,
        settings: WorkshopSettingsEntity
    ): QuoteDraft {
        val enabledIds = product.defaultMaterialIdsCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
        return QuoteDraft(
            productId = product.id,
            sides = product.defaultSides,
            thickness = product.defaultThickness,
            finishing = product.defaultFinishing,
            materials = materialsCatalog.associate { mat ->
                mat.id to MaterialLineInput(
                    id = mat.id,
                    name = mat.name,
                    unitName = mat.unitName,
                    unitPrice = mat.unitPrice,
                    description = mat.description,
                    enabled = enabledIds.contains(mat.id)
                )
            },
            marginPercentInput = Formatters.decimal(product.defaultMarginPercent).replace(",", "."),
            taxPercentInput = Formatters.decimal(settings.defaultTaxPercent).replace(",", ".")
        )
    }
}
