package com.fexed.spacecadetpinball.domain.contract

import com.fexed.spacecadetpinball.domain.model.AppInfo

interface AppInfoProvider {
    val appInfo: AppInfo
}
