package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "product_prices")
data class ProductPriceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val subtitle: String,
    val pricePerMeter: Long,
    val defaultMarginPercent: Double,
    val defaultSides: Int,
    val allowTwoSides: Boolean,
    val defaultThickness: String,
    val defaultFinishing: String,
    val defaultMaterialIdsCsv: String,
    val sortOrder: Int,
    val pricingMode: String = "M2"
)

@Entity(tableName = "material_prices")
data class MaterialPriceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val unitName: String,
    val unitPrice: Long,
    val description: String,
    val sortOrder: Int
)

@Entity(tableName = "workshop_settings")
data class WorkshopSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val businessName: String,
    val tagline: String,
    val phone: String,
    val address: String,
    val email: String,
    val bankInfo: String,
    val defaultTaxPercent: Double,
    val defaultMarginPercent: Double,
    val quoteValidityDays: Int
)

@Entity(tableName = "quotations")
data class QuotationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quoteNumber: String,
    val createdAt: Long,
    val status: String,
    val productId: String,
    val productName: String,
    val customerName: String,
    val customerWhatsapp: String,
    val widthMeters: Double,
    val heightMeters: Double,
    val areaPerUnit: Double,
    val quantity: Int,
    val sides: Int,
    val thickness: String,
    val finishing: String,
    val notes: String,
    val includeBaseProductPrice: Boolean,
    val baseProductPricePerMeter: Long,
    val baseProductTotal: Long,
    val materialsJson: String,
    val materialsTotal: Long,
    val designFee: Long,
    val installationFee: Long,
    val discountIsPercent: Boolean,
    val discountInput: Double,
    val discountAmount: Long,
    val marginPercent: Double,
    val includeTax: Boolean,
    val taxPercent: Double,
    val productionCost: Long,
    val grossProfit: Long,
    val estimatedProfit: Long,
    val subtotalBeforeTax: Long,
    val taxAmount: Long,
    val grandTotal: Long,
    val pricePerUnit: Long,
    val pricingMode: String = "M2",
    val letterHeightCm: Double = 0.0,
    val letterCount: Int = 0,
    val includeThicknessFactor: Boolean = true
)
