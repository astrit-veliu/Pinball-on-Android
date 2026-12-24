package com.fexed.spacecadetpinball.domain.repository

import com.fexed.spacecadetpinball.domain.model.ReleaseInfo

interface ReleaseRepository {
    suspend fun latest(): Result<ReleaseInfo>
}
