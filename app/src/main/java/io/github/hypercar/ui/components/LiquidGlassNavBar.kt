package io.github.hypercar.ui.components

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hypercar.ui.theme.ElectricCyan
import io.github.hypercar.ui.theme.LocalAppPalette
import io.github.hypercar.ui.theme.TextSecondary

@Immutable
data class LiquidGlassNavItem(
    val label: String,
    val icon: ImageVector,
)

/**
 * 液态玻璃（Liquid Glass）悬浮胶囊底栏：
 * - 外层全圆角半透明磨砂胶囊 + 柔和冷灰弥散投影 + 上下高光亮边；
 * - 内嵌可弹性滑动的液态玻璃透镜选中指示器；
 * - 同时适配浅色（冰蓝折射）与深色（深空电光青）双主题。
 */
@Composable
fun LiquidGlassNavBar(
    items: List<LiquidGlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val clampedIndex = selectedIndex.coerceIn(items.indices)
    val dark = LocalAppPalette.current.dark
    val accent = ElectricCyan

    val barShape = CircleShape
    val capsuleFill = remember(dark) {
        if (dark) {
            Brush.verticalGradient(
                listOf(
                    Color(0xD2152033),
                    Color(0xBE0B121F),
                    Color(0xD80F1828),
                ),
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color(0xE8FFFFFF),
                    Color(0xCCF3F6FC),
                    Color(0xDCEAF0F8),
                ),
            )
        }
    }
    val topSheen = remember(dark) {
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = if (dark) 0.14f else 0.72f),
            0.48f to Color.White.copy(alpha = if (dark) 0.02f else 0.12f),
            1f to Color.Transparent,
        )
    }
    val outerRim = remember(dark, accent) {
        if (dark) {
            Brush.verticalGradient(
                listOf(
                    accent.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.16f),
                    Color(0x387C4DFF),
                ),
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color(0xFAFFFFFF),
                    Color(0x88D5DFEE),
                    Color(0xD8FFFFFF),
                ),
            )
        }
    }
    val outerHairline = if (dark) Color.White.copy(alpha = 0.06f) else Color(0x16182946)

    val lensFill = remember(dark, accent) {
        if (dark) {
            Brush.verticalGradient(
                listOf(
                    accent.copy(alpha = 0.26f),
                    accent.copy(alpha = 0.13f),
                    accent.copy(alpha = 0.20f),
                ),
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color(0xDEEAF2FF),
                    Color(0xC2D3E4FF),
                    Color(0xD4DCEBFF),
                ),
            )
        }
    }
    val lensRim = remember(dark, accent) {
        if (dark) {
            Brush.verticalGradient(
                listOf(
                    accent.copy(alpha = 0.56f),
                    Color.White.copy(alpha = 0.14f),
                    accent.copy(alpha = 0.32f),
                ),
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color(0xF2FFFFFF),
                    Color(0x7093B9F8),
                    Color(0xD8FFFFFF),
                ),
            )
        }
    }

    val ambientShadowPaint = remember { Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL } }
    val contactShadowPaint = remember { Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL } }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .drawWithCache {
                    val radius = size.height / 2f
                    val ambientDy = if (dark) 6.dp.toPx() else 8.dp.toPx()
                    val ambientBlur = if (dark) 16.dp.toPx() else 18.dp.toPx()
                    val contactDy = 2.dp.toPx()
                    val contactBlur = 4.dp.toPx()

                    ambientShadowPaint.color = (if (dark) Color(0x66000000) else Color(0x20182946)).toArgb()
                    ambientShadowPaint.maskFilter = BlurMaskFilter(ambientBlur, BlurMaskFilter.Blur.NORMAL)
                    contactShadowPaint.color = (if (dark) Color(0x40000000) else Color(0x10182946)).toArgb()
                    contactShadowPaint.maskFilter = BlurMaskFilter(contactBlur, BlurMaskFilter.Blur.NORMAL)

                    val ambientRect = RectF(4.dp.toPx(), ambientDy, size.width - 4.dp.toPx(), size.height + ambientDy)
                    val contactRect = RectF(1.dp.toPx(), contactDy, size.width - 1.dp.toPx(), size.height + contactDy)

                    onDrawBehind {
                        drawIntoCanvas { canvas ->
                            canvas.nativeCanvas.drawRoundRect(ambientRect, radius, radius, ambientShadowPaint)
                            canvas.nativeCanvas.drawRoundRect(contactRect, radius, radius, contactShadowPaint)
                        }
                    }
                }
                .clip(barShape)
                .background(capsuleFill)
                .background(topSheen)
                .border(0.5.dp, outerHairline, barShape)
                .border(1.25.dp, outerRim, barShape)
                .padding(5.dp),
        ) {
            val slotWidth = maxWidth / items.size
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * clampedIndex,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "liquid-glass-indicator-offset",
            )

            // 滑动液态玻璃透镜指示器
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(lensFill)
                    .border(1.dp, lensRim, CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.White.copy(alpha = if (dark) 0.16f else 0.58f),
                                0.45f to Color.Transparent,
                                1f to Color.Transparent,
                            ),
                        ),
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = index == clampedIndex
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) accent else TextSecondary,
                        animationSpec = tween(durationMillis = 180),
                        label = "liquid-glass-tint-$index",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.06f else 1.0f,
                        animationSpec = spring(
                            dampingRatio = 0.7f,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "liquid-glass-scale-$index",
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .semantics {
                                role = Role.Tab
                                selected = isSelected
                            }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelect(index) },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                },
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
