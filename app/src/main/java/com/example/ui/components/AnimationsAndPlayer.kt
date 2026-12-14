package com.example.ui.components

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.i18n.LocalStrings
import com.example.ui.theme.DirectorGoldPrimary
import com.example.ui.theme.LocalGlassTokens
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SplashOpeningOverlay(
    visible: Boolean,
    logoUrl: String,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(250)),
        exit = fadeOut(tween(450))
    ) {
        val strings = LocalStrings.current
        val scale = remember { Animatable(0.65f) }
        val alpha = remember { Animatable(0f) }

        LaunchedEffect(Unit) {
            alpha.animateTo(1f, animationSpec = tween(550))
            scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f))
        }

        val infiniteTransition = rememberInfiniteTransition(label = "splashRings")
        val ringExpand by infiniteTransition.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.25f,
            animationSpec = infiniteRepeatable(
                animation = tween(1700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ringExpand"
        )
        val rotation by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(8000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orbit"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF063B2B),
                            Color(0xFF0B5842),
                            Color(0xFF072B22)
                        )
                    )
                )
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height * 0.42f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x55F59E0B), Color.Transparent),
                        center = center,
                        radius = 230.dp.toPx() * ringExpand
                    ),
                    radius = 230.dp.toPx() * ringExpand,
                    center = center
                )
                drawCircle(
                    color = Color(0x55FDE68A),
                    radius = 104.dp.toPx() * ringExpand,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = Color(0x33FFFFFF),
                    radius = 132.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            Column(
                modifier = Modifier
                    .padding(horizontal = 28.dp)
                    .alpha(alpha.value)
                    .scale(scale.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .clip(CircleShape)
                        .border(3.dp, DirectorGoldPrimary, CircleShape)
                        .background(Color.White)
                        .padding(4.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (logoUrl.isNotBlank()) {
                        AsyncImage(
                            model = logoUrl,
                            contentDescription = strings.orgFullName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_udvabon_logo),
                            contentDescription = strings.orgFullName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    text = strings.appTitleShort,
                    style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFFFDE68A),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = strings.orgFullName,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = strings.orgLocation,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFFE2F5EE),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = strings.splashTagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE2F5EE),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Spacer(Modifier.height(34.dp))

                ContentLoadingWaveform(barColor = Color(0xFFFDE68A))

                Spacer(Modifier.height(14.dp))

                Text(
                    text = strings.tapToContinue,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f + 0.2f * sin(rotation * PI / 180f).toFloat())
                )
            }
        }
    }
}

@Composable
fun ContentLoadingWaveform(
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    val transition = rememberInfiniteTransition(label = "wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Canvas(
        modifier = modifier
            .width(84.dp)
            .height(28.dp)
    ) {
        val barCount = 5
        val spacing = 8.dp.toPx()
        val barWidth = (size.width - spacing * (barCount - 1)) / barCount
        for (i in 0 until barCount) {
            val factor = (sin(phase + i * 0.9f) + 1f) / 2f
            val h = size.height * (0.32f + 0.68f * factor)
            val top = (size.height - h) / 2f
            drawRoundRect(
                color = barColor,
                topLeft = Offset(i * (barWidth + spacing), top),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun OfflineNoInternetCard(
    onRetry: () -> Unit,
    onOpenOfflineLyrics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val transition = rememberInfiniteTransition(label = "offlineWave")
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offlinePulse"
    )

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(82.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color(0x28EF4444),
                        radius = (size.minDimension / 2f) * pulse
                    )
                    drawCircle(
                        color = Color(0x44EF4444),
                        radius = size.minDimension * 0.36f
                    )
                }
                Icon(
                    imageVector = Icons.Filled.CloudOff,
                    contentDescription = strings.noInternetTitle,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = strings.noInternetTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = strings.noInternetSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onRetry,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.retryConnection, maxLines = 1)
                }

                Button(
                    onClick = onOpenOfflineLyrics,
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LibraryMusic,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.viewOfflineLyrics, maxLines = 1)
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeEmbeddedCardPlayer(
    youtubeUrl: String,
    title: String,
    isOnline: Boolean,
    onOpenOfflineLyrics: () -> Unit,
    modifier: Modifier = Modifier,
    onEnterFullscreen: (() -> Unit)? = null
) {
    val strings = LocalStrings.current
    val glass = LocalGlassTokens.current
    val context = LocalContext.current
    val videoId = remember(youtubeUrl) { extractYoutubeVideoId(youtubeUrl) }
    var isPlayingEmbedded by remember(youtubeUrl) { mutableStateOf(false) }
    var isWebLoading by remember(youtubeUrl) { mutableStateOf(true) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(16.dp))
            .background(if (glass.isDark) Color(0xFF0E131D) else Color(0xFFE6EEF0))
            .border(1.dp, glass.glassBorder, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (!isOnline) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudOff,
                    contentDescription = strings.offlineMode,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(30.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.noInternetTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = onOpenOfflineLyrics,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(strings.viewOfflineLyrics, style = MaterialTheme.typography.labelMedium)
                }
            }
        } else if (isPlayingEmbedded && videoId != null) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        webChromeClient = object : WebChromeClient() {
                            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                callback?.onCustomViewHidden()
                                onEnterFullscreen?.invoke()
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                isWebLoading = false
                            }

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: RenderProcessGoneDetail?
                            ): Boolean {
                                isPlayingEmbedded = false
                                isWebLoading = false
                                return true
                            }
                        }
                        val html = """
                            <!DOCTYPE html>
                            <html>
                            <body style="margin:0;padding:0;background:#000;overflow:hidden;">
                            <iframe width="100%" height="100%" style="position:fixed;top:0;left:0;width:100%;height:100%;border:0;"
                              src="https://www.youtube.com/embed/$videoId?autoplay=1&playsinline=1&rel=0"
                              allow="autoplay; encrypted-media; picture-in-picture" allowfullscreen>
                            </iframe>
                            </body>
                            </html>
                        """.trimIndent()
                        loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
                    }
                },
                onRelease = { webView ->
                    webView.stopLoading()
                    webView.loadUrl("about:blank")
                    webView.destroy()
                },
                modifier = Modifier.fillMaxSize()
            )
            if (isWebLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ContentLoadingWaveform(barColor = Color.White)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = strings.loadingContent,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
            if (onEnterFullscreen != null) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            isPlayingEmbedded = false
                            onEnterFullscreen()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(38.dp)
                            .testTag("fullscreen_video_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Fullscreen,
                            contentDescription = strings.fullscreenVideoLabel,
                            tint = Color.White
                        )
                    }
                }
            }
        } else {
            val thumbUrl = videoId?.let { "https://img.youtube.com/vi/$it/hqdefault.jpg" }
            if (thumbUrl != null) {
                AsyncImage(
                    model = thumbUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_udvabon_cover),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.14f))
                    .clickable {
                        if (videoId != null) {
                            isWebLoading = true
                            isPlayingEmbedded = true
                        } else if (youtubeUrl.isNotBlank()) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl)))
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = strings.watchVideo,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }

            if (videoId != null && onEnterFullscreen != null) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    IconButton(
                        onClick = onEnterFullscreen,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(38.dp)
                            .testTag("fullscreen_video_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Fullscreen,
                            contentDescription = strings.fullscreenVideoLabel,
                            tint = Color.White
                        )
                    }
                }
            }

            if (youtubeUrl.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl)))
                            }
                        },
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = strings.openInYoutube,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "YouTube",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

private class FullscreenVideoJsBridge(
    private val onStateChanged: (Int) -> Unit
) {
    @JavascriptInterface
    fun onPlayerStateChanged(state: Int) {
        onStateChanged(state)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FullscreenVideoPlayerOverlay(
    youtubeUrl: String,
    title: String,
    onExitFullscreen: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val activity = remember(context) { context.findHostActivity() }
    val videoId = remember(youtubeUrl) { extractYoutubeVideoId(youtubeUrl) }

    var showControls by remember { mutableStateOf(true) }
    var isLandscape by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var isWebLoading by remember(youtubeUrl) { mutableStateOf(videoId != null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    BackHandler(onBack = onExitFullscreen)

    DisposableEffect(activity) {
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(isLandscape, activity) {
        activity?.requestedOrientation = if (isLandscape) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("fullscreen_video_overlay")
    ) {
        if (videoId != null) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        addJavascriptInterface(
                            FullscreenVideoJsBridge { ytState ->
                                post {
                                    // YT.PlayerState: 1 = PLAYING, 2 = PAUSED, 0 = ENDED
                                    if (ytState == 1) isPlaying = true
                                    else if (ytState == 2 || ytState == 0) isPlaying = false
                                }
                            },
                            "AndroidVideoBridge"
                        )
                        webChromeClient = object : WebChromeClient() {
                            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                callback?.onCustomViewHidden()
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                isWebLoading = false
                            }

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: RenderProcessGoneDetail?
                            ): Boolean {
                                isWebLoading = false
                                return true
                            }
                        }
                        val html = """
                            <!DOCTYPE html>
                            <html>
                            <head>
                              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                              <style>
                                html, body { margin:0; padding:0; width:100%; height:100%; background:#000; overflow:hidden; }
                                #player { position:fixed; top:0; left:0; width:100%; height:100%; border:0; }
                              </style>
                            </head>
                            <body>
                              <div id="player"></div>
                              <script src="https://www.youtube.com/iframe_api"></script>
                              <script>
                                var player = null;
                                var isMutedLocal = false;
                                function onYouTubeIframeAPIReady() {
                                  player = new YT.Player('player', {
                                    videoId: '$videoId',
                                    playerVars: {
                                      autoplay: 1,
                                      playsinline: 1,
                                      controls: 1,
                                      rel: 0,
                                      fs: 0,
                                      modestbranding: 1
                                    },
                                    events: {
                                      onReady: function(e) { e.target.playVideo(); },
                                      onStateChange: function(e) {
                                        if (window.AndroidVideoBridge) {
                                          window.AndroidVideoBridge.onPlayerStateChanged(e.data);
                                        }
                                      }
                                    }
                                  });
                                }
                                function udvabonPlay() { if (player && player.playVideo) player.playVideo(); }
                                function udvabonPause() { if (player && player.pauseVideo) player.pauseVideo(); }
                                function udvabonSeekBy(delta) {
                                  if (player && player.getCurrentTime && player.seekTo) {
                                    var target = Math.max(0, player.getCurrentTime() + delta);
                                    player.seekTo(target, true);
                                  }
                                }
                                function udvabonReplay() {
                                  if (player && player.seekTo) {
                                    player.seekTo(0, true);
                                    player.playVideo();
                                  }
                                }
                                function udvabonToggleMute() {
                                  if (!player) return false;
                                  if (player.isMuted && player.isMuted()) {
                                    player.unMute();
                                    isMutedLocal = false;
                                  } else if (player.mute) {
                                    player.mute();
                                    isMutedLocal = true;
                                  }
                                  return isMutedLocal;
                                }
                              </script>
                            </body>
                            </html>
                        """.trimIndent()
                        loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
                        webViewRef = this
                    }
                },
                onRelease = { webView ->
                    webViewRef = null
                    webView.stopLoading()
                    webView.loadUrl("about:blank")
                    webView.destroy()
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                if (youtubeUrl.isNotBlank()) {
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl)))
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.openInYoutube)
                    }
                }
                OutlinedButton(onClick = onExitFullscreen) {
                    Text(strings.exitFullscreenLabel, color = Color.White)
                }
            }
        }

        if (isWebLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ContentLoadingWaveform(barColor = Color.White)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.loadingContent,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }
        }

        // Top HUD bar (Back / Exit, Title, Rotate, Open in YouTube)
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.78f), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onExitFullscreen,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("exit_fullscreen_video_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.exitFullscreenLabel,
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { isLandscape = !isLandscape },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("rotate_fullscreen_video_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ScreenRotation,
                            contentDescription = strings.rotateScreenLabel,
                            tint = if (isLandscape) DirectorGoldPrimary else Color.White
                        )
                    }
                    if (youtubeUrl.isNotBlank()) {
                        IconButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl)))
                                }
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = strings.openInYoutube,
                                tint = Color.White
                            )
                        }
                    }
                    IconButton(
                        onClick = { showControls = false },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = strings.dismissAction,
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        if (!showControls) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.62f)
                ) {
                    IconButton(
                        onClick = { showControls = true },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = strings.watchVideo,
                            tint = Color.White
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.62f)
                ) {
                    IconButton(
                        onClick = onExitFullscreen,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("exit_fullscreen_video_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FullscreenExit,
                            contentDescription = strings.exitFullscreenLabel,
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Bottom Playback Controls Bar
        AnimatedVisibility(
            visible = showControls && videoId != null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color.Black.copy(alpha = 0.72f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { webViewRef?.evaluateJavascript("udvabonSeekBy(-10);", null) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay10,
                            contentDescription = "-10s",
                            tint = Color.White
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        IconButton(
                            onClick = {
                                if (isPlaying) {
                                    webViewRef?.evaluateJavascript("udvabonPause();", null)
                                    isPlaying = false
                                } else {
                                    webViewRef?.evaluateJavascript("udvabonPlay();", null)
                                    isPlaying = true
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("fullscreen_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = strings.watchVideo,
                                tint = Color.White
                            )
                        }
                    }

                    IconButton(
                        onClick = { webViewRef?.evaluateJavascript("udvabonSeekBy(10);", null) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Forward10,
                            contentDescription = "+10s",
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = {
                            webViewRef?.evaluateJavascript("udvabonReplay();", null)
                            isPlaying = true
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay,
                            contentDescription = strings.replayLabel,
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = {
                            webViewRef?.evaluateJavascript("udvabonToggleMute();") { res ->
                                isMuted = res == "true"
                            }
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isMuted) strings.unmuteLabel else strings.muteLabel,
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = onExitFullscreen,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FullscreenExit,
                            contentDescription = strings.exitFullscreenLabel,
                            tint = DirectorGoldPrimary
                        )
                    }
                }
            }
        }
    }
}

fun extractYoutubeVideoId(url: String): String? {
    if (url.isBlank()) return null
    val patterns = listOf(
        Regex("""(?:v=|/)([0-9A-Za-z_-]{11})(?:[&?/]|$)"""),
        Regex("""youtu\.be/([0-9A-Za-z_-]{11})"""),
        Regex("""shorts/([0-9A-Za-z_-]{11})""")
    )
    for (p in patterns) {
        val match = p.find(url)
        if (match != null) return match.groupValues[1]
    }
    return null
}
