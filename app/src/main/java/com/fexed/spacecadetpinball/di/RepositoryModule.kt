package com.fexed.spacecadetpinball.di

import com.fexed.spacecadetpinball.data.local.SharedPrefsSettingsRepository
import com.fexed.spacecadetpinball.data.remote.GithubReleaseRepository
import com.fexed.spacecadetpinball.data.remote.HttpLeaderboardRepository
import com.fexed.spacecadetpinball.domain.repository.LeaderboardRepository
import com.fexed.spacecadetpinball.domain.repository.ReleaseRepository
import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds abstract fun settings(impl: SharedPrefsSettingsRepository): SettingsRepository

    @Binds abstract fun leaderboard(impl: HttpLeaderboardRepository): LeaderboardRepository

    @Binds abstract fun releases(impl: GithubReleaseRepository): ReleaseRepository
}
