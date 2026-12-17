package com.example.battery_level

import android.util.Log
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

const val TAG = "BatteryLog"

data class NotionResult(val ok: Boolean, val message: String)

object NotionLogger {
    private const val NOTION_VERSION = "2022-06-28"

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    /** e.g. "2026-12-16 15:40:12 — Battery 78% (charging) [push]" */
    fun formatLine(status: BatteryStatus, source: String): String {
        val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val state = if (status.charging) "charging" else "not charging"
        return "$time — Battery ${status.percent}% ($state) [$source]"
    }

    /** Appends one bulleted line to the Notion page. Blocking: call off the main thread. */
    fun appendLine(text: String): NotionResult {
        val token = BuildConfig.NOTION_TOKEN
        val pageId = BuildConfig.NOTION_PAGE_ID
        if (token.isBlank() || pageId.isBlank()) {
            return NotionResult(false, "notion.token / notion.pageId missing in android/local.properties")
                .also { Log.e(TAG, it.message) }
        }

        val richText = JSONArray().put(
            JSONObject().put("type", "text").put("text", JSONObject().put("content", text))
        )
        val block = JSONObject()
            .put("object", "block")
            .put("type", "bulleted_list_item")
            .put("bulleted_list_item", JSONObject().put("rich_text", richText))
        val body = JSONObject().put("children", JSONArray().put(block)).toString()

        val request = Request.Builder()
            .url("https://api.notion.com/v1/blocks/$pageId/children")
            .header("Authorization", "Bearer $token")
            .header("Notion-Version", NOTION_VERSION)
            .patch(body.toRequestBody("application/json".toMediaType()))
            .build()

        return try {
            client.newCall(request).execute().use { resp ->
                if (resp.isSuccessful) {
                    Log.i(TAG, "Notion OK (${resp.code}): $text")
                    NotionResult(true, "Logged: $text")
                } else {
                    val err = resp.body?.string().orEmpty().take(300)
                    Log.e(TAG, "Notion error ${resp.code}: $err")
                    NotionResult(false, "Notion error ${resp.code}: $err")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Notion request failed", e)
            NotionResult(false, "Request failed: ${e.message}")
        }
    }

    /** Reads the battery and logs it. Blocking. */
    fun logBattery(context: android.content.Context, source: String): NotionResult {
        val status = BatteryReader.read(context)
        return appendLine(formatLine(status, source))
    }
}
