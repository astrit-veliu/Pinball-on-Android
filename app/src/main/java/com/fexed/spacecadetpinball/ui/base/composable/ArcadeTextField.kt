package com.fexed.spacecadetpinball.ui.base.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fexed.spacecadetpinball.ui.theme.Arcade
import com.fexed.spacecadetpinball.ui.theme.ArcadeMono

@Composable
fun ArcadeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = Arcade.Cyan,
) {
    val shape = RoundedCornerShape(6.dp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = TextStyle(
            color = accent,
            fontFamily = ArcadeMono,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        ),
        cursorBrush = SolidColor(Arcade.Amber),
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(Arcade.Void)
                    .border(width = 2.dp, color = accent.copy(alpha = 0.7f), shape = shape)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) { inner() }
        },
    )
}
