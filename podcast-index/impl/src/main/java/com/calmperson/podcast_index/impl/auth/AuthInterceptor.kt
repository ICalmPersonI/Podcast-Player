package com.calmperson.podcast_index.impl.auth

import okhttp3.Interceptor
import okhttp3.Response
import java.security.MessageDigest

class AuthInterceptor : Interceptor {

    companion object {
        private const val USER_AGENT = "Podcast Player (Android; contact: SadMan5421@proton.me)"
        private val API_KEY = run {
            val resource = object {}.javaClass.getResource("/api.key")
                ?: throw IllegalArgumentException("API key file not found: /api.key")
            resource.readText()
        }
        private val API_SECRET = run {
            val resource = object {}.javaClass.getResource("/secret.key")
                ?: throw IllegalArgumentException("API secret file not found: /secret.key")
            resource.readText()
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val timestamp = System.currentTimeMillis() / 1000

        val authorization = sha1(
            "$API_KEY$API_SECRET$timestamp"
        )

        val request = chain.request()
            .newBuilder()
            .header("User-Agent", USER_AGENT)
            .header("X-Auth-Key", API_KEY)
            .header("X-Auth-Date", timestamp.toString())
            .header("Authorization", authorization)
            .build()

        return chain.proceed(request)
    }

    private fun sha1(input: String): String {
        val bytes = MessageDigest
            .getInstance("SHA-1")
            .digest(input.toByteArray(Charsets.UTF_8))

        return bytes.joinToString("") { "%02x".format(it) }
    }
}