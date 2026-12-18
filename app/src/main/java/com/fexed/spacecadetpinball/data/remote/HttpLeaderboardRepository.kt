package com.fexed.spacecadetpinball.data.remote

import android.util.Base64
import com.fexed.spacecadetpinball.BuildConfig
import com.fexed.spacecadetpinball.domain.model.LeaderboardEntry
import com.fexed.spacecadetpinball.domain.model.ScoreSubmission
import com.fexed.spacecadetpinball.domain.repository.LeaderboardRepository
import com.fexed.spacecadetpinball.domain.suspendRunCatching
import java.security.KeyFactory
import java.security.PublicKey
import java.security.spec.X509EncodedKeySpec
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import javax.crypto.Cipher
import javax.inject.Inject
import javax.inject.Singleton
import org.json.JSONArray
import org.json.JSONObject

@Singleton
class HttpLeaderboardRepository @Inject constructor() : LeaderboardRepository {

    private val publicKey: PublicKey by lazy {
        val encoded = Base64.decode(BuildConfig.LEADERBOARD_PUBLIC_KEY, Base64.DEFAULT)
        KeyFactory.getInstance(KEY_ALGORITHM).generatePublic(X509EncodedKeySpec(encoded))
    }

    override suspend fun fetchRanking(): Result<List<LeaderboardEntry>> = suspendRunCatching {
        val array = JSONArray(Http.get(BuildConfig.LEADERBOARD_BASE_URL))
        (0 until array.length()).mapNotNull { index ->
            array.optJSONObject(index)?.let(::parseEntry)
        }
    }

    override suspend fun submitScore(
        userId: String,
        username: String,
        score: Int
    ): Result<ScoreSubmission> =
        suspendRunCatching {
            val payload = JSONObject()
                .put("id", userId)
                .put("username", username)
                .put("score", score)
                .put("ranking", 0)
                .toString()
            val envelope =
                JSONObject().put("value", encrypt(payload.toByteArray(Charsets.UTF_8))).toString()

            val response =
                JSONObject(Http.postJson(url = BuildConfig.LEADERBOARD_BASE_URL, json = envelope))
            ScoreSubmission(
                userId = response.getString("_id"),
                username = response.getString("username")
            )
        }

    private fun parseEntry(json: JSONObject): LeaderboardEntry? = runCatching {
        LeaderboardEntry(
            username = json.getString("username"),
            uid = json.getString("_id"),
            lastUploadedMillis = parseTimestamp(json.getString("updatedAt")),
            normalScore = json.getJSONObject("rank").getInt("score"),
            cheatScore = json.getJSONObject("cheatRank").getInt("score"),
        )
    }.getOrNull()

    private fun parseTimestamp(value: String): Long {
        val format = SimpleDateFormat(TIMESTAMP_PATTERN, Locale.getDefault()).apply {
            timeZone = TimeZone.getDefault()
        }
        return requireNotNull(format.parse(value)) { "Unparseable timestamp: $value" }.time
    }

    private fun encrypt(bytes: ByteArray): String {
        val cipher =
            Cipher.getInstance(CIPHER_TRANSFORMATION).apply { init(Cipher.ENCRYPT_MODE, publicKey) }
        return Base64.encodeToString(cipher.doFinal(bytes), Base64.DEFAULT).trim()
    }

    private companion object {
        const val KEY_ALGORITHM = "RSA"
        const val CIPHER_TRANSFORMATION = "RSA/ECB/PKCS1Padding"
        const val TIMESTAMP_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
    }
}
