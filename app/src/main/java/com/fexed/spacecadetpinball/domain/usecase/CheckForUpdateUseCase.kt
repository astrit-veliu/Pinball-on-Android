package com.fexed.spacecadetpinball.domain.usecase

import com.fexed.spacecadetpinball.domain.contract.AppInfoProvider
import com.fexed.spacecadetpinball.domain.model.UpdateStatus
import com.fexed.spacecadetpinball.domain.repository.ReleaseRepository
import javax.inject.Inject

class CheckForUpdateUseCase @Inject constructor(
    private val releases: ReleaseRepository,
    private val appInfoProvider: AppInfoProvider,
) {
    suspend operator fun invoke(): UpdateStatus = releases.latest().fold(
        onSuccess = { release ->
            if (release.tag == appInfoProvider.appInfo.versionName) {
                UpdateStatus.UpToDate
            } else {
                UpdateStatus.Available(tag = release.tag, downloadUrl = release.downloadUrl)
            }
        },
        onFailure = { UpdateStatus.Unknown },
    )
}
