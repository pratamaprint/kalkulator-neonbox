package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DefaultCatalogData
import com.example.domain.Formatters
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyObsidian
import kotlin.math.max
import kotlin.math.min

@Composable
fun BlueprintDimensionPreview(
    productId: String,
    productName: String,
    widthMeters: Double,
    heightMeters: Double,
    quantity: Int,
    sides: Int,
    thickness: String,
    modifier: Modifier = Modifier
) {
    val accentGlow = when (productId) {
        DefaultCatalogData.PRODUCT_NEONBOX -> CyanNeon
        DefaultCatalogData.PRODUCT_HURUF_TIMBUL -> AmberGlow
        DefaultCatalogData.PRODUCT_REKLAME -> Color(0xFF34D399)
        DefaultCatalogData.PRODUCT_BALIHO -> AmberGlow
        else -> CyanNeon
    }

    val safeW = max(0.1, widthMeters)
    val safeH = max(0.1, heightMeters)
    val area = max(0.0, widthMeters * heightMeters)
    val totalArea = area * max(1, quantity)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(NavyObsidian)
            .border(1.dp, Color(0xFF23324B), RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridStep = 22.dp.toPx()
            val gridColor = Color(0xFF1A2840)
            var gx = 0f
            while (gx < size.width) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                gx += gridStep
            }
            var gy = 0f
            while (gy < size.height) {
                drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                gy += gridStep
            }

            // Compute proportional rect inside safe box
            val maxBoxW = size.width * 0.56f
            val maxBoxH = size.height * 0.48f
            val ratio = (safeW / safeH).toFloat().coerceIn(0.35f, 4.2f)
            val rectW: Float
            val rectH: Float
            if (ratio >= maxBoxW / maxBoxH) {
                rectW = maxBoxW
                rectH = max(24f, rectW / ratio)
            } else {
                rectH = maxBoxH
                rectW = max(36f, rectH * ratio)
            }

            val cx = size.width * 0.5f
            val cy = size.height * 0.47f
            val left = cx - rectW / 2f
            val top = cy - rectH / 2f

            // Subtle ambient LED glow
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(accentGlow.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = max(rectW, rectH) * 0.9f
                ),
                topLeft = Offset(left - 24f, top - 20f),
                size = Size(rectW + 48f, rectH + 40f),
                cornerRadius = CornerRadius(24f, 24f)
            )

            // Backlit 3D frame depth offset for box products
            val hasDepth = productId == DefaultCatalogData.PRODUCT_NEONBOX ||
                productId == DefaultCatalogData.PRODUCT_REKLAME ||
                productId == DefaultCatalogData.PRODUCT_HURUF_TIMBUL
            if (hasDepth) {
                drawRoundRect(
                    color = accentGlow.copy(alpha = 0.16f),
                    topLeft = Offset(left + 7f, top + 7f),
                    size = Size(rectW, rectH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }

            // Main sign face
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentGlow.copy(alpha = 0.22f),
                        Color(0xFF16243B).copy(alpha = 0.92f)
                    ),
                    start = Offset(left, top),
                    end = Offset(left + rectW, top + rectH)
                ),
                topLeft = Offset(left, top),
                size = Size(rectW, rectH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = accentGlow,
                topLeft = Offset(left, top),
                size = Size(rectW, rectH),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 2.5f)
            )

            // Subtle inner dashed cut-line for banners/stickers
            val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
            drawRoundRect(
                color = accentGlow.copy(alpha = 0.45f),
                topLeft = Offset(left + 8f, top + 8f),
                size = Size(max(4f, rectW - 16f), max(4f, rectH - 16f)),
                cornerRadius = CornerRadius(3f, 3f),
                style = Stroke(width = 1f, pathEffect = dash)
            )

            // Width dimension line (top)
            val dimY = top - 14f
            val dimColor = Color(0xFF94A3B8)
            drawLine(dimColor, Offset(left, dimY), Offset(left + rectW, dimY), strokeWidth = 1.5f)
            drawLine(dimColor, Offset(left, dimY - 5f), Offset(left, dimY + 5f), strokeWidth = 1.5f)
            drawLine(dimColor, Offset(left + rectW, dimY - 5f), Offset(left + rectW, dimY + 5f), strokeWidth = 1.5f)

            // Height dimension line (left)
            val dimX = left - 14f
            drawLine(dimColor, Offset(dimX, top), Offset(dimX, top + rectH), strokeWidth = 1.5f)
            drawLine(dimColor, Offset(dimX - 5f, top), Offset(dimX + 5f, top), strokeWidth = 1.5f)
            drawLine(dimColor, Offset(dimX - 5f, top + rectH), Offset(dimX + 5f, top + rectH), strokeWidth = 1.5f)

            // Small corner rivets
            val r = min(3f, rectH * 0.08f)
            val rivetColor = accentGlow.copy(alpha = 0.8f)
            drawCircle(rivetColor, r, Offset(left + 7f, top + 7f))
            drawCircle(rivetColor, r, Offset(left + rectW - 7f, top + 7f))
            drawCircle(rivetColor, r, Offset(left + 7f, top + rectH - 7f))
            drawCircle(rivetColor, r, Offset(left + rectW - 7f, top + rectH - 7f))
        }

        // Top badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xFF17253B).copy(alpha = 0.9f), RoundedCornerShape(6.dp))
                    .border(0.75.dp, accentGlow.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${productName.uppercase()} • $sides SISI",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentGlow,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Tebal: $thickness",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1)
            )
        }

        // Center dimension badge
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${Formatters.decimal(widthMeters)} m × ${Formatters.decimal(heightMeters)} m",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }

        // Bottom metrics strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color(0xFF0B1220).copy(alpha = 0.8f))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Luas/unit: ${Formatters.area(area)}",
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1)
            )
            Text(
                text = "Total (${max(1, quantity)} unit): ${Formatters.area(totalArea)}",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelSmall,
                color = accentGlow
            )
        }
    }
}

@Composable
fun LetterSignBlueprintPreview(
    productName: String,
    letterHeightCm: Double,
    letterCount: Int,
    quantity: Int,
    thickness: String,
    modifier: Modifier = Modifier
) {
    val totalCm = max(0.0, letterHeightCm * max(0, letterCount) * max(1, quantity))
    val glowColor = AmberGlow

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(NavyObsidian)
            .border(1.dp, Color(0xFF23324B), RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridStep = 22.dp.toPx()
            val gridColor = Color(0xFF1A2840)
            var gx = 0f
            while (gx < size.width) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                gx += gridStep
            }
            var gy = 0f
            while (gy < size.height) {
                drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                gy += gridStep
            }

            // Ambient warm LED halo behind raised letters
            val cx = size.width * 0.5f
            val cy = size.height * 0.46f
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = size.width * 0.34f
                ),
                topLeft = Offset(cx - size.width * 0.36f, cy - 38f),
                size = Size(size.width * 0.72f, 76f),
                cornerRadius = CornerRadius(32f, 32f)
            )

            // Draw 3D acrylic height bracket on left of sample text
            val bracketTop = cy - 22.dp.toPx()
            val bracketBottom = cy + 20.dp.toPx()
            val bracketX = cx - 98.dp.toPx()
            val dimColor = Color(0xFF94A3B8)
            drawLine(dimColor, Offset(bracketX, bracketTop), Offset(bracketX, bracketBottom), strokeWidth = 1.5f)
            drawLine(dimColor, Offset(bracketX - 6f, bracketTop), Offset(bracketX + 6f, bracketTop), strokeWidth = 1.5f)
            drawLine(dimColor, Offset(bracketX - 6f, bracketBottom), Offset(bracketX + 6f, bracketBottom), strokeWidth = 1.5f)
        }

        // Top badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xFF17253B).copy(alpha = 0.9f), RoundedCornerShape(6.dp))
                    .border(0.75.dp, glowColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${productName.uppercase()} • PER CM",
                    style = MaterialTheme.typography.labelSmall,
                    color = glowColor,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Tebal: $thickness",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1)
            )
        }

        // Center glowing raised letter representation
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "A B C",
                fontFamily = com.example.ui.theme.SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
            Text(
                text = "Tinggi ${Formatters.decimal(letterHeightCm)} cm × ${max(0, letterCount)} huruf",
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.labelSmall,
                color = glowColor
            )
        }

        // Bottom metrics strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color(0xFF0B1220).copy(alpha = 0.8f))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${max(1, quantity)} set × ${max(0, letterCount)} huruf",
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1)
            )
            Text(
                text = "Total: ${Formatters.decimal(totalCm)} cm",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelSmall,
                color = glowColor
            )
        }
    }
}
