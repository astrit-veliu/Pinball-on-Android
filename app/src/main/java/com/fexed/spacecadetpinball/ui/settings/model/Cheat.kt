package com.fexed.spacecadetpinball.ui.settings.model

import androidx.annotation.StringRes
import com.fexed.spacecadetpinball.R

enum class Cheat(val code: String, @StringRes val label: Int) {
    GravityWell("gmax", R.string.cheat_gmax),
    ExtraBall("1max", R.string.cheat_1max),
    UnlimitedBalls("bmax", R.string.cheat_bmax),
    IncreaseRank("rmax", R.string.cheat_rmax),
    PlayInRed("omax", R.string.cheat_omax),
    FieldMultiplier("lmax", R.string.cheat_lmax),
    DebugMode("hidden test", R.string.cheat_hiddentest),
}
