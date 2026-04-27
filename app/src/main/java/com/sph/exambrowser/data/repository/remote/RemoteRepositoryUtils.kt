package com.sph.exambrowser.data.repository.remote

import com.sph.exambrowser.BuildConfig
import android.util.Log
import java.io.IOException
import retrofit2.HttpException

private const val DEFAULT_EXAM_ID = 1L
private const val DEFAULT_STUDENT_ID = 2L
private const val DEFAULT_SESSION_ID = 1L

internal fun String.toApiExamId(): Long = trim().toLongOrNull() ?: DEFAULT_EXAM_ID
internal fun String.toApiStudentId(): Long = trim().toLongOrNull() ?: DEFAULT_STUDENT_ID
internal fun String.toApiSessionId(): Long = trim().toLongOrNull() ?: DEFAULT_SESSION_ID

internal fun shouldUseFakeBackend(): Boolean = BuildConfig.USE_FAKE_BACKEND

internal fun logRemoteError(
    source: String,
    throwable: Throwable,
) {
    Log.e("SPH-Remote", "[$source] ${throwable.message}", throwable)
}

internal fun Throwable.shouldFallbackToFake(): Boolean {
    if (shouldUseFakeBackend()) return true
    return when (this) {
        is IOException -> true
        is HttpException -> code() >= 500
        else -> false
    }
}

internal fun Throwable.toRepositoryMessage(defaultMessage: String): String {
    if (this is HttpException) {
        val backendBody = response()?.errorBody()?.string().orEmpty()
        val backendMessage = "\"message\"\\s*:\\s*\"([^\"]+)\"".toRegex()
            .find(backendBody)
            ?.groupValues
            ?.getOrNull(1)
            ?.takeIf { it.isNotBlank() }
        if (!backendMessage.isNullOrBlank()) {
            return backendMessage
        }
    }
    return message?.takeIf { it.isNotBlank() } ?: defaultMessage
}
