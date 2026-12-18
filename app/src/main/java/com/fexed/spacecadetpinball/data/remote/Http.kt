package com.fexed.spacecadetpinball.data.remote

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

internal class HttpException(val code: Int, message: String) : IOException(message) {
    val isRetryable: Boolean get() = code >= HttpURLConnection.HTTP_INTERNAL_ERROR
}

internal object Http {
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 30_000
    private const val MAX_ATTEMPTS = 3
    private const val INITIAL_BACKOFF_MS = 1_000L

    suspend fun get(url: String): String = execute(url = url, method = "GET", body = null)

    suspend fun postJson(url: String, json: String): String = execute(url = url, method = "POST", body = json)

    private suspend fun execute(url: String, method: String, body: String?): String =
        withContext(Dispatchers.IO) {
            var backoffMs = INITIAL_BACKOFF_MS
            repeat(MAX_ATTEMPTS - 1) {
                try {
                    return@withContext send(url = url, method = method, body = body)
                } catch (error: HttpException) {
                    if (!error.isRetryable) throw error
                } catch (_: IOException) {
                    // transient network failure: retry below
                }
                delay(backoffMs.milliseconds)
                backoffMs *= 2
            }
            send(url = url, method = method, body = body)
        }

    private fun send(url: String, method: String, body: String?): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.setRequestProperty("Accept", "application/json")
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw HttpException(code = code, message = "HTTP $code")
            return text
        } finally {
            connection.disconnect()
        }
    }
}
