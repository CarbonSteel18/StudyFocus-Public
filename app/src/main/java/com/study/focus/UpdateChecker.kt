package com.study.focus

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

sealed class UpdateCheckResult {
    data class Available(
        val version: String,
        val releaseName: String,
        val notes: String,
        val releaseUrl: String,
        val apkUrl: String?
    ) : UpdateCheckResult()

    object UpToDate : UpdateCheckResult()
    object Cooldown : UpdateCheckResult()
    data class Failed(val message: String) : UpdateCheckResult()
}

object UpdateChecker {
    private const val API_URL =
        "https://api.github.com/repos/CarbonSteel18/StudyFocus-Public/releases/latest"
    private const val PREFS = "study_focus_update_checker"
    private const val SUCCESS_KEY = "last_successful_check"
    private const val FAILURE_KEY = "last_failed_check"
    private const val SUCCESS_INTERVAL_MS = 24L * 60L * 60L * 1000L
    private const val FAILURE_INTERVAL_MS = 15L * 60L * 1000L
    private val VERSION_PATTERN = Regex("^v?(\\d+)\\.(\\d+)\\.(\\d+)([a-z]*)$", RegexOption.IGNORE_CASE)

    suspend fun check(context: Context, force: Boolean): UpdateCheckResult =
        withContext(Dispatchers.IO) {
            val preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()

            if (!force) {
                val lastSuccess = preferences.getLong(SUCCESS_KEY, 0L)
                if (now - lastSuccess < SUCCESS_INTERVAL_MS) {
                    return@withContext UpdateCheckResult.Cooldown
                }
                val lastFailure = preferences.getLong(FAILURE_KEY, 0L)
                if (now - lastFailure < FAILURE_INTERVAL_MS) {
                    return@withContext UpdateCheckResult.Cooldown
                }
            }

            var connection: HttpURLConnection? = null
            try {
                connection = (URL(API_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "StudyFocus-Android")
                    setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                }

                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    preferences.edit().putLong(FAILURE_KEY, now).apply()
                    return@withContext UpdateCheckResult.Failed(
                        "GitHub couldn't provide release information right now. Please try again later."
                    )
                }

                val json = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val release = JSONObject(json)
                val tag = release.optString("tag_name").removePrefix("v").trim()
                if (tag.isBlank()) {
                    preferences.edit().putLong(FAILURE_KEY, now).apply()
                    return@withContext UpdateCheckResult.Failed("The latest release has no valid version tag.")
                }

                preferences.edit()
                    .putLong(SUCCESS_KEY, now)
                    .remove(FAILURE_KEY)
                    .apply()

                val installedVersion = context.packageManager
                    .getPackageInfo(context.packageName, 0).versionName ?: "0"
                if (compareVersions(tag, installedVersion) <= 0) {
                    return@withContext UpdateCheckResult.UpToDate
                }

                val assets = release.optJSONArray("assets")
                var apkUrl: String? = null
                if (assets != null) {
                    for (index in 0 until assets.length()) {
                        val asset = assets.optJSONObject(index) ?: continue
                        val name = asset.optString("name")
                        val url = asset.optString("browser_download_url")
                        if (name.endsWith(".apk", ignoreCase = true) &&
                            url.startsWith("https://github.com/")) {
                            apkUrl = url
                            break
                        }
                    }
                }

                val releaseUrl = release.optString("html_url")
                    .takeIf { it.startsWith("https://github.com/") }
                    ?: "https://github.com/CarbonSteel18/StudyFocus-Public/releases"

                UpdateCheckResult.Available(
                    version = tag,
                    releaseName = release.optString("name", "StudyFocus $tag"),
                    notes = release.optString("body").take(4_000),
                    releaseUrl = releaseUrl,
                    apkUrl = apkUrl
                )
            } catch (_: Exception) {
                preferences.edit().putLong(FAILURE_KEY, now).apply()
                UpdateCheckResult.Failed(
                    "Couldn't check for updates. Check your internet connection and try again."
                )
            } finally {
                connection?.disconnect()
            }
        }

    /**
     * Release suffixes are sequential build revisions, not prerelease markers:
     * 1.0.5 < 1.0.5a < 1.0.5b < 1.0.6.
     */
    internal fun compareVersions(first: String, second: String): Int {
        val a = VERSION_PATTERN.matchEntire(first.trim())
            ?: return first.compareTo(second, ignoreCase = true)
        val b = VERSION_PATTERN.matchEntire(second.trim())
            ?: return first.compareTo(second, ignoreCase = true)

        for (index in 1..3) {
            val left = a.groupValues[index].toLong()
            val right = b.groupValues[index].toLong()
            if (left != right) return left.compareTo(right)
        }

        val leftSuffix = suffixOrdinal(a.groupValues[4])
        val rightSuffix = suffixOrdinal(b.groupValues[4])
        return leftSuffix.compareTo(rightSuffix)
    }

    private fun suffixOrdinal(suffix: String): Long =
        suffix.lowercase().fold(0L) { total, character ->
            total * 26L + (character - 'a' + 1)
        }
}
