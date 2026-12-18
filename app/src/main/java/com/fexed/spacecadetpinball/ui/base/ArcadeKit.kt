package com.fexed.spacecadetpinball.ui.base

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeBackButton
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeText
import com.fexed.spacecadetpinball.ui.theme.BauhausFontFamily
import com.fexed.spacecadetpinball.ui.util.arcadeBackdrop

object Arcade {
    val Void = Color(0xFF07060F)
    val Cabinet = Color(0xFF110E26)
    val Panel = Color(0xFF171332)
    val PanelEdge = Color(0xFF2E2860)
    val Cyan = Color(0xFF00E5FF)
    val Magenta = Color(0xFFFF2BD6)
    val Amber = Color(0xFFFFB300)
    val Green = Color(0xFF39FF14)
    val Red = Color(0xFFFF3355)
    val Text = Color(0xFFE8E6FF)
    val TextDim = Color(0xFF8C86C8)
}

const val VOLUME_SEGMENTS = 20
const val MAX_PERCENT = 100

val ArcadeMono: FontFamily = FontFamily.Monospace

val PanelShape = RoundedCornerShape(10.dp)

@Composable
fun ArcadeScreen(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier
        .fillMaxSize()
        .arcadeBackdrop()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ArcadeBackButton(onClick = onBack)
                ArcadeText(
                    text = title.uppercase(),
                    color = Arcade.Cyan,
                    size = 22.sp,
                    fontFamily = BauhausFontFamily,
                    glow = true,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
            }
            val body = Modifier
                .weight(1f)
                .fillMaxWidth()
            if (scrollable) {
                Column(
                    modifier = body
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    content = content,
                )
            } else {
                Column(modifier = body.padding(horizontal = 14.dp), content = content)
            }
        }
    }
}