package com.example.domain

import com.example.data.local.DefaultCatalogData
import com.example.data.local.QuotationEntity
import org.json.JSONArray
import org.json.JSONObject

enum class QuotationStatus(val code: String, val label: String) {
    DRAFT("DRAFT", "Draft"),
    SENT("DIKIRIM", "Dikirim"),
    APPROVED("DISETUJUI", "Disetujui"),
    COMPLETED("SELESAI", "Selesai");

    companion object {
        fun fromCode(code: String): QuotationStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DRAFT
    }
}

data class MaterialLineInput(
    val id: String,
    val name: String,
    val unitName: String,
    val unitPrice: Long,
    val description: String,
    val enabled: Boolean,
    val manualQtyOverride: String = "" // Blank = auto-calculated from dimensions
)

data class MaterialLineCalculation(
    val id: String,
    val name: String,
    val unitName: String,
    val unitPrice: Long,
    val enabled: Boolean,
    val autoQty: Double,
    val effectiveQty: Double,
    val isManualQty: Boolean,
    val subtotal: Long
)

data class QuoteDraft(
    val editingQuoteId: Long? = null,
    val editingQuoteNumber: String? = null,
    val productId: String = DefaultCatalogData.PRODUCT_NEONBOX,
    val customerName: String = "",
    val customerWhatsapp: String = "",
    val widthInput: String = "2",
    val heightInput: String = "1",
    val letterHeightCmInput: String = "30",
    val letterCountInput: String = "10",
    val quantityInput: String = "1",
    val sides: Int = 1,
    val includeThicknessFactor: Boolean = true,
    val thickness: String = "3 mm",
    val finishing: String = "List Aluminium",
    val notes: String = "",
    val includeBaseProductPrice: Boolean = true,
    val baseProductPriceOverride: String = "", // Blank = use saved DB price per m² / cm
    val materials: Map<String, MaterialLineInput> = emptyMap(),
    val designFeeInput: String = "100000",
    val installationFeeInput: String = "350000",
    val discountIsPercent: Boolean = true,
    val discountInput: String = "0",
    val marginPercentInput: String = "30",
    val includeTax: Boolean = true,
    val taxPercentInput: String = "11"
)

data class QuoteCalculation(
    val productId: String,
    val productName: String,
    val pricingMode: String,
    val isPerCm: Boolean,
    val widthMeters: Double,
    val heightMeters: Double,
    val letterHeightCm: Double,
    val letterCount: Int,
    val totalCm: Double,
    val areaPerUnit: Double,
    val totalArea: Double,
    val quantity: Int,
    val sides: Int,
    val sidesMultiplier: Double,
    val includeThicknessFactor: Boolean,
    val thickness: String,
    val thicknessFactor: Double,
    val finishing: String,
    val includeBaseProductPrice: Boolean,
    val baseProductPricePerMeter: Long,
    val baseProductTotal: Long,
    val materialLines: List<MaterialLineCalculation>,
    val materialsTotal: Long,
    val designFee: Long,
    val installationFee: Long,
    val productionCost: Long,
    val marginPercent: Double,
    val grossProfit: Long,
    val priceBeforeDiscount: Long,
    val discountIsPercent: Boolean,
    val discountInput: Double,
    val discountAmount: Long,
    val subtotalBeforeTax: Long,
    val estimatedProfit: Long,
    val isLoss: Boolean,
    val includeTax: Boolean,
    val taxPercent: Double,
    val taxAmount: Long,
    val grandTotal: Long,
    val pricePerUnit: Long
)

object MaterialsJsonCodec {
    fun encode(lines: List<MaterialLineCalculation>): String {
        val arr = JSONArray()
        lines.filter { it.enabled && it.effectiveQty > 0.0 }.forEach { line ->
            val obj = JSONObject().apply {
                put("id", line.id)
                put("name", line.name)
                put("unitName", line.unitName)
                put("unitPrice", line.unitPrice)
                put("enabled", line.enabled)
                put("autoQty", line.autoQty)
                put("effectiveQty", line.effectiveQty)
                put("isManualQty", line.isManualQty)
                put("subtotal", line.subtotal)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decode(json: String): List<MaterialLineCalculation> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { index ->
                val obj = arr.getJSONObject(index)
                MaterialLineCalculation(
                    id = obj.optString("id"),
                    name = obj.optString("name"),
                    unitName = obj.optString("unitName"),
                    unitPrice = obj.optLong("unitPrice"),
                    enabled = obj.optBoolean("enabled", true),
                    autoQty = obj.optDouble("autoQty", 0.0),
                    effectiveQty = obj.optDouble("effectiveQty", 0.0),
                    isManualQty = obj.optBoolean("isManualQty", false),
                    subtotal = obj.optLong("subtotal")
                )
            }
        }.getOrDefault(emptyList())
    }
}

fun QuoteCalculation.toEntity(
    quoteNumber: String,
    draft: QuoteDraft,
    status: QuotationStatus = QuotationStatus.DRAFT,
    existingId: Long = 0L,
    createdAt: Long = System.currentTimeMillis()
): QuotationEntity {
    return QuotationEntity(
        id = existingId,
        quoteNumber = quoteNumber,
        createdAt = createdAt,
        status = status.code,
        productId = productId,
        productName = productName,
        customerName = draft.customerName.trim().ifBlank { "Pelanggan Umum" },
        customerWhatsapp = draft.customerWhatsapp.trim(),
        widthMeters = widthMeters,
        heightMeters = heightMeters,
        areaPerUnit = areaPerUnit,
        quantity = quantity,
        sides = sides,
        thickness = thickness,
        finishing = finishing,
        notes = draft.notes.trim(),
        includeBaseProductPrice = includeBaseProductPrice,
        baseProductPricePerMeter = baseProductPricePerMeter,
        baseProductTotal = baseProductTotal,
        materialsJson = MaterialsJsonCodec.encode(materialLines),
        materialsTotal = materialsTotal,
        designFee = designFee,
        installationFee = installationFee,
        discountIsPercent = discountIsPercent,
        discountInput = discountInput,
        discountAmount = discountAmount,
        marginPercent = marginPercent,
        includeTax = includeTax,
        taxPercent = taxPercent,
        productionCost = productionCost,
        grossProfit = grossProfit,
        estimatedProfit = estimatedProfit,
        subtotalBeforeTax = subtotalBeforeTax,
        taxAmount = taxAmount,
        grandTotal = grandTotal,
        pricePerUnit = pricePerUnit,
        pricingMode = pricingMode,
        letterHeightCm = letterHeightCm,
        letterCount = letterCount,
        includeThicknessFactor = includeThicknessFactor
    )
}
