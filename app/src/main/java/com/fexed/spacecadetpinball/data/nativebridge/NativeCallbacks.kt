package com.fexed.spacecadetpinball.data.nativebridge

object NativeCallbacks {
    @Volatile
    var handler: NativeCallbackHandler? = null
}
