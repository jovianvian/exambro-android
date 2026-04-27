package com.sph.exambrowser.feature_exam.presentation

import android.net.Uri
import com.sph.exambrowser.domain.model.UrlPatternConfig

object WebUrlSecurity {
    fun isAllowedUrl(
        url: String,
        allowedDomains: List<String>,
    ): Boolean {
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        val host = uri.host?.lowercase().orEmpty()
        val scheme = uri.scheme?.lowercase().orEmpty()
        if (host.isBlank()) return false
        if (scheme != "https" && scheme != "http") return false

        return allowedDomains
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .any { allowed ->
                host == allowed || host.endsWith(".$allowed")
            }
    }

    fun isExamAreaUrl(
        url: String,
        patterns: List<UrlPatternConfig>,
    ): Boolean {
        val target = url.lowercase()
        val examPatterns = patterns.filter { it.isExamEntryPoint }
        if (examPatterns.isEmpty()) return false

        return examPatterns.any { cfg ->
            val rawPattern = cfg.pattern.trim()
            if (rawPattern.isBlank()) return@any false

            if (cfg.isRegex) {
                runCatching { Regex(rawPattern, RegexOption.IGNORE_CASE).containsMatchIn(url) }
                    .getOrDefault(false)
            } else {
                val normalized = rawPattern.lowercase()
                if (normalized.contains("*")) {
                    val regexPattern = normalized.replace(".", "\\.").replace("*", ".*")
                    runCatching { Regex(regexPattern, RegexOption.IGNORE_CASE).containsMatchIn(target) }
                        .getOrDefault(false)
                } else {
                    target.contains(normalized)
                }
            }
        }
    }
}
