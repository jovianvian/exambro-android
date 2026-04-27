package com.sph.exambrowser.data.repository.remote

import com.sph.exambrowser.data.local.datastore.SessionDataStoreManager
import com.sph.exambrowser.data.remote.api.ConfigApi
import com.sph.exambrowser.data.remote.api.toDomain
import com.sph.exambrowser.data.repository.fake.FakeConfigRepository
import com.sph.exambrowser.domain.model.AppConfig
import com.sph.exambrowser.domain.model.UrlPatternConfig
import com.sph.exambrowser.domain.model.WhitelistDomain
import com.sph.exambrowser.domain.repository.ConfigRepository
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Singleton
class LaravelConfigRepository @Inject constructor(
    private val configApi: ConfigApi,
    private val sessionStore: SessionDataStoreManager,
    private val fakeRepository: FakeConfigRepository,
) : ConfigRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val appConfigState = MutableStateFlow(com.sph.exambrowser.data.mock.MockData.appConfig)

    init {
        scope.launch {
            runCatching { refreshAppConfig() }
        }
    }

    override fun getAppConfig(): Flow<AppConfig> = appConfigState.asStateFlow()

    override suspend fun refreshAppConfig(): AppConfig {
        if (shouldUseFakeBackend()) {
            val fake = fakeRepository.refreshAppConfig()
            appConfigState.value = fake
            return fake
        }

        return try {
            val whitelistEnvelope = configApi.getWhitelistDomains()
            val patternsEnvelope = configApi.getExamUrlPatterns()
            if (!whitelistEnvelope.success) {
                throw IllegalStateException(whitelistEnvelope.message.ifBlank { "Failed to fetch whitelist domains." })
            }
            if (!patternsEnvelope.success) {
                throw IllegalStateException(patternsEnvelope.message.ifBlank { "Failed to fetch exam URL patterns." })
            }

            val whitelist = whitelistEnvelope.data?.whitelistDomains.orEmpty().map { it.toDomain() }
            val patterns = patternsEnvelope.data?.examUrlPatterns.orEmpty().map { it.toDomain() }

            val moodleBaseUrl = deriveMoodleBaseUrl(
                current = appConfigState.value.moodleBaseUrl,
                whitelistDomains = whitelist,
            )

            val merged = appConfigState.value.copy(
                moodleBaseUrl = moodleBaseUrl,
                whitelistDomains = whitelist,
                urlPatterns = patterns,
                updatedAt = Instant.now().toString(),
            )

            appConfigState.value = merged
            sessionStore.cacheAppConfig(
                rawJson = "{\"moodleBaseUrl\":\"${merged.moodleBaseUrl}\",\"updatedAt\":\"${merged.updatedAt}\"}",
            )
            merged
        } catch (ex: Throwable) {
            logRemoteError("Config.refreshAppConfig", ex)
            if (ex.shouldFallbackToFake()) {
                val fake = fakeRepository.refreshAppConfig()
                appConfigState.value = fake
                fake
            } else {
                throw IllegalStateException(ex.toRepositoryMessage("Failed to refresh app config."), ex)
            }
        }
    }

    override suspend fun getWhitelistDomains(): List<WhitelistDomain> {
        return refreshAppConfig().whitelistDomains
    }

    override suspend fun getUrlPatterns(): List<UrlPatternConfig> {
        return refreshAppConfig().urlPatterns
    }

    private fun deriveMoodleBaseUrl(
        current: String,
        whitelistDomains: List<WhitelistDomain>,
    ): String {
        val primaryDomain = whitelistDomains.firstOrNull()?.domain.orEmpty().trim()
        if (primaryDomain.isBlank()) return current
        return "https://$primaryDomain"
    }
}
