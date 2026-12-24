package com.fexed.spacecadetpinball.ui.base.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fexed.spacecadetpinball.ui.base.arcadePanel
import com.fexed.spacecadetpinball.ui.theme.Arcade

@Composable
fun ArcadeCard(
    modifier: Modifier = Modifier,
    heading: String? = null,
    accent: Color = Arcade.Cyan,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .arcadePanel(accent)
            .padding(PaddingValues(14.dp)),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (heading != null) {
            ArcadeText(
                text = heading.uppercase(),
                color = accent,
                size = 13.sp,
                bold = true,
                glow = true
            )
        }
        content()
    }
}
