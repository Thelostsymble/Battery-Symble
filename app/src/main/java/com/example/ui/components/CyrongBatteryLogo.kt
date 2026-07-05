package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.NeonGreen

@Composable
fun CyrongBatteryLogo(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Canvas(
        modifier = modifier
            .size(48.dp)
    ) {
        val width = size.width
        val height = size.height

        // Calculate proportions relative to size
        val capWidth = width * 0.25f
        val capHeight = height * 0.08f
        val capLeft = (width - capWidth) / 2f
        val capTop = height * 0.05f

        val shellLeft = width * 0.20f
        val shellTop = height * 0.15f
        val shellWidth = width * 0.60f
        val shellHeight = height * 0.78f
        val cornerRadius = width * 0.08f

        // 1. Draw battery cap
        drawRoundRect(
            color = NeonGreen,
            topLeft = Offset(capLeft, capTop),
            size = Size(capWidth, capHeight),
            cornerRadius = CornerRadius(cornerRadius / 2, cornerRadius / 2)
        )

        // 2. Draw outer shell glow
        drawRoundRect(
            color = CyberCyan.copy(alpha = glowAlpha * 0.35f),
            topLeft = Offset(shellLeft - 2.dp.toPx(), shellTop - 2.dp.toPx()),
            size = Size(shellWidth + 4.dp.toPx(), shellHeight + 4.dp.toPx()),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            style = Stroke(width = 3.5.dp.toPx())
        )

        // 3. Draw outer shell outline
        drawRoundRect(
            color = CyberCyan,
            topLeft = Offset(shellLeft, shellTop),
            size = Size(shellWidth, shellHeight),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            style = Stroke(width = 2.dp.toPx())
        )

        // 4. Draw battery energy slots
        val segWidth = shellWidth * 0.7f
        val segHeight = shellHeight * 0.18f
        val segLeft = shellLeft + (shellWidth - segWidth) / 2f

        val seg3Top = shellTop + shellHeight * 0.72f
        val seg2Top = shellTop + shellHeight * 0.46f
        val seg1Top = shellTop + shellHeight * 0.20f

        // Segment 1 (bottom)
        drawRoundRect(
            color = NeonGreen,
            topLeft = Offset(segLeft, seg3Top),
            size = Size(segWidth, segHeight),
            cornerRadius = CornerRadius(cornerRadius / 3, cornerRadius / 3)
        )

        // Segment 2 (middle)
        drawRoundRect(
            color = NeonGreen.copy(alpha = 0.75f),
            topLeft = Offset(segLeft, seg2Top),
            size = Size(segWidth, segHeight),
            cornerRadius = CornerRadius(cornerRadius / 3, cornerRadius / 3)
        )

        // Segment 3 (top)
        drawRoundRect(
            color = CyberCyan.copy(alpha = 0.5f),
            topLeft = Offset(segLeft, seg1Top),
            size = Size(segWidth, segHeight),
            cornerRadius = CornerRadius(cornerRadius / 3, cornerRadius / 3)
        )

        // 5. Draw central Cyrong lightning bolt
        val path = Path().apply {
            val cx = width / 2f
            val cy = height / 2f + height * 0.04f

            moveTo(cx + width * 0.1f, cy - height * 0.22f)
            lineTo(cx - width * 0.16f, cy + height * 0.02f)
            lineTo(cx - width * 0.02f, cy + height * 0.02f)
            lineTo(cx - width * 0.08f, cy + height * 0.24f)
            lineTo(cx + width * 0.18f, cy - height * 0.02f)
            lineTo(cx + width * 0.04f, cy - height * 0.02f)
            close()
        }

        // Glow behind bolt
        drawPath(
            path = path,
            color = NeonGreen.copy(alpha = glowAlpha * 0.5f)
        )

        // Foreground bolt fill and stroke
        drawPath(
            path = path,
            color = NeonGreen
        )
        drawPath(
            path = path,
            color = Color.White,
            style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round)
        )
    }
}
