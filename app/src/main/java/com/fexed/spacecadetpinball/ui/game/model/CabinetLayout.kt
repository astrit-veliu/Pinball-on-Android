package com.fexed.spacecadetpinball.ui.game.model

import androidx.compose.ui.geometry.Rect

sealed class CabinetLayout(val playfield: Rect, val plates: List<Rect>) {
    data object Booting : CabinetLayout(Rect.Zero, emptyList())

    class Stacked(playfield: Rect, val header: Rect?, val deck: Rect?) :
        CabinetLayout(playfield, listOfNotNull(header, deck))

    class Sided(playfield: Rect, val left: Rect, val right: Rect?) :
        CabinetLayout(playfield, listOfNotNull(left, right))

    class Compact(playfield: Rect) : CabinetLayout(playfield, emptyList())
}
