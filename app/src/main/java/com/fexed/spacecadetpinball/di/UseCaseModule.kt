package com.fexed.spacecadetpinball.di

import com.fexed.spacecadetpinball.domain.repository.SettingsRepository
import com.fexed.spacecadetpinball.domain.usecase.PostHighScoreUseCase
import com.fexed.spacecadetpinball.domain.usecase.PresentHighScoreUseCase
import com.fexed.spacecadetpinball.domain.usecase.UploadScoreUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope

/** Use cases that need the application scope are assembled here, keeping the domain DI-agnostic. */
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Provides
    @Singleton
    fun presentHighScore(
        postHighScore: PostHighScoreUseCase,
        uploadScore: UploadScoreUseCase,
        settings: SettingsRepository,
        @ApplicationScope scope: CoroutineScope,
    ): PresentHighScoreUseCase = PresentHighScoreUseCase(postHighScore, uploadScore, settings, scope)
}
