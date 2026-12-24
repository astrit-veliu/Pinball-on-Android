package com.fexed.spacecadetpinball.ui.base.composable

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.fexed.spacecadetpinball.ui.theme.Arcade
import com.fexed.spacecadetpinball.ui.theme.ArcadeMono

@Composable
fun ArcadeText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Arcade.Text,
    size: TextUnit = 14.sp,
    fontFamily: FontFamily = ArcadeMono,
    bold: Boolean = false,
    glow: Boolean = false,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = size,
        fontFamily = fontFamily,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = if (glow) TextStyle(shadow = Shadow(color = color.copy(alpha = 0.75f), blurRadius = 14f)) else TextStyle.Default,
    )
}
