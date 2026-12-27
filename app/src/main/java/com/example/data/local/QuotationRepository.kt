package com.example.data.local

import kotlinx.coroutines.flow.Flow

class QuotationRepository(
    private val productDao: ProductPriceDao,
    private val materialDao: MaterialPriceDao,
    private val settingsDao: WorkshopSettingsDao,
    private val quotationDao: QuotationDao
) {
    val products: Flow<List<ProductPriceEntity>> = productDao.observeAll()
    val materials: Flow<List<MaterialPriceEntity>> = materialDao.observeAll()
    val workshopSettings: Flow<WorkshopSettingsEntity?> = settingsDao.observe()
    val quotations: Flow<List<QuotationEntity>> = quotationDao.observeAll()

    suspend fun ensureSeeded() {
        if (productDao.count() == 0) {
            productDao.upsertAll(DefaultCatalogData.defaultProducts)
        }
        if (materialDao.count() == 0) {
            materialDao.upsertAll(DefaultCatalogData.defaultMaterials)
        }
        if (settingsDao.getOnce() == null) {
            settingsDao.upsert(DefaultCatalogData.defaultWorkshopSettings)
        }
    }

    suspend fun saveProductPrice(entity: ProductPriceEntity) = productDao.upsert(entity)

    suspend fun deleteProductPrice(id: String) = productDao.deleteById(id)

    suspend fun resetProductPrices() = productDao.upsertAll(DefaultCatalogData.defaultProducts)

    suspend fun saveMaterialPrice(entity: MaterialPriceEntity) = materialDao.upsert(entity)

    suspend fun deleteMaterialPrice(id: String) = materialDao.deleteById(id)

    suspend fun resetMaterialPrices() = materialDao.upsertAll(DefaultCatalogData.defaultMaterials)

    suspend fun saveWorkshopSettings(entity: WorkshopSettingsEntity) = settingsDao.upsert(entity)

    suspend fun saveQuotation(entity: QuotationEntity): Long = quotationDao.insert(entity)

    suspend fun updateQuotationStatus(id: Long, status: String) =
        quotationDao.updateStatus(id, status)

    suspend fun deleteQuotation(id: Long) = quotationDao.deleteById(id)

    suspend fun nextQuoteNumber(prefix: String): String {
        val nextSeq = quotationDao.count() + 1
        return "$prefix-${nextSeq.toString().padStart(3, '0')}"
    }
}
