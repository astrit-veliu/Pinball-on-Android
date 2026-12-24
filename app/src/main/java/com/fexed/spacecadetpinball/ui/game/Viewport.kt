package com.fexed.spacecadetpinball.ui.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.fexed.spacecadetpinball.ui.game.model.CabinetLayout
import com.fexed.spacecadetpinball.ui.game.model.CabinetOptions
import com.fexed.spacecadetpinball.ui.util.px

internal object CabinetMetrics {
    val Bezel = 16.dp

    val BezelSlim = 5.dp
    val Rail = 6.dp
    val HeaderMin = 64.dp
    val HeaderMax = 104.dp
    val HeaderExtraMax = 64.dp
    val DeckMin = 150.dp
    val SideMin = 112.dp

    val LeftOnlyMin = 148.dp
    val PlayfieldMin = 120.dp
    const val HeaderFraction = 0.09f
    const val HeaderShareOfSlack = 0.3f
}

internal fun fitAspect(maxWidth: Float, maxHeight: Float, aspect: Float): Size? {
    if (maxWidth <= 0f || maxHeight <= 0f || aspect <= 0f) return null
    return if (maxWidth / maxHeight > aspect) {
        Size(width = maxHeight * aspect, height = maxHeight)
    } else {
        Size(width = maxWidth, height = maxWidth / aspect)
    }
}

internal fun planCabinet(
    container: Size,
    aspect: Float?,
    density: Density,
    options: CabinetOptions = CabinetOptions(),
): CabinetLayout {
    if (container.width <= 0f || container.height <= 0f || aspect == null || aspect <= 0f) {
        return CabinetLayout.Booting
    }

    with(density) {
        val bezel = (if (options.showBorder) CabinetMetrics.Bezel else CabinetMetrics.BezelSlim).toPx()
        val rail = if (options.showBorder) CabinetMetrics.Rail.toPx() else 0f
        val minPlayfieldWidth = CabinetMetrics.PlayfieldMin.toPx()
        val width = container.width
        val height = container.height

        val stacked = run {
            val header = (height * CabinetMetrics.HeaderFraction)
                .coerceIn(CabinetMetrics.HeaderMin.toPx(), CabinetMetrics.HeaderMax.toPx())
            val topReserve = if (options.showTopBar) header else rail
            val bottomReserve = if (options.showDeck) CabinetMetrics.DeckMin.toPx() + bezel else rail + bezel
            val available = fitAspect(
                maxWidth = width - 2f * (rail + bezel),
                maxHeight = height - topReserve - bezel - bottomReserve,
                aspect = aspect,
            )?.takeIf { it.width >= minPlayfieldWidth } ?: return@run null

            val slack = height - topReserve - bezel - bottomReserve - available.height
            val size = Size(available.width.px(), available.height.px())
            val left = ((width - size.width) / 2f).px()
            if (options.showDeck) {
                // spare height above the playfield goes to the header, the rest to the deck
                val top = topReserve + (slack * CabinetMetrics.HeaderShareOfSlack)
                    .coerceIn(0f, CabinetMetrics.HeaderExtraMax.toPx()) + bezel
                val playfield = Rect(offset = Offset(left, top.px()), size = size)
                CabinetLayout.Stacked(
                    playfield = playfield,
                    header = if (options.showTopBar) Rect(0f, 0f, width, playfield.top - bezel) else null,
                    deck = Rect(0f, playfield.bottom + bezel, width, height),
                )
            } else {
                // no deck: centre the playfield below the header
                val playfield = Rect(offset = Offset(left, (topReserve + bezel + slack / 2f).px()), size = size)
                CabinetLayout.Stacked(
                    playfield = playfield,
                    header = if (options.showTopBar) Rect(0f, 0f, width, header) else null,
                    deck = null,
                )
            }
        }

        val sided = run {
            // a lone left panel needs more room only when it carries the system keys
            val leftMin = if (options.showSidePanel || !options.showTopBar) CabinetMetrics.SideMin else CabinetMetrics.LeftOnlyMin
            val regionLeft = leftMin.toPx() + bezel
            val regionRight = width - if (options.showSidePanel) CabinetMetrics.SideMin.toPx() + bezel else rail + bezel
            val available = fitAspect(
                maxWidth = regionRight - regionLeft,
                maxHeight = height - 2f * (rail + bezel),
                aspect = aspect,
            )?.takeIf { it.width >= minPlayfieldWidth } ?: return@run null

            val size = Size(available.width.px(), available.height.px())
            val playfield = Rect(
                offset = Offset(
                    (regionLeft + (regionRight - regionLeft - size.width) / 2f).px(),
                    ((height - size.height) / 2f).px(),
                ),
                size = size,
            )
            CabinetLayout.Sided(
                playfield = playfield,
                left = Rect(0f, 0f, playfield.left - bezel, height),
                right = if (options.showSidePanel) Rect(playfield.right + bezel, 0f, width, height) else null,
            )
        }

        fun CabinetLayout?.area(): Float = this?.playfield?.let { it.width * it.height } ?: -1f

        return when {
            stacked != null && sided != null -> when {
                stacked.area() > sided.area() -> stacked
                stacked.area() < sided.area() -> sided
                height >= width -> stacked
                else -> sided
            }
            stacked != null -> stacked
            sided != null -> sided
            else -> fitAspect(width, height, aspect)?.let { fit ->
                CabinetLayout.Compact(
                    Rect(
                        offset = Offset(((width - fit.width) / 2f).px(), ((height - fit.height) / 2f).px()),
                        size = Size(fit.width.px(), fit.height.px()),
                    ),
                )
            } ?: CabinetLayout.Booting
        }
    }
}
