package com.sph.exambrowser.data.remote.api

import com.sph.exambrowser.data.local.datastore.SessionDataStoreManager
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

@Singleton
class AuthTokenInterceptor @Inject constructor(
    private val sessionStore: SessionDataStoreManager,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { sessionStore.adminSessionFlow.first()?.token.orEmpty() }
        val requestBuilder = chain.request().newBuilder()
            .header("Accept", "application/json")

        if (token.isNotBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}
