package com.example.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.YoutubeRed
import java.io.ByteArrayInputStream

// Ad-blocking network patterns
private val BLOCKED_AD_DOMAINS = listOf(
    "googleads.g.doubleclick.net",
    "pubads.g.doubleclick.net",
    "pagead2.googlesyndication.com",
    "securepubads.g.doubleclick.net",
    "static.doubleclick.net",
    "adservice.google.com"
)

// Optimized script: skips ads efficiently, blocks screen-lock pauses, prevents buffer starvation in PiP,
// and notifies native Android of playback transitions.
private const val AD_SKIPPER_JAVASCRIPT = """
(function() {
    if (window.__p44rth_script_active) return;
    window.__p44rth_script_active = true;

    var lastReportedState = null;
    function notifyVideoState(playing) {
        var boolState = !!playing;
        if (lastReportedState === boolState) return;
        lastReportedState = boolState;
        try {
            if (window.AndroidBridge && window.AndroidBridge.onVideoState) {
                window.AndroidBridge.onVideoState(boolState);
            }
        } catch(e) {}
    }

    // 1. Permanently override Page Visibility API on document and prototypes to prevent lock-screen pauses
    try {
        var targets = [document, Document.prototype, Object.getPrototypeOf(document) || {}];
        for (var t = 0; t < targets.length; t++) {
            try {
                Object.defineProperty(targets[t], 'hidden', { get: function() { return false; }, configurable: true });
                Object.defineProperty(targets[t], 'visibilityState', { get: function() { return 'visible'; }, configurable: true });
                Object.defineProperty(targets[t], 'webkitHidden', { get: function() { return false; }, configurable: true });
                Object.defineProperty(targets[t], 'webkitVisibilityState', { get: function() { return 'visible'; }, configurable: true });
            } catch(e) {}
        }
    } catch(e) {}

    // 2. Intercept addEventListener so YouTube scripts cannot listen for visibilitychange/blur to pause playback
    try {
        var origAddEventListener = EventTarget.prototype.addEventListener;
        EventTarget.prototype.addEventListener = function(type, listener, options) {
            if (type === 'visibilitychange' || type === 'webkitvisibilitychange' || type === 'pagehide' || type === 'blur') {
                return;
            }
            return origAddEventListener.call(this, type, listener, options);
        };
    } catch(e) {}

    try {
        window.onblur = null;
        window.onpagehide = null;
    } catch(e) {}

    // 3. Inject CSS to hide banners, promo spots, and overlay ads
    try {
        var style = document.createElement('style');
        style.type = 'text/css';
        style.innerHTML = `
            .ytp-ad-overlay-container,
            .ytp-ad-message-container,
            .video-ads,
            .ytp-ad-module,
            ytm-promoted-sparkles-web-renderer,
            ytm-promoted-video-renderer,
            ytm-companion-ad-renderer,
            ytd-promoted-video-renderer,
            ytd-display-ad-renderer,
            ytd-statement-banner-renderer,
            ytd-banner-promo-renderer,
            ytd-in-feed-ad-layout-renderer,
            #masthead-ad,
            .ad-container,
            .companion-ad-container,
            ytm-paid-content-overlay-renderer {
                display: none !important;
                visibility: hidden !important;
                height: 0 !important;
                max-height: 0 !important;
                opacity: 0 !important;
                pointer-events: none !important;
            }
        `;
        (document.head || document.documentElement).appendChild(style);
    } catch(e) {}

    var wasAdRunning = false;

    // Optimized ad skipper that runs efficiently without starving the audio decoder
    function processAdSkipping() {
        try {
            var player = document.querySelector('.html5-video-player, #movie_player, .player-container');
            var isAdShowing = player ? (
                player.classList.contains('ad-showing') ||
                player.classList.contains('ad-interrupting') ||
                document.querySelector('.ytp-ad-player-overlay, .ytp-ad-text') !== null
            ) : false;

            if (isAdShowing) {
                var skipButtons = document.querySelectorAll(
                    '.ytp-ad-skip-button, .ytp-ad-skip-button-modern, .ytp-skip-ad-button, .videoAdUiSkipButton, [id^="skip-button"], button[aria-label*="Skip ad"], button[aria-label*="skip ad"], button[aria-label*="Skip Ad"]'
                );
                for (var j = 0; j < skipButtons.length; j++) {
                    if (skipButtons[j] && typeof skipButtons[j].click === 'function') {
                        skipButtons[j].click();
                    }
                }

                var video = document.querySelector('video');
                if (video && !video.ended) {
                    wasAdRunning = true;
                    video.muted = true;
                    video.playbackRate = 16.0;
                    if (isFinite(video.duration) && video.duration > 0) {
                        video.currentTime = video.duration;
                    }
                }
            } else if (wasAdRunning) {
                wasAdRunning = false;
                var video = document.querySelector('video');
                if (video) {
                    video.playbackRate = 1.0;
                    video.muted = false;
                }
            }
        } catch(e) {}
    }

    setInterval(processAdSkipping, 400);
    processAdSkipping();

    // 4. Track user intent and smoothly handle buffering transitions in PiP
    var userIntendsPlaying = false;
    document.addEventListener('play', function(e) {
        if (e.target && e.target.tagName === 'VIDEO') {
            userIntendsPlaying = true;
            notifyVideoState(true);
        }
    }, true);

    document.addEventListener('click', function(e) {
        try {
            var target = e.target;
            var btn = target && target.closest ? (
                target.closest('.ytp-play-button') ||
                target.closest('button[aria-label*="Pause"]') ||
                target.closest('button[aria-label*="Play"]')
            ) : null;
            if (btn) {
                var v = document.querySelector('video');
                if (v) {
                    userIntendsPlaying = v.paused;
                    notifyVideoState(!v.paused);
                }
            }
        } catch(e) {}
    }, true);

    // Auto-resume cleanly without fighting buffering during PiP resolution transitions
    document.addEventListener('pause', function(e) {
        var v = e.target;
        if (v && v.tagName === 'VIDEO') {
            if (!userIntendsPlaying) {
                notifyVideoState(false);
                return;
            }
            if (!v.ended && !v.seeking) {
                var resumePlayback = function() {
                    if (userIntendsPlaying && v.paused && !v.ended && !v.seeking) {
                        v.play().catch(function(){});
                    }
                };
                if (v.readyState >= 3) {
                    setTimeout(resumePlayback, 120);
                } else {
                    var onCanPlay = function() {
                        v.removeEventListener('canplay', onCanPlay);
                        setTimeout(resumePlayback, 80);
                    };
                    v.addEventListener('canplay', onCanPlay);
                }
            }
        }
    }, true);

    document.addEventListener('ended', function(e) {
        if (e.target && e.target.tagName === 'VIDEO') {
            userIntendsPlaying = false;
            notifyVideoState(false);
        }
    }, true);

    // Periodic watchdog to keep playback running when screen is off or app is in background
    setInterval(function() {
        var v = document.querySelector('video');
        if (v) {
            if (userIntendsPlaying && v.paused && !v.ended && !v.seeking && v.readyState >= 3) {
                v.play().catch(function(){});
            }
            var isPlaying = !v.paused && !v.ended && v.readyState > 2;
            notifyVideoState(isPlaying);
        }
    }, 1200);
})();
"""

/**
 * JavaScript interface bridge to communicate video state from WebView to Android.
 */
class WebAppInterface(
    private val onPlayStateChanged: (Boolean) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onVideoState(playing: Boolean) {
        mainHandler.post {
            onPlayStateChanged(playing)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeBrowserScreen(
    modifier: Modifier = Modifier,
    initialUrl: String = "https://www.youtube.com",
    isInPiP: Boolean = false,
    onEnterPiP: () -> Unit = {},
    onPlayStateChanged: (Boolean) -> Unit = {},
    onRegisterTogglePlayPause: ((() -> Unit) -> Unit)? = null
) {
    val context = LocalContext.current
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var pageProgress by remember { mutableFloatStateOf(0f) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }

    // HTML5 Fullscreen video handling
    var customView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    // Handle back button: dismiss fullscreen first, then navigate history (disabled in PiP mode)
    BackHandler(enabled = !isInPiP && (customView != null || canGoBack)) {
        if (customView != null) {
            customViewCallback?.onCustomViewHidden()
            customView = null
            customViewCallback = null
        } else if (webViewInstance?.canGoBack() == true) {
            webViewInstance?.goBack()
        }
    }

    // Register toggle play/pause callback to allow PiP notification / remote action to control playback
    LaunchedEffect(webViewInstance) {
        onRegisterTogglePlayPause?.invoke {
            webViewInstance?.evaluateJavascript(
                """
                (function() {
                    var v = document.querySelector('video');
                    if (v) {
                        if (v.paused) {
                            v.play();
                        } else {
                            v.pause();
                        }
                    }
                })();
                """.trimIndent(),
                null
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewInstance?.let { webView ->
                webView.stopLoading()
                webView.destroy()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // If HTML5 video goes fullscreen, display the custom view on top
        if (customView != null) {
            AndroidView(
                factory = {
                    FrameLayout(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.BLACK)
                        customView?.let { view ->
                            (view.parent as? ViewGroup)?.removeView(view)
                            addView(view)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("fullscreen_video_container")
            )
        } else {
            // Main Web Browser View
            Box(
                modifier = if (isInPiP) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top))
                }
            ) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )

                            // Configure Cookies
                            val cookieManager = CookieManager.getInstance()
                            cookieManager.setAcceptCookie(true)
                            cookieManager.setAcceptThirdPartyCookies(this, true)

                            // Configure WebSettings for uninterrupted media playback
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                mediaPlaybackRequiresUserGesture = false
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                setSupportZoom(true)
                                builtInZoomControls = false
                                displayZoomControls = false
                                allowFileAccess = true
                                cacheMode = WebSettings.LOAD_DEFAULT
                                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            }

                            // Add Javascript bridge to communicate video state
                            addJavascriptInterface(WebAppInterface(onPlayStateChanged), "AndroidBridge")

                            // Keep navigation inside WebView and handle external app intents gracefully
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val url = request?.url?.toString() ?: return false
                                    return handleUrl(view, url)
                                }

                                @Deprecated("Deprecated in Java")
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    url: String?
                                ): Boolean {
                                    if (url == null) return false
                                    return handleUrl(view, url)
                                }

                                private fun handleUrl(view: WebView?, url: String): Boolean {
                                    // Handle intent schemes without crashing
                                    if (url.startsWith("intent:")) {
                                        try {
                                            val intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                                            val fallbackUrl = intent.getStringExtra("browser_fallback_url")
                                            if (fallbackUrl != null) {
                                                view?.loadUrl(fallbackUrl)
                                                return true
                                            }
                                        } catch (_: Exception) {
                                        }
                                        return true
                                    }

                                    // Prevent redirection to external Google Play Store or native app
                                    if (url.startsWith("market:") || url.startsWith("vnd.youtube:")) {
                                        return true
                                    }

                                    // Direct non-http schemes
                                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                                        return try {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            view?.context?.startActivity(intent)
                                            true
                                        } catch (_: Exception) {
                                            true
                                        }
                                    }

                                    // Load all web links directly inside this browser
                                    return false
                                }

                                override fun shouldInterceptRequest(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): WebResourceResponse? {
                                    val url = request?.url?.toString()?.lowercase() ?: return null
                                    if (BLOCKED_AD_DOMAINS.any { url.contains(it) }) {
                                        return WebResourceResponse(
                                            "text/plain",
                                            "UTF-8",
                                            ByteArrayInputStream(ByteArray(0))
                                        )
                                    }
                                    return super.shouldInterceptRequest(view, request)
                                }

                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    super.onPageStarted(view, url, favicon)
                                    isLoading = true
                                    loadError = null
                                    canGoBack = view?.canGoBack() == true
                                    view?.evaluateJavascript(AD_SKIPPER_JAVASCRIPT, null)
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    isLoading = false
                                    canGoBack = view?.canGoBack() == true
                                    view?.evaluateJavascript(AD_SKIPPER_JAVASCRIPT, null)
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    super.onReceivedError(view, request, error)
                                    if (request?.isForMainFrame == true) {
                                        isLoading = false
                                        loadError = "Unable to connect. Please check your internet connection."
                                    }
                                }
                            }

                            // WebChromeClient for video fullscreen and page loading progress
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    super.onProgressChanged(view, newProgress)
                                    pageProgress = newProgress / 100f
                                    if (newProgress >= 100) {
                                        isLoading = false
                                    }
                                    if (newProgress > 25) {
                                        view?.evaluateJavascript(AD_SKIPPER_JAVASCRIPT, null)
                                    }
                                    canGoBack = view?.canGoBack() == true
                                }

                                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                    super.onShowCustomView(view, callback)
                                    customView = view
                                    customViewCallback = callback
                                }

                                override fun onHideCustomView() {
                                    super.onHideCustomView()
                                    customViewCallback?.onCustomViewHidden()
                                    customView = null
                                    customViewCallback = null
                                }
                            }

                            loadUrl(initialUrl)
                            webViewInstance = this
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("youtube_webview")
                )

                // Ultra-thin loading line at the very top (hidden during PiP)
                if (!isInPiP) {
                    AnimatedVisibility(
                        visible = isLoading && pageProgress < 1f,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.TopCenter)
                    ) {
                        LinearProgressIndicator(
                            progress = { pageProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .testTag("browser_loading_bar"),
                            color = YoutubeRed,
                            trackColor = Color.Transparent
                        )
                    }
                }

                // Error / Offline Retry UI (hidden during PiP)
                if (!isInPiP && loadError != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.95f))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Connection Issue",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = loadError ?: "Please check your network and try again.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.LightGray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = {
                                    loadError = null
                                    isLoading = true
                                    webViewInstance?.reload()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = YoutubeRed,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("browser_retry_button")
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }

                // Floating Action Button to enter Picture-in-Picture mode (visible when not in PiP)
                if (!isInPiP) {
                    FloatingActionButton(
                        onClick = onEnterPiP,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(end = 16.dp, bottom = 24.dp)
                            .size(54.dp)
                            .testTag("floating_pip_button"),
                        shape = CircleShape,
                        containerColor = YoutubeRed,
                        contentColor = Color.White
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureInPictureAlt,
                            contentDescription = "Enter Picture in Picture",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}
