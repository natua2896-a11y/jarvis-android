package com.jarvis.app.ai

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object GeminiClient {

    // በኋላ በBuildConfig ወይም Settings ውስጥ ማስቀመጥ ይቻላል
    private const val MODEL = "gemini-2.5-flash"

    fun ask(prompt: String, apiKey: String = ""): String {
        if (apiKey.isBlank()) {
            return "API Key አልተዋቀረም። እባክህ Gemini API key አስገባ።"
        }

        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent?key=$apiKey"
        val url = URL(endpoint)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            doOutput = true
            connectTimeout = 15000
            readTimeout = 20000
        }

        val systemInstruction = """
            You are JARVIS, a concise personal AI assistant for an Android user.
            Understand Amharic (Ge'ez script), mixed Amharic/English ("Amharish"), and English.
            Reply naturally in clear Amharic unless the user asks strictly in English.
        """.trimIndent()

        val body = JSONObject().apply {
            put("system_instruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            })
            put("contents", JSONArray().put(
                JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                }
            ))
        }

        return try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
                writer.flush()
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val raw = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }

            if (code !in 200..299) {
                return "Gemini HTTP $code: $raw"
            }

            val json = JSONObject(raw)
            val candidates = json.optJSONArray("candidates") ?: return "ምንም መልስ አልተገኘም።"
            val parts = candidates.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts") ?: return "ባዶ መልስ ተመልሷል።"

            parts.optJSONObject(0)?.optString("text", "")?.ifBlank { "ባዶ መልስ።" } ?: "ባዶ መልስ።"
        } catch (e: Exception) {
            "ስህተት ተፈጥሯል: ${e.message}"
        } finally {
            conn.disconnect()
        }
    }
}
