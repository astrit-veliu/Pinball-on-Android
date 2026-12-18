package com.fexed.spacecadetpinball.data.local

import com.fexed.spacecadetpinball.BuildConfig
import com.fexed.spacecadetpinball.domain.contract.AppInfoProvider
import com.fexed.spacecadetpinball.domain.model.AppInfo
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BuildConfigAppInfoProvider @Inject constructor() : AppInfoProvider {
    override val appInfo = AppInfo(
        versionName = BuildConfig.VERSION_NAME,
        versionCode = BuildConfig.VERSION_CODE,
        releasesPageUrl = BuildConfig.RELEASES_PAGE_URL,
        developerPageUrl = BuildConfig.DEVELOPER_PAGE_URL,
    )
}
