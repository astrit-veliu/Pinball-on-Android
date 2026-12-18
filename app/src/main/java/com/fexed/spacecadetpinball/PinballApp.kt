package com.fexed.spacecadetpinball

import android.app.Application
import com.fexed.spacecadetpinball.di.AppStartup
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PinballApp : Application() {

    @Inject
    lateinit var startup: AppStartup

    override fun onCreate() {
        super.onCreate()
        // Native callbacks may arrive as soon as the game thread starts.
        startup.run()
    }
}
