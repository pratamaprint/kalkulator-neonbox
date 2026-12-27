package com.example.data.local

object DefaultCatalogData {
    const val PRODUCT_NEONBOX = "neonbox"
    const val PRODUCT_REKLAME = "reklame"
    const val PRODUCT_HURUF_TIMBUL = "huruf_timbul"
    const val PRODUCT_BANNER = "banner"
    const val PRODUCT_BALIHO = "baliho"
    const val PRODUCT_DIGITAL_PRINTING = "digital_printing"

    const val PRICING_MODE_M2 = "M2"
    const val PRICING_MODE_CM = "CM"

    const val MAT_AKRILIK = "akrilik"
    const val MAT_LED = "led"
    const val MAT_TRAFO = "trafo"
    const val MAT_RANGKA = "rangka"
    const val MAT_FLEXI = "flexi"
    const val MAT_ACP = "acp"
    const val MAT_STIKER = "stiker"

    val defaultProducts: List<ProductPriceEntity> = listOf(
        ProductPriceEntity(
            id = PRODUCT_NEONBOX,
            name = "Neon Box",
            subtitle = "Akrilik / Backlite LED",
            pricePerMeter = 1_250_000L,
            defaultMarginPercent = 30.0,
            defaultSides = 1,
            allowTwoSides = true,
            defaultThickness = "3 mm",
            defaultFinishing = "List Aluminium",
            defaultMaterialIdsCsv = "$MAT_AKRILIK,$MAT_LED,$MAT_TRAFO,$MAT_RANGKA,$MAT_STIKER",
            sortOrder = 1,
            pricingMode = PRICING_MODE_M2
        ),
        ProductPriceEntity(
            id = PRODUCT_REKLAME,
            name = "Reklame",
            subtitle = "Papan Nama / Fascia Toko",
            pricePerMeter = 950_000L,
            defaultMarginPercent = 28.0,
            defaultSides = 1,
            allowTwoSides = true,
            defaultThickness = "4 mm",
            defaultFinishing = "Cat Duco & List Siku",
            defaultMaterialIdsCsv = "$MAT_ACP,$MAT_RANGKA,$MAT_STIKER,$MAT_LED,$MAT_TRAFO",
            sortOrder = 2,
            pricingMode = PRICING_MODE_M2
        ),
        ProductPriceEntity(
            id = PRODUCT_HURUF_TIMBUL,
            name = "Huruf Timbul LED",
            subtitle = "Akrilik Nyala (hitung per cm)",
            pricePerMeter = 12_000L,
            defaultMarginPercent = 35.0,
            defaultSides = 1,
            allowTwoSides = false,
            defaultThickness = "5 mm",
            defaultFinishing = "List Samping Rapi",
            defaultMaterialIdsCsv = "$MAT_AKRILIK,$MAT_LED,$MAT_TRAFO,$MAT_ACP",
            sortOrder = 3,
            pricingMode = PRICING_MODE_CM
        ),
        ProductPriceEntity(
            id = PRODUCT_BANNER,
            name = "Banner",
            subtitle = "Spanduk / X-Banner Indoor-Outdoor",
            pricePerMeter = 32_000L,
            defaultMarginPercent = 35.0,
            defaultSides = 1,
            allowTwoSides = true,
            defaultThickness = "280 gr",
            defaultFinishing = "Mata Ayam",
            defaultMaterialIdsCsv = MAT_FLEXI,
            sortOrder = 4
        ),
        ProductPriceEntity(
            id = PRODUCT_BALIHO,
            name = "Baliho",
            subtitle = "Billboard / Konstruksi Outdoor",
            pricePerMeter = 185_000L,
            defaultMarginPercent = 25.0,
            defaultSides = 1,
            allowTwoSides = true,
            defaultThickness = "440 gr",
            defaultFinishing = "Waterproof Outdoor",
            defaultMaterialIdsCsv = "$MAT_FLEXI,$MAT_RANGKA",
            sortOrder = 5
        ),
        ProductPriceEntity(
            id = PRODUCT_DIGITAL_PRINTING,
            name = "Digital Printing",
            subtitle = "Stiker Vinyl / One Way / UV",
            pricePerMeter = 85_000L,
            defaultMarginPercent = 35.0,
            defaultSides = 1,
            allowTwoSides = false,
            defaultThickness = "Standar Vinyl",
            defaultFinishing = "Laminasi Doff",
            defaultMaterialIdsCsv = MAT_STIKER,
            sortOrder = 6
        )
    )

    val defaultMaterials: List<MaterialPriceEntity> = listOf(
        MaterialPriceEntity(
            id = MAT_AKRILIK,
            name = "Akrilik",
            unitName = "m²",
            unitPrice = 320_000L,
            description = "Akrilik susu / bening untuk bidang utama & huruf",
            sortOrder = 1
        ),
        MaterialPriceEntity(
            id = MAT_LED,
            name = "Lampu LED",
            unitName = "modul",
            unitPrice = 8_500L,
            description = "LED modul 3 mata waterproof 12V (est. ±16 modul/m²)",
            sortOrder = 2
        ),
        MaterialPriceEntity(
            id = MAT_TRAFO,
            name = "Trafo / PSU",
            unitName = "unit",
            unitPrice = 165_000L,
            description = "Power supply 12V 20A/30A (est. 1 unit per 40 modul)",
            sortOrder = 3
        ),
        MaterialPriceEntity(
            id = MAT_RANGKA,
            name = "Rangka Besi",
            unitName = "m",
            unitPrice = 65_000L,
            description = "Hollow galvanis anti karat (est. keliling struktur)",
            sortOrder = 4
        ),
        MaterialPriceEntity(
            id = MAT_FLEXI,
            name = "Bahan Flexi",
            unitName = "m²",
            unitPrice = 28_000L,
            description = "Flexi frontlite / backlite Korea & Cina",
            sortOrder = 5
        ),
        MaterialPriceEntity(
            id = MAT_ACP,
            name = "ACP",
            unitName = "m²",
            unitPrice = 245_000L,
            description = "Aluminium Composite Panel 3mm / 4mm",
            sortOrder = 6
        ),
        MaterialPriceEntity(
            id = MAT_STIKER,
            name = "Stiker",
            unitName = "m²",
            unitPrice = 75_000L,
            description = "Stiker cutting / vinyl ritrama & laminasi",
            sortOrder = 7
        )
    )

    val defaultWorkshopSettings = WorkshopSettingsEntity(
        id = 1,
        businessName = "PRATAMA PRINT",
        tagline = "Spesialis Neon Box, Reklame & Digital Printing",
        phone = "0812-3456-7890",
        address = "Jl. Raya Percetakan No. 12, Indonesia",
        email = "order@pratamaprint.id",
        bankInfo = "BCA 1234567890 a/n Pratama Print",
        defaultTaxPercent = 11.0,
        defaultMarginPercent = 30.0,
        quoteValidityDays = 14
    )

    val thicknessOptionsByProduct: Map<String, List<String>> = mapOf(
        PRODUCT_NEONBOX to listOf("2 mm", "3 mm", "5 mm", "8 mm", "10 mm"),
        PRODUCT_REKLAME to listOf("3 mm", "4 mm", "5 mm", "Plate 0.8 mm"),
        PRODUCT_HURUF_TIMBUL to listOf("3 mm", "5 mm", "8 mm", "10 mm", "15 mm"),
        PRODUCT_BANNER to listOf("280 gr", "340 gr", "440 gr", "Korea 440 gr"),
        PRODUCT_BALIHO to listOf("280 gr", "340 gr", "440 gr", "Korcin 510 gr"),
        PRODUCT_DIGITAL_PRINTING to listOf("Standar Vinyl", "Tebal Premium", "One Way Vision", "Backlite Film")
    )

    val finishingOptionsByProduct: Map<String, List<String>> = mapOf(
        PRODUCT_NEONBOX to listOf("List Aluminium", "Rapi Tanpa List", "Cat Duco", "Stiker Cutting", "Waterproof Outdoor"),
        PRODUCT_REKLAME to listOf("Cat Duco & List Siku", "Laminasi Doff", "Rangka Tiang", "Lampu Sorot LED"),
        PRODUCT_HURUF_TIMBUL to listOf("List Samping Rapi", "Cat Duco", "Mirror Stainless", "Backlight Halo"),
        PRODUCT_BANNER to listOf("Mata Ayam", "Slongsong", "Potong Pas", "Lipat Pinggir"),
        PRODUCT_BALIHO to listOf("Waterproof Outdoor", "Mata Ayam Keliling", "Slongsong Atas-Bawah", "Pasang Rangka"),
        PRODUCT_DIGITAL_PRINTING to listOf("Laminasi Doff", "Laminasi Glossy", "Kiss Cut", "Die Cut", "Tanpa Laminasi")
    )

    fun thicknessPriceFactor(thickness: String): Double {
        return when (thickness) {
            "2 mm", "280 gr", "Standar Vinyl" -> 1.0
            "3 mm", "340 gr", "Tebal Premium" -> 1.12
            "4 mm", "440 gr", "Backlite Film" -> 1.22
            "5 mm", "One Way Vision", "Korea 440 gr" -> 1.32
            "8 mm", "Korcin 510 gr", "Plate 0.8 mm" -> 1.50
            "10 mm" -> 1.68
            "15 mm" -> 1.95
            else -> 1.0
        }
    }
}
