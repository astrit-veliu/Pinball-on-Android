package com.fexed.spacecadetpinball.ui.game.composable

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fexed.spacecadetpinball.domain.model.GameKey
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeText
import com.fexed.spacecadetpinball.ui.game.model.Arrow
import com.fexed.spacecadetpinball.ui.game.model.CabinetActions
import com.fexed.spacecadetpinball.ui.theme.Arcade

@Composable
internal fun DomeButton(
    color: Color,
    pressed: Boolean,
    size: Dp,
    modifier: Modifier = Modifier,
    glowing: Boolean = false,
    label: String? = null,
    font: FontFamily = FontFamily.Monospace
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = center
            val r = this.size.minDimension / 2f
            if (glowing || pressed) {
                drawCircle(color = color.copy(alpha = if (pressed) 0.38f else 0.24f), radius = r, center = c)
            }
            val body = r * 0.9f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF7A76A6), Color(0xFF1A1735)),
                    center = c - Offset(body * 0.3f, body * 0.3f),
                    radius = body * 1.4f,
                ),
                radius = body,
                center = c
            )
            drawCircle(color = Color(0xFF05040C), radius = body * 0.86f, center = c)

            val domeRadius = body * if (pressed) 0.70f else 0.76f
            val dome = c + Offset(0f, if (pressed) body * 0.05f else -body * 0.02f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lerp(color, Color.White, 0.5f), color, lerp(color, Color.Black, 0.55f)),
                    center = dome - Offset(domeRadius * 0.3f, domeRadius * 0.35f),
                    radius = domeRadius * 1.6f
                ),
                radius = domeRadius,
                center = dome,
            )
            if (!pressed) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.32f),
                    radius = domeRadius * 0.26f,
                    center = dome - Offset(domeRadius * 0.4f, domeRadius * 0.46f)
                )
            }
        }
        if (label != null) {
            ArcadeText(
                text = label.uppercase(),
                color = Color.White.copy(alpha = if (pressed) 0.7f else 0.95f),
                size = (size.value * 0.15f).coerceIn(9f, 16f).sp,
                fontFamily = font,
                bold = true,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun KeyDome(
    key: GameKey,
    actions: CabinetActions,
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    label: String? = null,
    font: FontFamily = FontFamily.Monospace,
    glowing: Boolean = false,
    heldElsewhere: Boolean = false,
    onHeldChange: (Boolean) -> Unit = {}
) {
    var held by remember { mutableStateOf(false) }
    DomeButton(
        color = color,
        pressed = held || heldElsewhere,
        size = size,
        glowing = glowing,
        label = label,
        font = font,
        modifier = modifier.holdKey(key = key, actions = actions) {
            held = it
            onHeldChange(it)
        },
    )
}

@Composable
internal fun SquareFace(
    color: Color,
    pressed: Boolean,
    edge: Dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .size(edge)
            .drawBehind {
                val radius = CornerRadius(size.minDimension * 0.18f)
                val inset = 2.dp.toPx()
                drawRoundRect(color = Color(0xFF0B0A1C), cornerRadius = radius)
                val drop = if (pressed) inset else 0f
                val top = if (pressed) lerp(color, Color.Black, 0.55f) else lerp(color, Color.White, 0.1f)
                val bottom = if (pressed) lerp(color, Color.Black, 0.7f) else lerp(color, Color.Black, 0.55f)
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(top, bottom)),
                    topLeft = Offset(inset, inset + drop),
                    size = Size(size.width - inset * 2f, size.height - inset * 2f - if (pressed) 0f else inset),
                    cornerRadius = radius,
                )
                drawRoundRect(
                    color = color.copy(alpha = if (pressed) 1f else 0.7f),
                    cornerRadius = radius,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
internal fun NudgeKey(
    key: GameKey,
    arrow: Arrow,
    actions: CabinetActions,
    edge: Dp,
    modifier: Modifier = Modifier,
) {
    var held by remember { mutableStateOf(false) }
    SquareFace(
        color = Arcade.Amber,
        pressed = held,
        edge = edge,
        modifier = modifier.holdKey(key = key, actions = actions) { held = it },
    ) {
        Canvas(modifier = Modifier.size(edge * 0.34f)) {
            val shape = Path().apply {
                when (arrow) {
                    Arrow.Left -> {
                        moveTo(size.width, 0f)
                        lineTo(0f, size.height / 2f)
                        lineTo(size.width, size.height)
                    }
                    Arrow.Up -> {
                        moveTo(0f, size.height)
                        lineTo(size.width / 2f, 0f)
                        lineTo(size.width, size.height)
                    }
                    Arrow.Right -> {
                        moveTo(0f, 0f)
                        lineTo(size.width, size.height / 2f)
                        lineTo(0f, size.height)
                    }
                }
                close()
            }
            drawPath(path = shape, color = if (held) Color.White else Arcade.Amber)
        }
    }
}

@Composable
internal fun SystemKey(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    edge: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Arcade.Cyan,
    onLongClick: (() -> Unit)? = null,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    SquareFace(
        color = color,
        pressed = pressed,
        edge = edge,
        modifier = modifier.combinedClickable(
            interactionSource = source,
            indication = null,
            role = Role.Button,
            onLongClick = onLongClick,
            onClick = onClick,
        ),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = if (pressed) Color.White else color,
            modifier = Modifier.size(edge * 0.5f),
        )
    }
}
