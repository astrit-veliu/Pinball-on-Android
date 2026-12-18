package com.fexed.spacecadetpinball.domain.contract

import com.fexed.spacecadetpinball.domain.model.AnalyticsEvent


interface Analytics {

    fun log(event: AnalyticsEvent)
}