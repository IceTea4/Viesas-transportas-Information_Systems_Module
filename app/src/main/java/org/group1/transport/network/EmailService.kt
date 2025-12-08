package org.group1.transport.network

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object EmailService {
    private const val TAG = "EmailService"
    private const val ENDPOINT = "https://transport-kln5w16rv-niggers-projects-f4a1a48e.vercel.app/api/send-verification"
    private const val API_KEY = "secret67"

    suspend fun sendVerificationEmail(email: String, code: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = URL(ENDPOINT)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
                connectTimeout = 8000
                readTimeout = 8000
            }

            val body = """{"email":"$email","code":"$code","apiKey":"$API_KEY"}"""
            conn.outputStream.use { it.write(body.toByteArray()) }

            val status = conn.responseCode
            val responseText = try {
                BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            } catch (e: Exception) {
                BufferedReader(InputStreamReader(conn.errorStream ?: conn.inputStream)).use { it.readText() }
            }

            Log.d(TAG, "HTTP $status response: $responseText")

            val success = status in 200..299
            conn.disconnect()
            success
        } catch (e: Exception) {
            Log.e(TAG, "sendVerificationEmail error", e)
            false
        }
    }
}