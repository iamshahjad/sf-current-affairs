package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class FeedRemoteDataSource {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .add(FlexibleTagsAdapter())
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(FeedPayloadDto::class.java)

    fun resolveFeedUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return ""
        return if (!trimmed.endsWith(".json", ignoreCase = true) && !trimmed.contains("/api/", ignoreCase = true)) {
            "${trimmed.trimEnd('/')}/daily_feed.json"
        } else {
            trimmed
        }
    }

    fun buildCacheBustedUrl(resolvedUrl: String, timestampMs: Long = System.currentTimeMillis()): String {
        val sep = if ('?' in resolvedUrl) '&' else '?'
        return "${resolvedUrl}${sep}t=$timestampMs"
    }

    suspend fun fetchFeed(url: String): Result<FeedPayloadDto> = withContext(Dispatchers.IO) {
        val trimmed = resolveFeedUrl(url)
        if (!trimmed.startsWith("https://") &&
            !trimmed.startsWith("http://localhost") &&
            !trimmed.startsWith("http://10.0.2.2")
        ) {
            return@withContext Result.failure(
                IllegalArgumentException("Feed URL must start with https://")
            )
        }

        val requestUrl = buildCacheBustedUrl(trimmed)

        return@withContext try {
            val request = Request.Builder()
                .url(requestUrl)
                .header("Accept", "application/json")
                .header("Cache-Control", "no-cache")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IOException("HTTP ${response.code}: Unable to fetch JSON feed")
                    )
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) {
                    return@withContext Result.failure(IOException("Empty JSON feed response"))
                }
                val parsed = adapter.fromJson(body)
                    ?: return@withContext Result.failure(IOException("Malformed JSON feed"))
                Result.success(parsed)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun parseRawJson(json: String): Result<FeedPayloadDto> {
        return try {
            val parsed = adapter.fromJson(json)
                ?: return Result.failure(IllegalArgumentException("Invalid JSON format"))
            Result.success(parsed)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
