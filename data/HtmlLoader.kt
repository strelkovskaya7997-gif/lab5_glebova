package com.example.lab5.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class HtmlLoader {

    suspend fun loadHtml(urlString: String): String = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL(urlString)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android Lab5)")
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                throw RuntimeException("HTTP $code: ${connection.responseMessage}")
            }

            connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                return@withContext reader.readText()
            }
        } finally {
            connection?.disconnect()
        }
    }
}