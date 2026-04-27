package com.sph.exambrowser.data.repository.fake

import com.sph.exambrowser.data.local.datastore.SessionDataStoreManager
import com.sph.exambrowser.data.mock.MockData
import com.sph.exambrowser.domain.model.AppConfig
import com.sph.exambrowser.domain.model.UrlPatternConfig
import com.sph.exambrowser.domain.model.WhitelistDomain
import com.sph.exambrowser.domain.repository.ConfigRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class FakeConfigRepository @Inject constructor(
    private val sessionStore: SessionDataStoreManager,
) : ConfigRepository {
    private val appConfigState = MutableStateFlow(MockData.appConfig)

    override fun getAppConfig(): Flow<AppConfig> = appConfigState.asStateFlow()

    override suspend fun refreshAppConfig(): AppConfig {
        val refreshed = MockData.appConfig
        appConfigState.value = refreshed
        sessionStore.cacheAppConfig(
            rawJson = "{\"moodleBaseUrl\":\"${refreshed.moodleBaseUrl}\",\"updatedAt\":\"${refreshed.updatedAt}\"}",
        )
        return refreshed
    }

    override suspend fun getWhitelistDomains(): List<WhitelistDomain> {
        return appConfigState.value.whitelistDomains
    }

    override suspend fun getUrlPatterns(): List<UrlPatternConfig> {
        return appConfigState.value.urlPatterns
    }
}
