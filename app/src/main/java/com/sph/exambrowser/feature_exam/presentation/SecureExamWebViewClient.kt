package com.sph.exambrowser.feature_exam.presentation

import android.graphics.Bitmap
import android.net.http.SslError
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

enum class NavigationDecision {
    ALLOW,
    BLOCK_FORBIDDEN_DOMAIN,
    BLOCK_REQUIRE_ENTRY_CODE,
}

class SecureExamWebViewClient(
    private val evaluateNavigation: (String) -> NavigationDecision,
    private val onRequireEntryCode: (String) -> Unit,
    private val onUrlBlocked: (String) -> Unit,
    private val onPageStarted: (String) -> Unit,
    private val onPageFinished: (String, String?) -> Unit,
    private val onPageError: (String) -> Unit,
) : WebViewClient() {
    override fun shouldOverrideUrlLoading(
        view: WebView?,
        request: WebResourceRequest?,
    ): Boolean {
        val targetUrl = request?.url?.toString().orEmpty()
        if (targetUrl.isBlank()) return true

        return when (evaluateNavigation(targetUrl)) {
            NavigationDecision.ALLOW -> false
            NavigationDecision.BLOCK_FORBIDDEN_DOMAIN -> {
                onUrlBlocked(targetUrl)
                true
            }
            NavigationDecision.BLOCK_REQUIRE_ENTRY_CODE -> {
                onRequireEntryCode(targetUrl)
                true
            }
        }
    }

    override fun onPageStarted(
        view: WebView?,
        url: String?,
        favicon: Bitmap?,
    ) {
        super.onPageStarted(view, url, favicon)
        if (!url.isNullOrBlank()) onPageStarted(url)
    }

    override fun onPageFinished(
        view: WebView?,
        url: String?,
    ) {
        super.onPageFinished(view, url)
        if (!url.isNullOrBlank()) onPageFinished(url, view?.title)
    }

    override fun onReceivedError(
        view: WebView?,
        request: WebResourceRequest?,
        error: WebResourceError?,
    ) {
        super.onReceivedError(view, request, error)
        if (request?.isForMainFrame == true) {
            onPageError(error?.description?.toString().orEmpty())
        }
    }

    override fun onReceivedSslError(
        view: WebView?,
        handler: SslErrorHandler,
        error: SslError?,
    ) {
        handler.cancel()
        onPageError("SSL error: ${error?.primaryError ?: "unknown"}")
    }
}
