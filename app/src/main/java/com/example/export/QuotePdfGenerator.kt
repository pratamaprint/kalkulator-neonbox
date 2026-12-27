package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.local.QuotationEntity
import com.example.data.local.WorkshopSettingsEntity
import com.example.domain.Formatters
import com.example.domain.MaterialsJsonCodec
import java.io.File
import java.io.FileOutputStream

object QuotePdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_H = 36f

    private val NAVY = Color.parseColor("#0F172A")
    private val SLATE = Color.parseColor("#334155")
    private val MUTED = Color.parseColor("#64748B")
    private val BORDER = Color.parseColor("#CBD5E1")
    private val SURFACE = Color.parseColor("#F1F5F9")
    private val AMBER = Color.parseColor("#D97706")
    private val CYAN = Color.parseColor("#0284C7")
    private val EMERALD = Color.parseColor("#059669")
    private val ROSE = Color.parseColor("#DC2626")

    fun generateAndShare(
        context: Context,
        entity: QuotationEntity,
        settings: WorkshopSettingsEntity,
        includeInternalCost: Boolean = false
    ) {
        runCatching {
            val file = generatePdfFile(context, entity, settings, includeInternalCost)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Penawaran ${entity.quoteNumber} - ${settings.businessName}")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Berikut terlampir surat penawaran harga ${entity.quoteNumber} untuk ${entity.customerName}."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Bagikan PDF Penawaran"))
        }.onFailure { err ->
            Toast.makeText(
                context,
                "Gagal membuat PDF: ${err.localizedMessage ?: "Kesalahan tidak diketahui"}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun generatePdfFile(
        context: Context,
        entity: QuotationEntity,
        settings: WorkshopSettingsEntity,
        includeInternalCost: Boolean
    ): File {
        val logoBitmap = runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.ic_pratama_logo)
        }.getOrNull()

        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = pdf.startPage(pageInfo)
        drawPage(page.canvas, entity, settings, includeInternalCost, logoBitmap)
        pdf.finishPage(page)
        logoBitmap?.recycle()

        val folder = File(context.cacheDir, "quotes").apply { if (!exists()) mkdirs() }
        val safeName = entity.quoteNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val file = File(folder, "Penawaran_${safeName}.pdf")
        FileOutputStream(file).use { out ->
            pdf.writeTo(out)
        }
        pdf.close()
        return file
    }

    private fun drawPage(
        canvas: Canvas,
        entity: QuotationEntity,
        settings: WorkshopSettingsEntity,
        includeInternalCost: Boolean,
        logoBitmap: Bitmap?
    ) {
        val rightX = PAGE_WIDTH - MARGIN_H
        val contentWidth = PAGE_WIDTH - (MARGIN_H * 2)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
            color = BORDER
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Header Navy Band
        fillPaint.color = NAVY
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 118f, fillPaint)

        // Accent strip below header
        fillPaint.color = AMBER
        canvas.drawRect(0f, 118f, PAGE_WIDTH * 0.65f, 123f, fillPaint)
        fillPaint.color = CYAN
        canvas.drawRect(PAGE_WIDTH * 0.65f, 118f, PAGE_WIDTH.toFloat(), 123f, fillPaint)

        // Brand logo & title
        val textStartX = if (logoBitmap != null) {
            val logoRect = RectF(MARGIN_H, 27f, MARGIN_H + 64f, 91f)
            canvas.drawBitmap(logoBitmap, null, logoRect, fillPaint)
            MARGIN_H + 76f
        } else {
            MARGIN_H
        }

        textPaint.color = Color.WHITE
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.textSize = 22f
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(settings.businessName.uppercase(), textStartX, 48f, textPaint)

        textPaint.color = Color.parseColor("#CBD5E1")
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textPaint.textSize = 9.5f
        canvas.drawText(settings.tagline, textStartX, 65f, textPaint)
        canvas.drawText(settings.address, textStartX, 82f, textPaint)
        canvas.drawText("WA: ${settings.phone}   •   ${settings.email}", textStartX, 97f, textPaint)

        // Quote badge on right
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.color = Color.parseColor("#FBBF24")
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.textSize = 11f
        canvas.drawText("SURAT PENAWARAN HARGA", rightX, 44f, textPaint)

        textPaint.color = Color.WHITE
        textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textPaint.textSize = 14f
        canvas.drawText(entity.quoteNumber, rightX, 66f, textPaint)

        textPaint.color = Color.parseColor("#CBD5E1")
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textPaint.textSize = 9.5f
        canvas.drawText("Tanggal: ${Formatters.dateOnly(entity.createdAt)}", rightX, 84f, textPaint)
        canvas.drawText("Berlaku: ${settings.quoteValidityDays} hari", rightX, 99f, textPaint)

        var y = 148f

        // Customer & Specs 2-column card
        val boxRect = RectF(MARGIN_H, y, rightX, y + 92f)
        fillPaint.color = SURFACE
        canvas.drawRoundRect(boxRect, 8f, 8f, fillPaint)
        canvas.drawRoundRect(boxRect, 8f, 8f, strokePaint)

        val midX = MARGIN_H + contentWidth * 0.48f
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = MUTED
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.textSize = 8.5f
        canvas.drawText("KEPADA PELANGGAN", MARGIN_H + 14f, y + 20f, textPaint)
        canvas.drawText("SPESIFIKASI PEKERJAAN", midX + 12f, y + 20f, textPaint)

        textPaint.color = NAVY
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.textSize = 13f
        canvas.drawText(entity.customerName, MARGIN_H + 14f, y + 40f, textPaint)

        textPaint.color = SLATE
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textPaint.textSize = 10f
        if (entity.customerWhatsapp.isNotBlank()) {
            canvas.drawText("WhatsApp: ${entity.customerWhatsapp}", MARGIN_H + 14f, y + 57f, textPaint)
        }
        val notesLine = if (entity.notes.isNotBlank()) "Catatan: ${entity.notes.take(45)}" else "Status: ${entity.status}"
        canvas.drawText(notesLine, MARGIN_H + 14f, y + 74f, textPaint)

        val isPerCm = entity.pricingMode.equals("CM", ignoreCase = true)
        textPaint.color = NAVY
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.textSize = 11.5f
        canvas.drawText(
            if (isPerCm) "${entity.productName} (Per cm)" else "${entity.productName} (${entity.sides} Sisi)",
            midX + 12f,
            y + 40f,
            textPaint
        )

        textPaint.color = SLATE
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textPaint.textSize = 9.8f
        canvas.drawText(
            if (isPerCm) {
                "Tinggi: ${Formatters.decimal(entity.letterHeightCm)} cm × ${entity.letterCount} huruf  |  ${entity.quantity} set"
            } else {
                "Ukuran: ${Formatters.decimal(entity.widthMeters)} × ${Formatters.decimal(entity.heightMeters)} m  |  Qty: ${entity.quantity} unit"
            },
            midX + 12f,
            y + 57f,
            textPaint
        )
        canvas.drawText(
            if (entity.includeThicknessFactor) {
                "Ketebalan: ${entity.thickness}  |  Finishing: ${entity.finishing}"
            } else {
                "Finishing: ${entity.finishing}"
            },
            midX + 12f,
            y + 74f,
            textPaint
        )

        y += 116f

        // Table Header
        val headerRect = RectF(MARGIN_H, y, rightX, y + 26f)
        fillPaint.color = NAVY
        canvas.drawRoundRect(headerRect, 4f, 4f, fillPaint)

        textPaint.color = Color.WHITE
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.textSize = 9.5f
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("URAIAN ITEM / KOMPONEN", MARGIN_H + 12f, y + 17f, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("QTY", rightX - 180f, y + 17f, textPaint)
        if (includeInternalCost) {
            canvas.drawText("BIAYA SATUAN", rightX - 95f, y + 17f, textPaint)
            canvas.drawText("SUBTOTAL", rightX - 12f, y + 17f, textPaint)
        } else {
            canvas.drawText("KETERANGAN", rightX - 12f, y + 17f, textPaint)
        }

        y += 26f

        val materials = MaterialsJsonCodec.decode(entity.materialsJson)
        var rowIndex = 0

        fun drawRow(label: String, qtyText: String, unitPriceText: String, subtotalText: String) {
            if (y > 620f) return
            if (rowIndex % 2 == 1) {
                fillPaint.color = SURFACE
                canvas.drawRect(MARGIN_H, y, rightX, y + 24f, fillPaint)
            }
            textPaint.color = NAVY
            textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textPaint.textSize = 9.5f
            textPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(label.take(46), MARGIN_H + 12f, y + 16f, textPaint)

            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.color = SLATE
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textPaint.textSize = 9f
            canvas.drawText(qtyText, rightX - 180f, y + 16f, textPaint)

            if (includeInternalCost) {
                canvas.drawText(unitPriceText, rightX - 95f, y + 16f, textPaint)
                textPaint.color = NAVY
                canvas.drawText(subtotalText, rightX - 12f, y + 16f, textPaint)
            } else {
                textPaint.color = SLATE
                canvas.drawText("Termasuk paket", rightX - 12f, y + 16f, textPaint)
            }

            strokePaint.color = Color.parseColor("#E2E8F0")
            canvas.drawLine(MARGIN_H, y + 24f, rightX, y + 24f, strokePaint)
            y += 24f
            rowIndex++
        }

        if (entity.includeBaseProductPrice && entity.baseProductTotal > 0L) {
            val baseQtyText = if (isPerCm) {
                "${Formatters.decimal(entity.letterHeightCm * entity.letterCount * entity.quantity)} cm"
            } else {
                "${Formatters.decimal(entity.areaPerUnit * entity.quantity)} m²"
            }
            val specNote = if (entity.includeThicknessFactor) {
                "${entity.thickness}, ${entity.finishing}"
            } else {
                entity.finishing
            }
            drawRow(
                label = "${entity.productName} ($specNote)",
                qtyText = baseQtyText,
                unitPriceText = Formatters.rupiah(entity.baseProductPricePerMeter),
                subtotalText = Formatters.rupiah(entity.baseProductTotal)
            )
        }

        materials.forEach { m ->
            drawRow(
                label = "Komponen ${m.name}",
                qtyText = "${Formatters.decimal(m.effectiveQty)} ${m.unitName}",
                unitPriceText = Formatters.rupiah(m.unitPrice),
                subtotalText = Formatters.rupiah(m.subtotal)
            )
        }

        if (entity.designFee > 0L) {
            drawRow(
                label = "Jasa Desain & Setting Layout",
                qtyText = "1 pkt",
                unitPriceText = Formatters.rupiah(entity.designFee),
                subtotalText = Formatters.rupiah(entity.designFee)
            )
        }

        if (entity.installationFee > 0L) {
            drawRow(
                label = "Jasa Pemasangan & Mobilisasi",
                qtyText = "1 pkt",
                unitPriceText = Formatters.rupiah(entity.installationFee),
                subtotalText = Formatters.rupiah(entity.installationFee)
            )
        }

        y += 20f

        // Summary block on right + Bank info on left
        val leftInfoWidth = contentWidth * 0.46f
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = NAVY
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.textSize = 9.5f
        canvas.drawText("Informasi Pembayaran", MARGIN_H, y + 12f, textPaint)

        textPaint.color = SLATE
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textPaint.textSize = 9.2f
        canvas.drawText(settings.bankInfo.ifBlank { "-" }.take(45), MARGIN_H, y + 28f, textPaint)
        canvas.drawText("DP minimal 50% sebelum produksi dimulai.", MARGIN_H, y + 44f, textPaint)
        canvas.drawText("Pelunasan setelah barang siap kirim / terpasang.", MARGIN_H, y + 58f, textPaint)

        val summaryLeft = MARGIN_H + leftInfoWidth + 20f
        var sy = y

        fun drawSummaryRow(label: String, value: String, valueColor: Int = NAVY, bold: Boolean = false) {
            textPaint.textAlign = Paint.Align.LEFT
            textPaint.color = if (bold) NAVY else MUTED
            textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
            textPaint.textSize = 9.5f
            canvas.drawText(label, summaryLeft, sy + 12f, textPaint)

            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.color = valueColor
            textPaint.typeface = Typeface.create(Typeface.MONOSPACE, if (bold) Typeface.BOLD else Typeface.NORMAL)
            textPaint.textSize = 9.5f
            canvas.drawText(value, rightX, sy + 12f, textPaint)
            sy += 20f
        }

        if (includeInternalCost) {
            drawSummaryRow("Biaya Produksi (HPP)", Formatters.rupiah(entity.productionCost))
            drawSummaryRow("Margin (${Formatters.decimal(entity.marginPercent)}%)", Formatters.rupiah(entity.grossProfit), EMERALD)
            drawSummaryRow(
                "Estimasi Laba Bersih",
                Formatters.rupiah(entity.estimatedProfit),
                if (entity.estimatedProfit < 0L) ROSE else EMERALD,
                bold = true
            )
            strokePaint.color = BORDER
            canvas.drawLine(summaryLeft, sy - 4f, rightX, sy - 4f, strokePaint)
            sy += 4f
        }

        val priceBeforeDisc = entity.subtotalBeforeTax + entity.discountAmount
        drawSummaryRow("Subtotal Penawaran", Formatters.rupiah(priceBeforeDisc))
        if (entity.discountAmount > 0L) {
            val dLabel = if (entity.discountIsPercent) "Diskon (${Formatters.decimal(entity.discountInput)}%)" else "Diskon Nominal"
            drawSummaryRow(dLabel, "-${Formatters.rupiah(entity.discountAmount)}", ROSE)
        }
        if (entity.includeTax && entity.taxAmount > 0L) {
            drawSummaryRow("PPN (${Formatters.decimal(entity.taxPercent)}%)", Formatters.rupiah(entity.taxAmount))
        }

        sy += 4f
        val totalRect = RectF(summaryLeft - 8f, sy, rightX, sy + 36f)
        fillPaint.color = NAVY
        canvas.drawRoundRect(totalRect, 6f, 6f, fillPaint)

        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = Color.parseColor("#FBBF24")
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.textSize = 9f
        canvas.drawText("TOTAL PENAWARAN", summaryLeft + 4f, sy + 22f, textPaint)

        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.color = Color.WHITE
        textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textPaint.textSize = 13f
        canvas.drawText(Formatters.rupiah(entity.grandTotal), rightX - 10f, sy + 23f, textPaint)

        if (entity.quantity > 1) {
            sy += 48f
            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.color = MUTED
            textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textPaint.textSize = 9f
            canvas.drawText(
                "Harga per unit (${entity.quantity} unit): ${Formatters.rupiah(entity.pricePerUnit)}",
                rightX,
                sy,
                textPaint
            )
        }

        // Signature Block near bottom
        val sigY = 710f
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = SLATE
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textPaint.textSize = 9.5f
        canvas.drawText("Hormat kami,", rightX - 75f, sigY, textPaint)
        strokePaint.color = SLATE
        canvas.drawLine(rightX - 140f, sigY + 46f, rightX - 10f, sigY + 46f, strokePaint)
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.color = NAVY
        canvas.drawText(settings.businessName, rightX - 75f, sigY + 60f, textPaint)

        // Footer bar
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = MUTED
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textPaint.textSize = 8f
        val docModeLabel = if (includeInternalCost) "Dokumen Internal Workshop (HPP & Laba ditampilkan)" else "Dokumen Resmi Penawaran Pelanggan"
        canvas.drawText(
            "$docModeLabel  •  Dibuat offline di aplikasi ${settings.businessName}",
            MARGIN_H,
            814f,
            textPaint
        )
    }
}
