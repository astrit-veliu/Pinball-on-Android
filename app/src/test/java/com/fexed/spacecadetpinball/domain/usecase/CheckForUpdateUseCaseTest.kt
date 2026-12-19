package com.fexed.spacecadetpinball.domain.usecase

import com.fexed.spacecadetpinball.domain.contract.AppInfoProvider
import com.fexed.spacecadetpinball.domain.model.AppInfo
import com.fexed.spacecadetpinball.domain.model.ReleaseInfo
import com.fexed.spacecadetpinball.domain.model.UpdateStatus
import com.fexed.spacecadetpinball.domain.repository.ReleaseRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class CheckForUpdateUseCaseTest {

    private val appInfo = object : AppInfoProvider {
        override val appInfo = AppInfo("2.5", 13, "releases", "developer")
    }

    private fun check(result: Result<ReleaseInfo>): UpdateStatus = runBlocking {
        CheckForUpdateUseCase(
            releases = object : ReleaseRepository { override suspend fun latest() = result },
            appInfoProvider = appInfo,
        )()
    }

    @Test
    fun `same tag means up to date`() {
        assertEquals(UpdateStatus.UpToDate, check(Result.success(ReleaseInfo("2.5", null))))
    }

    @Test
    fun `different tag is an available update`() {
        assertEquals(
            UpdateStatus.Available(tag = "2.6", downloadUrl = "url"),
            check(Result.success(ReleaseInfo("2.6", "url"))),
        )
    }

    @Test
    fun `network failure is unknown, not an error`() {
        assertEquals(UpdateStatus.Unknown, check(Result.failure(IllegalStateException())))
    }
}
