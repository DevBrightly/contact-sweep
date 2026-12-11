package com.devbrightly.contactsweep.ui.components

import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devbrightly.contactsweep.ui.theme.LocalDarkTheme
import com.devbrightly.contactsweep.ui.theme.LocalGlassEnabled

/**
 * Adds a subtle, springy tactile scale when tied to a [MutableInteractionSource]
 * used by a clickable modifier.
 */
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    targetScale: Float = 0.975f,
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) targetScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "pressScale",
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Ambient radial glow backdrop inspired by Hazel's Glass theme:
 * quiet neutral ground with soft emerald/teal/amber light spots.
 */
@Composable
fun GlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = LocalDarkTheme.current
    val glassEnabled = LocalGlassEnabled.current
    val baseColor = MaterialTheme.colorScheme.background

    val glowModifier = if (glassEnabled) {
        val spot1 = if (isDark) Color(0xFF10B981) else Color(0xFF6EE7B7)
        val spot2 = if (isDark) Color(0xFF06B6D4) else Color(0xFF7DD3FC)
        val spot3 = if (isDark) Color(0xFF0E7490) else Color(0xFFA7F3D0)
        val alpha1 = if (isDark) 0.17f else 0.24f
        val alpha2 = if (isDark) 0.12f else 0.18f

        Modifier.drawWithCache {
            val p1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    size.width * 0.12f,
                    size.height * 0.06f,
                    (size.maxDimension * 0.65f).coerceAtLeast(1f),
                    spot1.copy(alpha = alpha1).toArgb(),
                    Color.Transparent.toArgb(),
                    Shader.TileMode.CLAMP,
                )
            }
            val p2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    size.width * 0.92f,
                    size.height * 0.28f,
                    (size.maxDimension * 0.55f).coerceAtLeast(1f),
                    spot2.copy(alpha = alpha2).toArgb(),
                    Color.Transparent.toArgb(),
                    Shader.TileMode.CLAMP,
                )
            }
            val p3 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    size.width * 0.50f,
                    size.height * 0.95f,
                    (size.maxDimension * 0.50f).coerceAtLeast(1f),
                    spot3.copy(alpha = alpha2 * 0.8f).toArgb(),
                    Color.Transparent.toArgb(),
                    Shader.TileMode.CLAMP,
                )
            }
            onDrawBehind {
                drawRect(baseColor)
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawRect(0f, 0f, size.width, size.height, p1)
                    canvas.nativeCanvas.drawRect(0f, 0f, size.width, size.height, p2)
                    canvas.nativeCanvas.drawRect(0f, 0f, size.width, size.height, p3)
                }
            }
        }
    } else {
        Modifier.background(baseColor)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(glowModifier),
        content = content,
    )
}

/**
 * Translucent glass-like surface with a crisp hairline border when Glass mode is active.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    containerColor: Color? = null,
    borderColor: Color? = null,
    content: @Composable () -> Unit,
) {
    val glassEnabled = LocalGlassEnabled.current
    val isDark = LocalDarkTheme.current

    val resolvedContainer = containerColor ?: if (glassEnabled) {
        if (isDark) Color(0xCC161616) else Color(0xD9FDFCFA)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val resolvedBorder = borderColor ?: if (glassEnabled) {
        if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.07f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier,
        shape = shape,
        color = resolvedContainer,
        border = BorderStroke(1.dp, resolvedBorder),
        content = content,
    )
}

/**
 * Compact pill-shaped action cluster for the top bar (Hazel's HeaderActionsPill style).
 */
@Composable
fun HeaderActionsPill(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/**
 * Sleek pill search field without heavy Material TextField box lines.
 */
@Composable
fun PillSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

/**
 * Flat animated pill chip (Hazel's FlatChip style).
 */
@Composable
fun FlatPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        label = "chipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "chipFg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        label = "chipBorder",
    )

    Surface(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}
