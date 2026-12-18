package com.fexed.spacecadetpinball.domain

import android.view.KeyEvent

enum class GameKey(val keyCode: Int) {
    LeftFlipper(KeyEvent.KEYCODE_Z),
    RightFlipper(KeyEvent.KEYCODE_SLASH),
    Plunger(KeyEvent.KEYCODE_SPACE),
    NudgeLeft(KeyEvent.KEYCODE_X),
    NudgeRight(KeyEvent.KEYCODE_PERIOD),
    NudgeUp(KeyEvent.KEYCODE_DPAD_UP),
    NewGame(KeyEvent.KEYCODE_F2),
}
