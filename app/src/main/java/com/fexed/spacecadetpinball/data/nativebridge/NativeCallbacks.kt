package com.fexed.spacecadetpinball.data.nativebridge


/** Process-wide hook that [com.fexed.spacecadetpinball.JNIEntryPoint] forwards to. */
object NativeCallbacks {
    @Volatile
    var handler: NativeCallbackHandler? = null
}