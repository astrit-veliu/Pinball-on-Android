package com.fexed.spacecadetpinball.data.remote

import com.fexed.spacecadetpinball.BuildConfig
import com.fexed.spacecadetpinball.domain.model.ReleaseInfo
import com.fexed.spacecadetpinball.domain.repository.ReleaseRepository
import com.fexed.spacecadetpinball.domain.suspendRunCatching
import javax.inject.Inject
import javax.inject.Singleton
import org.json.JSONObject

@Singleton
class GithubReleaseRepository @Inject constructor() : ReleaseRepository {

    override suspend fun latest(): Result<ReleaseInfo> = suspendRunCatching {
        val release = JSONObject(Http.get(BuildConfig.RELEASES_URL))
        ReleaseInfo(
            tag = release.getString("tag_name"),
            downloadUrl = release.optJSONArray("assets")
                ?.optJSONObject(0)
                ?.optString("browser_download_url")
                ?.takeIf { it.isNotEmpty() },
        )
    }
}
