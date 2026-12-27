package com.example.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.local.QuotationEntity
import com.example.data.local.WorkshopSettingsEntity
import com.example.domain.Formatters
import com.example.domain.MaterialsJsonCodec
import com.example.domain.QuoteCalculation
import com.example.domain.QuoteDraft

object QuoteSharer {

    fun buildTextFromCalculation(
        quoteNumber: String,
        draft: QuoteDraft,
        calc: QuoteCalculation,
        settings: WorkshopSettingsEntity,
        includeInternalMargin: Boolean = false
    ): String {
        val sb = StringBuilder()
        sb.appendLine("*PENAWARAN HARGA - ${settings.businessName}*")
        sb.appendLine(settings.tagline)
        sb.appendLine("--------------------------------")
        sb.appendLine("No. Penawaran : $quoteNumber")
        sb.appendLine("Tanggal       : ${Formatters.dateOnly(System.currentTimeMillis())}")
        sb.appendLine("Kepada        : ${draft.customerName.trim().ifBlank { "Pelanggan" }}")
        if (draft.customerWhatsapp.isNotBlank()) {
            sb.appendLine("No. WhatsApp  : ${draft.customerWhatsapp.trim()}")
        }
        sb.appendLine()
        sb.appendLine("*DETAIL PRODUK*")
        if (calc.isPerCm) {
            sb.appendLine("Produk        : ${calc.productName} (Hitung per cm)")
            sb.appendLine("Ukuran Huruf  : Tinggi ${Formatters.decimal(calc.letterHeightCm)} cm × ${calc.letterCount} huruf")
            sb.appendLine("Total         : ${Formatters.decimal(calc.totalCm)} cm (${calc.quantity} set)")
        } else {
            sb.appendLine("Produk        : ${calc.productName} (${calc.sides} Sisi)")
            sb.appendLine("Ukuran        : ${Formatters.decimal(calc.widthMeters)} m × ${Formatters.decimal(calc.heightMeters)} m (${Formatters.area(calc.areaPerUnit)})")
            sb.appendLine("Jumlah        : ${calc.quantity} unit (Total ${Formatters.area(calc.totalArea)})")
        }
        if (calc.includeThicknessFactor) {
            sb.appendLine("Ketebalan     : ${calc.thickness}")
        }
        sb.appendLine("Finishing     : ${calc.finishing}")
        if (draft.notes.isNotBlank()) {
            sb.appendLine("Catatan       : ${draft.notes.trim()}")
        }
        sb.appendLine()
        sb.appendLine("*RINCIAN KOMPONEN*")
        val activeMaterials = calc.materialLines.filter { it.enabled && it.effectiveQty > 0.0 }
        if (activeMaterials.isNotEmpty()) {
            activeMaterials.forEach { m ->
                sb.appendLine("- ${m.name}: ${Formatters.decimal(m.effectiveQty)} ${m.unitName}")
            }
        }
        if (calc.designFee > 0L) {
            sb.appendLine("- Biaya Desain: ${Formatters.rupiah(calc.designFee)}")
        }
        if (calc.installationFee > 0L) {
            sb.appendLine("- Biaya Pemasangan: ${Formatters.rupiah(calc.installationFee)}")
        }
        sb.appendLine()
        sb.appendLine("*RINGKASAN BIAYA*")
        if (includeInternalMargin) {
            sb.appendLine("Biaya Produksi (HPP) : ${Formatters.rupiah(calc.productionCost)}")
            sb.appendLine("Margin (${Formatters.decimal(calc.marginPercent)}%)      : ${Formatters.rupiah(calc.grossProfit)}")
            sb.appendLine("Estimasi Laba Bersih : ${Formatters.rupiah(calc.estimatedProfit)}")
        }
        sb.appendLine("Subtotal             : ${Formatters.rupiah(calc.priceBeforeDiscount)}")
        if (calc.discountAmount > 0L) {
            val discLabel = if (calc.discountIsPercent) "${Formatters.decimal(calc.discountInput)}%" else "Nominal"
            sb.appendLine("Diskon ($discLabel)        : -${Formatters.rupiah(calc.discountAmount)}")
        }
        if (calc.includeTax && calc.taxAmount > 0L) {
            sb.appendLine("PPN (${Formatters.decimal(calc.taxPercent)}%)          : ${Formatters.rupiah(calc.taxAmount)}")
        }
        sb.appendLine("--------------------------------")
        sb.appendLine("*TOTAL PENAWARAN     : ${Formatters.rupiah(calc.grandTotal)}*")
        if (calc.quantity > 1) {
            sb.appendLine("Harga per Unit       : ${Formatters.rupiah(calc.pricePerUnit)}")
        }
        sb.appendLine()
        sb.appendLine("Masa berlaku: ${settings.quoteValidityDays} hari.")
        if (settings.bankInfo.isNotBlank()) {
            sb.appendLine("Pembayaran: ${settings.bankInfo}")
        }
        sb.appendLine("Info & Order: ${settings.phone}")
        sb.appendLine("Terima kasih telah mempercayakan kepada ${settings.businessName}.")
        return sb.toString()
    }

    fun buildTextFromEntity(
        entity: QuotationEntity,
        settings: WorkshopSettingsEntity,
        includeInternalMargin: Boolean = false
    ): String {
        val sb = StringBuilder()
        val materials = MaterialsJsonCodec.decode(entity.materialsJson)
        sb.appendLine("*PENAWARAN HARGA - ${settings.businessName}*")
        sb.appendLine(settings.tagline)
        sb.appendLine("--------------------------------")
        sb.appendLine("No. Penawaran : ${entity.quoteNumber}")
        sb.appendLine("Tanggal       : ${Formatters.dateOnly(entity.createdAt)}")
        sb.appendLine("Kepada        : ${entity.customerName}")
        if (entity.customerWhatsapp.isNotBlank()) {
            sb.appendLine("No. WhatsApp  : ${entity.customerWhatsapp}")
        }
        sb.appendLine()
        sb.appendLine("*DETAIL PRODUK*")
        if (entity.pricingMode.equals("CM", ignoreCase = true)) {
            val totalCm = entity.letterHeightCm * entity.letterCount * entity.quantity
            sb.appendLine("Produk        : ${entity.productName} (Hitung per cm)")
            sb.appendLine("Ukuran Huruf  : Tinggi ${Formatters.decimal(entity.letterHeightCm)} cm × ${entity.letterCount} huruf")
            sb.appendLine("Total         : ${Formatters.decimal(totalCm)} cm (${entity.quantity} set)")
        } else {
            sb.appendLine("Produk        : ${entity.productName} (${entity.sides} Sisi)")
            sb.appendLine("Ukuran        : ${Formatters.decimal(entity.widthMeters)} m × ${Formatters.decimal(entity.heightMeters)} m (${Formatters.area(entity.areaPerUnit)})")
            sb.appendLine("Jumlah        : ${entity.quantity} unit")
        }
        if (entity.includeThicknessFactor) {
            sb.appendLine("Ketebalan     : ${entity.thickness}")
        }
        sb.appendLine("Finishing     : ${entity.finishing}")
        if (entity.notes.isNotBlank()) {
            sb.appendLine("Catatan       : ${entity.notes}")
        }
        if (materials.isNotEmpty() || entity.designFee > 0L || entity.installationFee > 0L) {
            sb.appendLine()
            sb.appendLine("*RINCIAN KOMPONEN*")
            materials.forEach { m ->
                sb.appendLine("- ${m.name}: ${Formatters.decimal(m.effectiveQty)} ${m.unitName}")
            }
            if (entity.designFee > 0L) {
                sb.appendLine("- Biaya Desain: ${Formatters.rupiah(entity.designFee)}")
            }
            if (entity.installationFee > 0L) {
                sb.appendLine("- Biaya Pemasangan: ${Formatters.rupiah(entity.installationFee)}")
            }
        }
        sb.appendLine()
        sb.appendLine("*RINGKASAN BIAYA*")
        if (includeInternalMargin) {
            sb.appendLine("Biaya Produksi (HPP) : ${Formatters.rupiah(entity.productionCost)}")
            sb.appendLine("Estimasi Laba Bersih : ${Formatters.rupiah(entity.estimatedProfit)}")
        }
        if (entity.discountAmount > 0L) {
            val discLabel = if (entity.discountIsPercent) "${Formatters.decimal(entity.discountInput)}%" else "Nominal"
            sb.appendLine("Diskon ($discLabel)        : -${Formatters.rupiah(entity.discountAmount)}")
        }
        if (entity.includeTax && entity.taxAmount > 0L) {
            sb.appendLine("PPN (${Formatters.decimal(entity.taxPercent)}%)          : ${Formatters.rupiah(entity.taxAmount)}")
        }
        sb.appendLine("--------------------------------")
        sb.appendLine("*TOTAL PENAWARAN     : ${Formatters.rupiah(entity.grandTotal)}*")
        if (entity.quantity > 1) {
            sb.appendLine("Harga per Unit       : ${Formatters.rupiah(entity.pricePerUnit)}")
        }
        sb.appendLine()
        sb.appendLine("Masa berlaku: ${settings.quoteValidityDays} hari.")
        if (settings.bankInfo.isNotBlank()) {
            sb.appendLine("Pembayaran: ${settings.bankInfo}")
        }
        sb.appendLine("Info & Order: ${settings.phone}")
        return sb.toString()
    }

    fun sharePlainText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan Penawaran"))
    }

    fun shareToWhatsApp(context: Context, phoneRaw: String, text: String) {
        val normalized = Formatters.normalizeWhatsappNumber(phoneRaw)
        val url = if (normalized.isNotBlank()) {
            "https://wa.me/$normalized?text=${Uri.encode(text)}"
        } else {
            "https://wa.me/?text=${Uri.encode(text)}"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(
                context,
                "WhatsApp tidak ditemukan, membuka menu bagikan...",
                Toast.LENGTH_SHORT
            ).show()
            sharePlainText(context, "Penawaran Pratama Print", text)
        }
    }
}
