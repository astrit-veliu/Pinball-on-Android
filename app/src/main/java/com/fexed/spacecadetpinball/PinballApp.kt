package com.fexed.spacecadetpinball

import android.app.Application
import com.fexed.spacecadetpinball.data.nativebridge.NativeGameSession
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PinballApp : Application() {

    @Inject
    lateinit var session: NativeGameSession

    override fun onCreate() {
        super.onCreate()
        session.install()
    }
}
