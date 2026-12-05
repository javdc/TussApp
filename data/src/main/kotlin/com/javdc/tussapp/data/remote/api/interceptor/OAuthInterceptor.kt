package com.javdc.tussapp.data.remote.api.interceptor

import com.javdc.tussapp.data.remote.datasource.TokenDataSource
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

class OAuthInterceptor(private val tokenDataSource: TokenDataSource) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = tokenDataSource.getAccessToken() ?: renewToken(failedToken = null)
        val response = chain.proceed(originalRequest.withToken(token))

        if (response.code == 401) {
            val newToken = renewToken(failedToken = token) ?: return response
            response.close()
            return chain.proceed(originalRequest.withToken(newToken))
        }

        return response
    }

    /**
     * Serializes token refreshes so concurrent requests reuse the first refreshed token.
     */
    private fun renewToken(failedToken: String?): String? = synchronized(lock) {
        val current = tokenDataSource.getAccessToken()
        if (current != null && current != failedToken) {
            current
        } else {
            runBlocking { tokenDataSource.refreshToken() }
        }
    }

    private fun Request.withToken(token: String?): Request =
        if (token.isNullOrBlank()) {
            this
        } else {
            newBuilder().header("Authorization", "Bearer $token").build()
        }

    private companion object {
        // Shared by all instances (Hilt doesn't scope the interceptor as a singleton)
        private val lock = Any()
    }
}
