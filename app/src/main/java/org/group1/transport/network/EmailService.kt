package org.group1.transport.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object EmailService {
    // Replace with your deployed URL
    private const val ENDPOINT = "https://YOUR_CLOUD_FUNCTION_URL/sendVerification"
    // Simple shared secret for prototype
    private const val API_KEY = "replace_me_with_a_secret"

    suspend fun sendVerificationEmail(email: String, code: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = URL(ENDPOINT)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
                connectTimeout = 5000
                readTimeout = 5000
            }
            val body = """{"email":"$email","code":"$code","apiKey":"$API_KEY"}"""
            conn.outputStream.use { it.write(body.toByteArray()) }
            val success = conn.responseCode in 200..299
            conn.disconnect()
            success
        } catch (e: Exception) {
            false
        }
    }
}