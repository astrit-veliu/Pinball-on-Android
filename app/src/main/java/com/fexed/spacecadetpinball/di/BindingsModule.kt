package com.fexed.spacecadetpinball.di

import com.fexed.spacecadetpinball.data.FirebaseAnalyticsTracker
import com.fexed.spacecadetpinball.data.local.AssetInstaller
import com.fexed.spacecadetpinball.data.local.BuildConfigAppInfoProvider
import com.fexed.spacecadetpinball.data.local.MediaMusicController
import com.fexed.spacecadetpinball.data.nativebridge.GameHostRegistry
import com.fexed.spacecadetpinball.data.nativebridge.NativeGameSession
import com.fexed.spacecadetpinball.data.nativebridge.SdlGameInput
import com.fexed.spacecadetpinball.domain.contract.Analytics
import com.fexed.spacecadetpinball.domain.contract.AppInfoProvider
import com.fexed.spacecadetpinball.domain.contract.GameAssets
import com.fexed.spacecadetpinball.domain.contract.GameHostBinder
import com.fexed.spacecadetpinball.domain.contract.GameInput
import com.fexed.spacecadetpinball.domain.contract.GameSession
import com.fexed.spacecadetpinball.domain.contract.MusicController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingsModule {
    @Binds abstract fun session(impl: NativeGameSession): GameSession
    @Binds abstract fun hostBinder(impl: GameHostRegistry): GameHostBinder
    @Binds abstract fun input(impl: SdlGameInput): GameInput
    @Binds abstract fun music(impl: MediaMusicController): MusicController
    @Binds abstract fun analytics(impl: FirebaseAnalyticsTracker): Analytics
    @Binds abstract fun assets(impl: AssetInstaller): GameAssets
    @Binds abstract fun appInfo(impl: BuildConfigAppInfoProvider): AppInfoProvider
}
