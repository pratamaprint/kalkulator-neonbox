package com.example.domain

import com.example.data.local.DefaultCatalogData
import com.example.data.local.MaterialPriceEntity
import com.example.data.local.ProductPriceEntity
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToLong

object PricingCalculator {

    fun autoQuantityForMaterial(
        materialId: String,
        isPerCm: Boolean,
        widthMeters: Double,
        heightMeters: Double,
        letterHeightCm: Double,
        letterCount: Int,
        quantity: Int,
        sides: Int
    ): Double {
        if (quantity <= 0) return 0.0
        val effectiveSides = if (sides >= 2) 2 else 1

        if (isPerCm) {
            if (letterHeightCm <= 0.0 || letterCount <= 0) return 0.0
            val heightM = letterHeightCm / 100.0
            val avgWidthM = heightM * 0.72
            val approxFaceArea = (heightM * avgWidthM) * letterCount * quantity
            val ledModules = max(2.0, ceil(approxFaceArea * 28.0))
            return when (materialId) {
                DefaultCatalogData.MAT_AKRILIK -> approxFaceArea * 1.15
                DefaultCatalogData.MAT_LED -> ledModules
                DefaultCatalogData.MAT_TRAFO -> max(1.0, ceil(ledModules / 40.0))
                DefaultCatalogData.MAT_RANGKA -> max(1.0, ceil(avgWidthM * letterCount * quantity * 1.2))
                DefaultCatalogData.MAT_FLEXI -> approxFaceArea
                DefaultCatalogData.MAT_ACP -> approxFaceArea
                DefaultCatalogData.MAT_STIKER -> approxFaceArea
                else -> letterHeightCm * letterCount * quantity
            }
        }

        val areaPerUnit = max(0.0, widthMeters * heightMeters)
        if (areaPerUnit <= 0.0) return 0.0
        val ledModules = ceil(areaPerUnit * 16.0) * effectiveSides * quantity
        return when (materialId) {
            DefaultCatalogData.MAT_AKRILIK -> areaPerUnit * effectiveSides * quantity
            DefaultCatalogData.MAT_LED -> ledModules
            DefaultCatalogData.MAT_TRAFO -> max(1.0, ceil(ledModules / 40.0))
            DefaultCatalogData.MAT_RANGKA -> (2.0 * (widthMeters + heightMeters)) * quantity
            DefaultCatalogData.MAT_FLEXI -> areaPerUnit * effectiveSides * quantity
            DefaultCatalogData.MAT_ACP -> areaPerUnit * quantity
            DefaultCatalogData.MAT_STIKER -> areaPerUnit * effectiveSides * quantity
            else -> areaPerUnit * quantity
        }
    }

    fun calculate(
        draft: QuoteDraft,
        products: List<ProductPriceEntity>,
        materialsCatalog: List<MaterialPriceEntity>
    ): QuoteCalculation {
        val product = products.firstOrNull { it.id == draft.productId }
            ?: DefaultCatalogData.defaultProducts.firstOrNull { it.id == draft.productId }
            ?: DefaultCatalogData.defaultProducts.first()

        val isPerCm = product.pricingMode.equals(DefaultCatalogData.PRICING_MODE_CM, ignoreCase = true)
        val width = Formatters.parseFlexibleDouble(draft.widthInput, 0.0)
        val height = Formatters.parseFlexibleDouble(draft.heightInput, 0.0)
        val letterHeightCm = Formatters.parseFlexibleDouble(draft.letterHeightCmInput, 0.0)
        val letterCount = Formatters.parseFlexibleLong(draft.letterCountInput, 0L).toInt().coerceIn(0, 9999)
        val qty = max(1, Formatters.parseFlexibleLong(draft.quantityInput, 1L).toInt().coerceAtMost(9999))
        val effectiveSides = if (product.allowTwoSides && draft.sides >= 2) 2 else 1
        val sidesMultiplier = if (effectiveSides == 2) 1.8 else 1.0
        val thicknessFactor = if (draft.includeThicknessFactor) {
            DefaultCatalogData.thicknessPriceFactor(draft.thickness)
        } else {
            1.0
        }

        val totalCm = if (isPerCm) letterHeightCm * letterCount * qty else 0.0
        val areaPerUnit = if (isPerCm) {
            val hM = letterHeightCm / 100.0
            (hM * (hM * 0.72)) * letterCount
        } else {
            width * height
        }
        val totalArea = areaPerUnit * qty

        val basePriceUnit = if (draft.baseProductPriceOverride.isNotBlank()) {
            Formatters.parseFlexibleLong(draft.baseProductPriceOverride, product.pricePerMeter)
        } else {
            product.pricePerMeter
        }

        val baseProductTotal = if (!draft.includeBaseProductPrice) {
            0L
        } else if (isPerCm) {
            if (totalCm > 0.0) (totalCm * thicknessFactor * basePriceUnit).roundToLong() else 0L
        } else {
            if (totalArea > 0.0) (areaPerUnit * sidesMultiplier * thicknessFactor * qty * basePriceUnit).roundToLong() else 0L
        }

        val materialLines = materialsCatalog.map { catalogItem ->
            val input = draft.materials[catalogItem.id]
            val enabled = input?.enabled ?: false
            val unitPrice = input?.unitPrice ?: catalogItem.unitPrice
            val autoQty = autoQuantityForMaterial(
                materialId = catalogItem.id,
                isPerCm = isPerCm,
                widthMeters = width,
                heightMeters = height,
                letterHeightCm = letterHeightCm,
                letterCount = letterCount,
                quantity = qty,
                sides = effectiveSides
            )
            val isManual = input != null && input.manualQtyOverride.isNotBlank()
            val effectiveQty = if (isManual) {
                Formatters.parseFlexibleDouble(input!!.manualQtyOverride, 0.0)
            } else {
                autoQty
            }
            val subtotal = if (enabled && effectiveQty > 0.0) {
                (effectiveQty * unitPrice).roundToLong()
            } else {
                0L
            }
            MaterialLineCalculation(
                id = catalogItem.id,
                name = catalogItem.name,
                unitName = catalogItem.unitName,
                unitPrice = unitPrice,
                enabled = enabled,
                autoQty = autoQty,
                effectiveQty = effectiveQty,
                isManualQty = isManual,
                subtotal = subtotal
            )
        }

        val materialsTotal = materialLines.sumOf { it.subtotal }
        val designFee = Formatters.parseFlexibleLong(draft.designFeeInput, 0L)
        val installationFee = Formatters.parseFlexibleLong(draft.installationFeeInput, 0L)

        val productionCost = baseProductTotal + materialsTotal + designFee + installationFee

        val marginPercent = Formatters.parseFlexibleDouble(draft.marginPercentInput, 0.0).coerceIn(0.0, 500.0)
        val grossProfit = (productionCost * (marginPercent / 100.0)).roundToLong()
        val priceBeforeDiscount = productionCost + grossProfit

        val discountInputVal = Formatters.parseFlexibleDouble(draft.discountInput, 0.0)
        val discountAmount = if (draft.discountIsPercent) {
            val pct = discountInputVal.coerceIn(0.0, 100.0)
            (priceBeforeDiscount * (pct / 100.0)).roundToLong()
        } else {
            discountInputVal.roundToLong().coerceIn(0L, priceBeforeDiscount)
        }

        val subtotalBeforeTax = max(0L, priceBeforeDiscount - discountAmount)
        val estimatedProfit = subtotalBeforeTax - productionCost
        val isLoss = estimatedProfit < 0L

        val taxPercent = if (draft.includeTax) {
            Formatters.parseFlexibleDouble(draft.taxPercentInput, 0.0).coerceIn(0.0, 50.0)
        } else {
            0.0
        }
        val taxAmount = if (draft.includeTax) {
            (subtotalBeforeTax * (taxPercent / 100.0)).roundToLong()
        } else {
            0L
        }

        val grandTotal = subtotalBeforeTax + taxAmount
        val pricePerUnit = if (qty > 0) (grandTotal.toDouble() / qty).roundToLong() else grandTotal

        return QuoteCalculation(
            productId = product.id,
            productName = product.name,
            pricingMode = product.pricingMode,
            isPerCm = isPerCm,
            widthMeters = width,
            heightMeters = height,
            letterHeightCm = letterHeightCm,
            letterCount = letterCount,
            totalCm = totalCm,
            areaPerUnit = areaPerUnit,
            totalArea = totalArea,
            quantity = qty,
            sides = effectiveSides,
            sidesMultiplier = sidesMultiplier,
            includeThicknessFactor = draft.includeThicknessFactor,
            thickness = if (draft.includeThicknessFactor) draft.thickness else "Standar",
            thicknessFactor = thicknessFactor,
            finishing = draft.finishing,
            includeBaseProductPrice = draft.includeBaseProductPrice,
            baseProductPricePerMeter = basePriceUnit,
            baseProductTotal = baseProductTotal,
            materialLines = materialLines,
            materialsTotal = materialsTotal,
            designFee = designFee,
            installationFee = installationFee,
            productionCost = productionCost,
            marginPercent = marginPercent,
            grossProfit = grossProfit,
            priceBeforeDiscount = priceBeforeDiscount,
            discountIsPercent = draft.discountIsPercent,
            discountInput = discountInputVal,
            discountAmount = discountAmount,
            subtotalBeforeTax = subtotalBeforeTax,
            estimatedProfit = estimatedProfit,
            isLoss = isLoss,
            includeTax = draft.includeTax,
            taxPercent = taxPercent,
            taxAmount = taxAmount,
            grandTotal = grandTotal,
            pricePerUnit = pricePerUnit
        )
    }
}
