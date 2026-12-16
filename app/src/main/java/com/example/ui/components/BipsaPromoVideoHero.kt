package com.bipsasolar.customer.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.util.Log
import android.view.Surface
import android.view.TextureView
import androidx.annotation.RawRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.bipsasolar.customer.R
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.ui.theme.BipsaTheme

private const val PROMO_VIDEO_TAG = "BipsaPromoVideo"

/**
 * Lightweight, lifecycle-aware looping muted video background using TextureView + MediaPlayer.
 * Automatically pauses when the app goes to background, resumes on foreground, scales cleanly
 * with center-crop, and falls back to the static branded solar sunrise image on any error.
 */
@Composable
fun BipsaPromoVideoBackground(
    @RawRes videoRawRes: Int = R.raw.bipsa_solar_promo,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isVideoRendering by remember { mutableStateOf(false) }
    var playbackFailed by remember { mutableStateOf(false) }

    val playerHolder = remember { PromoPlayerHolder() }

    val videoAlpha by animateFloatAsState(
        targetValue = if (isVideoRendering && !playbackFailed) 1f else 0f,
        animationSpec = tween(durationMillis = 450),
        label = "promo_video_fade"
    )

    // Lifecycle observer: pause when backgrounded, resume when login screen is visible
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    playerHolder.isLifecycleResumed = true
                    playerHolder.resumeIfReady()
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    playerHolder.isLifecycleResumed = false
                    playerHolder.pauseIfPlaying()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            playerHolder.release()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Static branded solar sunrise fallback — always rendered beneath until video starts
        // and immediately visible if video playback fails on any device.
        Image(
            painter = painterResource(id = R.drawable.solar_farm_golden_sunrise_1796831886630),
            contentDescription = stringResource(R.string.cd_hero_banner),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        if (!playbackFailed) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(videoAlpha)
                    .testTag("login_promo_video_surface"),
                factory = { viewContext ->
                    TextureView(viewContext).apply {
                        isOpaque = false
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                playerHolder.viewWidth = width
                                playerHolder.viewHeight = height
                                playerHolder.startVideo(
                                    context = context,
                                    textureView = this@apply,
                                    surfaceTexture = surfaceTexture,
                                    videoRawRes = videoRawRes,
                                    onRenderingStart = { isVideoRendering = true },
                                    onFailure = {
                                        playbackFailed = true
                                        isVideoRendering = false
                                    }
                                )
                            }

                            override fun onSurfaceTextureSizeChanged(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                playerHolder.viewWidth = width
                                playerHolder.viewHeight = height
                                playerHolder.applyCenterCrop(this@apply)
                            }

                            override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                                playerHolder.release()
                                return true
                            }

                            override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                        }
                    }
                }
            )
        }
    }
}

private class PromoPlayerHolder {
    private var mediaPlayer: MediaPlayer? = null
    private var surface: Surface? = null
    private var isPrepared: Boolean = false
    private var mediaVideoWidth: Int = 0
    private var mediaVideoHeight: Int = 0
    var viewWidth: Int = 0
    var viewHeight: Int = 0
    var isLifecycleResumed: Boolean = true

    fun startVideo(
        context: android.content.Context,
        textureView: TextureView,
        surfaceTexture: SurfaceTexture,
        @RawRes videoRawRes: Int,
        onRenderingStart: () -> Unit,
        onFailure: () -> Unit
    ) {
        release()
        try {
            val afd = context.resources.openRawResourceFd(videoRawRes)
            if (afd == null) {
                onFailure()
                return
            }
            val newSurface = Surface(surfaceTexture)
            surface = newSurface
            val mp = MediaPlayer().apply {
                setSurface(newSurface)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                setVolume(0f, 0f)
                setOnVideoSizeChangedListener { _, w, h ->
                    if (w > 0 && h > 0) {
                        mediaVideoWidth = w
                        mediaVideoHeight = h
                        applyCenterCrop(textureView)
                    }
                }
                setOnInfoListener { _, what, _ ->
                    if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                        onRenderingStart()
                    }
                    false
                }
                setOnPreparedListener { prepared ->
                    isPrepared = true
                    prepared.setVolume(0f, 0f)
                    prepared.isLooping = true
                    mediaVideoWidth = prepared.videoWidth
                    mediaVideoHeight = prepared.videoHeight
                    applyCenterCrop(textureView)
                    if (isLifecycleResumed) {
                        prepared.start()
                        onRenderingStart()
                    }
                }
                setOnErrorListener { _, what, extra ->
                    Log.w(PROMO_VIDEO_TAG, "MediaPlayer error what=$what extra=$extra; switching to branded static fallback")
                    release()
                    onFailure()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            Log.w(PROMO_VIDEO_TAG, "Failed to initialize promo video: ${e.message}")
            release()
            onFailure()
        }
    }

    fun applyCenterCrop(textureView: TextureView) {
        if (viewWidth <= 0 || viewHeight <= 0 || mediaVideoWidth <= 0 || mediaVideoHeight <= 0) return
        val viewRatio = viewWidth.toFloat() / viewHeight.toFloat()
        val videoRatio = mediaVideoWidth.toFloat() / mediaVideoHeight.toFloat()
        var scaleX = 1f
        var scaleY = 1f
        if (videoRatio > viewRatio) {
            scaleX = videoRatio / viewRatio
        } else {
            scaleY = viewRatio / videoRatio
        }
        val matrix = Matrix().apply {
            setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
        }
        textureView.setTransform(matrix)
    }

    fun pauseIfPlaying() {
        try {
            val mp = mediaPlayer ?: return
            if (isPrepared && mp.isPlaying) {
                mp.pause()
            }
        } catch (_: IllegalStateException) {
            // Ignore transient state errors during teardown
        }
    }

    fun resumeIfReady() {
        try {
            val mp = mediaPlayer ?: return
            if (isPrepared && !mp.isPlaying) {
                mp.setVolume(0f, 0f)
                mp.start()
            }
        } catch (_: IllegalStateException) {
            // Ignore transient state errors
        }
    }

    fun release() {
        isPrepared = false
        try {
            mediaPlayer?.let { mp ->
                try {
                    if (mp.isPlaying) mp.stop()
                } catch (_: Exception) {
                }
                mp.reset()
                mp.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
        try {
            surface?.release()
        } catch (_: Exception) {
        } finally {
            surface = null
        }
    }
}

/**
 * Full branded cinematic solar video showcase hero with dark/forest-green scrim
 * and exact BIPSA SOLAR official identity overlay.
 */
@Composable
fun BipsaLoginPromoVideoHero(
    appBadgeLabel: String,
    height: Dp = 296.dp,
    modifier: Modifier = Modifier
) {
    val ext = BipsaTheme.extended

    Card(
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        border = BorderStroke(1.2.dp, ext.solarYellow.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .testTag("login_promo_video_hero")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Looping Muted Promotional Video with Static Fallback
            BipsaPromoVideoBackground(
                videoRawRes = R.raw.bipsa_solar_promo,
                modifier = Modifier.fillMaxSize()
            )

            // 2. Subtle Dark/Forest-Green Gradient Scrim for Crisp Text Contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xFF073B35).copy(alpha = 0.42f),
                                0.38f to Color(0xFF073B35).copy(alpha = 0.28f),
                                0.72f to Color(0xFF073B35).copy(alpha = 0.78f),
                                1.0f to Color(0xFF052925).copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            // 3. Top App Badge Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFF073B35).copy(alpha = 0.78f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, ext.solarYellow.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(ext.solarYellow)
                        )
                        Text(
                            text = appBadgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    color = ext.solarGreen.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WbSunny,
                            contentDescription = null,
                            tint = ext.solarYellow,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "SOLAR & AGRI",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 4. Official BIPSA SOLAR Branding Overlay (Exact Verbatim Identity)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bipsa_icon_fg_clean),
                    contentDescription = stringResource(R.string.cd_brand_logo),
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.dp, ext.solarYellow, RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Text(
                    text = "BIPSA SOLAR",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "AGREE SOLUTION & SERVICE",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFDDF5E8),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = BrandIdentity.REGISTERED_BUSINESS_NAME,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.92f),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = BrandIdentity.OFFICIAL_TAGLINE,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.solarYellow,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Surface(
                    color = Color.Black.copy(alpha = 0.38f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, ext.solarGreen.copy(alpha = 0.7f)),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = ext.solarYellow,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "REGD NO: ${BrandIdentity.REGISTRATION_NUMBER}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
