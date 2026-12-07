package com.markov.toolbox.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * The single raking top-light of the foam board: a vertical sheen that fades out
 * before mid-screen. Painted behind everything so the board reads as one lit surface.
 */
fun Modifier.boardLight(base: Color): Modifier = drawBehind {
    drawRect(base)
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.05f),
            0.55f to Color.Transparent,
            1f to Color.Black.copy(alpha = 0.10f)
        )
    )
}

/**
 * A single tool cutout in the foam board. The signature move: an active pocket
 * lifts on its shadow and glows in the accent; the cutout itself is an inset
 * surface lit from above, not a floating card.
 */
@Composable
fun Pocket(
    label: String,
    icon: ImageVector,
    active: Boolean,
    subdued: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val lift by animateFloatAsState(targetValue = if (active) 1f else 0f, label = "pocketLift")
    val pressScale by animateFloatAsState(targetValue = if (pressed) 0.96f else 1f, label = "pocketPress")

    val iconColor = when {
        active -> colors.primary
        subdued -> colors.onSurface.copy(alpha = 0.40f)
        enabled -> colors.onSurface
        else -> colors.onSurface.copy(alpha = 0.40f)
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                val scale = (1f + 0.02f * lift) * pressScale
                scaleX = scale
                scaleY = scale
                translationY = (-4.dp.toPx()) * lift
            }
            .clip(shape)
            .background(colors.surfaceVariant)
            .then(if (active) Modifier.border(2.dp, colors.primary, shape) else Modifier)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled,
                onClick = onClick
            )
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.07f),
                        0.18f to Color.Transparent,
                        0.82f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.30f)
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(30.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (!subdued && enabled) colors.onSurfaceVariant else colors.onSurfaceVariant.copy(alpha = 0.55f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}