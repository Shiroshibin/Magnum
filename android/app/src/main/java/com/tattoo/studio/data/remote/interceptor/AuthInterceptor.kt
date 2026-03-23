package com.tattoo.studio.data.remote.interceptor

import com.tattoo.studio.data.local.prefs.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager,
) : Interceptor {

    companion object {
        val authFailureOccurred = AtomicBoolean(false)
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val accessToken = runBlocking { tokenManager.getAccessToken() }

        val request = chain.request().newBuilder().apply {
            if (accessToken != null) {
                addHeader("Authorization", "Bearer $accessToken")
            }
        }.build()

        val response = chain.proceed(request)

        if (response.code == 401) {
            val newToken = runBlocking { tryRefresh(tokenManager) }

            if (newToken == null) {
                runBlocking { tokenManager.clearTokens() }
                authFailureOccurred.set(true)
                return response
            }

            response.close()

            val retryRequest = chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $newToken")
                .build()
            return chain.proceed(retryRequest)
        }

        return response
    }

    private suspend fun tryRefresh(tokenManager: TokenManager): String? {
        val refreshToken = tokenManager.getRefreshToken() ?: return null
        return try {
            val client = okhttp3.OkHttpClient.Builder()
                .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            val mediaType = "application/json".toMediaTypeOrNull()
            val body = """{"refresh_token":"$refreshToken"}""".toRequestBody(mediaType)
            val req = okhttp3.Request.Builder()
                .url("${com.tattoo.studio.BuildConfig.BASE_URL}/api/auth/refresh")
                .post(body)
                .build()

            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val json = resp.body.string() ?: return null
                    val gson = com.google.gson.Gson()
                    val tokens = gson.fromJson(json, com.tattoo.studio.data.remote.dto.TokenPairDto::class.java)
                    tokenManager.saveTokens(tokens.accessToken, tokens.refreshToken)
                    tokens.accessToken
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            null
        }
    }
}
