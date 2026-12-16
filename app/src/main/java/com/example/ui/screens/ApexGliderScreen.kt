package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.AccountStatus
import com.example.data.model.AppLanguage
import com.example.data.model.UserAccount
import com.example.i18n.LocalStrings
import com.example.ui.theme.DirectorGoldGlow
import com.example.ui.theme.DirectorGoldPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.util.LocalSoundEffects
import java.io.ByteArrayInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val APEX_GLIDER_HOST = "apexglider.udvabon.local"
private const val APEX_GLIDER_ENTRY_URL = "https://$APEX_GLIDER_HOST/index.html"
private const val APEX_GLIDER_ASSETS_DIR = "apex_glider"

@Composable
fun ApexGliderScreen(
    user: UserAccount,
    bestScore: Int,
    gamesPlayed: Int,
    soundEffectsEnabled: Boolean,
    language: AppLanguage,
    onToggleSoundEffects: (Boolean) -> Unit,
    onRecordScore: (Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val soundEffects = LocalSoundEffects.current
    val isPlayBlocked = user.isGamePlayBlocked

    BackHandler(onBack = onBack)

    var lastRunScore by remember { mutableIntStateOf(0) }
    var webPageReady by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val deviceAudible = remember(soundEffectsEnabled, context) {
        isDeviceAudibleForGame(context)
    }
    val effectiveSoundEnabled = soundEffectsEnabled && deviceAudible

    val currentEffectiveSound by rememberUpdatedState(effectiveSoundEnabled)
    val currentPlayBlocked by rememberUpdatedState(isPlayBlocked)
    val currentOnToggleSound by rememberUpdatedState(onToggleSoundEffects)
    val currentOnRecordScore by rememberUpdatedState(onRecordScore)
    val currentSoundEffects by rememberUpdatedState(soundEffects)

    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    val bridge = remember(mainHandler) {
        object {
            @JavascriptInterface
            fun isSoundEnabled(): Boolean = currentEffectiveSound

            @JavascriptInterface
            fun isPlayBlocked(): Boolean = currentPlayBlocked

            @JavascriptInterface
            fun onMuteChanged(muted: Boolean) {
                mainHandler.post {
                    currentOnToggleSound(!muted)
                }
            }

            @JavascriptInterface
            fun onRunFinished(score: Int, @Suppress("UNUSED_PARAMETER") webBest: Int) {
                mainHandler.post {
                    lastRunScore = score.coerceAtLeast(0)
                    currentOnRecordScore(score.coerceAtLeast(0))
                }
            }

            @JavascriptInterface
            fun onBlockedPlayAttempt() {
                mainHandler.post {
                    currentSoundEffects.playError()
                }
            }
        }
    }

    // Push live Settings / Mute & Director block state into the WebGL engine whenever they change
    LaunchedEffect(webViewRef, webPageReady, effectiveSoundEnabled, isPlayBlocked) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!webPageReady) return@LaunchedEffect
        val mutedJs = if (effectiveSoundEnabled) "false" else "true"
        val blockedJs = if (isPlayBlocked) "true" else "false"
        wv.evaluateJavascript(
            "window.UdvabonHostBridge?.setHostMuted?.($mutedJs); window.UdvabonHostBridge?.setPlayBlocked?.($blockedJs);",
            null
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                removeJavascriptInterface("UdvabonBridge")
                onPause()
                destroy()
            }
            webViewRef = null
        }
    }

    val blockReasonText = remember(user, language, strings) {
        if (user.status == AccountStatus.SUSPENDED) {
            val dateStr = user.suspendedUntilMillis?.let {
                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it))
            }.orEmpty()
            val detail = listOfNotNull(
                dateStr.takeIf { it.isNotBlank() }?.let { "${strings.suspendedUntilLabel} $it" },
                user.suspensionReason?.takeIf { it.isNotBlank() }
            ).joinToString(" • ")
            if (detail.isNotBlank()) "${strings.apexGliderSuspendedBody}\n$detail" else strings.apexGliderSuspendedBody
        } else {
            val reason = user.gameRevocationReason?.takeIf { it.isNotBlank() }
            if (reason != null) "${strings.apexGliderRevokedBody}\n\"$reason\"" else strings.apexGliderRevokedBody
        }
    }

    val displayedBest = maxOf(bestScore, lastRunScore)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF06101E),
                        Color(0xFF0B101B)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("apex_glider_screen")
    ) {
        // Udvabon Host Header Bar (always accessible above 3D viewport)
        Surface(
            color = Color(0xFF0B1526),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("apex_glider_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.cancelButton,
                        tint = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FlightTakeoff,
                            contentDescription = null,
                            tint = DirectorGoldPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = strings.apexGliderTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = StatusSuccess.copy(alpha = 0.20f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = null,
                                    tint = Color(0xFF6EE7B7),
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = strings.apexGliderOfflineReady,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF6EE7B7)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${strings.apexGliderBestScoreLabel}: $displayedBest  •  Runs: $gamesPlayed",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCBD5E1),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = { onToggleSoundEffects(!soundEffectsEnabled) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("apex_glider_sound_toggle")
                ) {
                    Icon(
                        imageVector = if (soundEffectsEnabled) {
                            Icons.AutoMirrored.Filled.VolumeUp
                        } else {
                            Icons.AutoMirrored.Filled.VolumeOff
                        },
                        contentDescription = strings.soundEffectsSetting,
                        tint = if (soundEffectsEnabled) DirectorGoldGlow else Color(0xFF94A3B8)
                    )
                }
            }
        }

        // 3D Three.js Offline Viewport + Director Play Block Guard
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .padding(bottom = 10.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0B101B))
        ) {
            if (!Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
                ApexGliderWebView(
                    bridge = bridge,
                    onWebViewCreated = { wv -> webViewRef = wv },
                    onPageFinished = { webPageReady = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("apex_glider_canvas")
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("apex_glider_canvas")
                )
            }

            if (!webPageReady && !Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0B101B).copy(alpha = 0.88f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = DirectorGoldPrimary)
                        Text(
                            text = strings.apexGliderTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Director-Enforced Play Block: Member can view the 3D scene behind,
            // while gameplay & start remain strictly locked.
            if (isPlayBlocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF050B16).copy(alpha = 0.62f))
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF141E30).copy(alpha = 0.94f),
                        border = BorderStroke(1.5.dp, StatusDanger.copy(alpha = 0.78f)),
                        modifier = Modifier
                            .widthIn(max = 430.dp)
                            .testTag("apex_glider_blocked_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(StatusDanger.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Block,
                                    contentDescription = strings.apexGliderBlockedTitle,
                                    tint = StatusDanger,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = strings.apexGliderBlockedTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = blockReasonText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFCA5A5),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = strings.apexGliderViewOnlyHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1),
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { soundEffects.playError() },
                                enabled = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("apex_glider_start_button")
                            ) {
                                Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(strings.apexGliderBlockedBadge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun ApexGliderWebView(
    bridge: Any,
    onWebViewCreated: (WebView) -> Unit,
    onPageFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(android.graphics.Color.parseColor("#0B101B"))
                isFocusable = true
                isFocusableInTouchMode = true
                requestFocus()

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    builtInZoomControls = false
                    displayZoomControls = false
                    allowFileAccess = false
                    allowContentAccess = false
                    cacheMode = WebSettings.LOAD_DEFAULT
                }

                addJavascriptInterface(bridge, "UdvabonBridge")
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): WebResourceResponse? {
                        val url = request?.url ?: return null
                        if (url.host != APEX_GLIDER_HOST) return null
                        val rawPath = url.path?.trimStart('/')?.takeIf { it.isNotEmpty() } ?: "index.html"
                        if (rawPath.contains("..")) return null
                        return openAssetResponse(ctx, "$APEX_GLIDER_ASSETS_DIR/$rawPath")
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        view?.requestFocus()
                        onPageFinished()
                    }
                }

                onWebViewCreated(this)
                loadUrl(APEX_GLIDER_ENTRY_URL)
            }
        }
    )
}

private fun openAssetResponse(context: Context, assetPath: String): WebResourceResponse {
    return runCatching {
        val stream = context.assets.open(assetPath)
        WebResourceResponse(guessAssetMimeType(assetPath), "UTF-8", stream)
    }.getOrElse {
        WebResourceResponse(
            "text/plain",
            "UTF-8",
            404,
            "Not Found",
            emptyMap(),
            ByteArrayInputStream(ByteArray(0))
        )
    }
}

private fun guessAssetMimeType(path: String): String {
    val lower = path.lowercase(Locale.US)
    return when {
        lower.endsWith(".html") -> "text/html"
        lower.endsWith(".js") || lower.endsWith(".mjs") -> "application/javascript"
        lower.endsWith(".css") -> "text/css"
        lower.endsWith(".json") -> "application/json"
        lower.endsWith(".svg") -> "image/svg+xml"
        lower.endsWith(".png") -> "image/png"
        lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
        lower.endsWith(".woff2") -> "font/woff2"
        lower.endsWith(".wasm") -> "application/wasm"
        else -> "application/octet-stream"
    }
}

private fun isDeviceAudibleForGame(context: Context): Boolean {
    if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) return true
    return runCatching {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return false
        if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
            return false
        }
        val musicVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val notifVol = audioManager.getStreamVolume(AudioManager.STREAM_NOTIFICATION)
        musicVol > 0 || notifVol > 0
    }.getOrDefault(false)
}
