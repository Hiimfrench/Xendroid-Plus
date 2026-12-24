package xendroid.compose.ui.x360

import android.graphics.ImageDecoder
import android.graphics.SurfaceTexture
import android.graphics.drawable.AnimatedImageDrawable
import android.media.MediaPlayer
import android.os.Build
import android.view.Surface
import android.view.TextureView
import android.widget.ImageView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val VIDEO_EXTS = setOf("mp4", "webm", "mkv", "3gp", "mov", "m4v")
private val ANIMATED_IMG_EXTS = setOf("gif", "webp")

/**
 * Remplacement complet de X360Background :
 * 1. Si `background.mp4` / `.webm` / `.mkv` existe -> lecture vidéo fluide en boucle muette (TextureView + MediaPlayer, pause auto en arrière-plan).
 * 2. Si `background.gif` / `.webp` existe -> décodage animé natif Android (`ImageDecoder` + `AnimatedImageDrawable` API 28+).
 * 3. Sinon (ou si `liveBackdropEnabled` est activé sans média personnalisé) -> rendu temps réel 60–144 FPS en Compose Canvas
 *    adapté au thème actif (Crimson Chrome, Jungle Sauvage ou Classic).
 */
@Composable
fun X360AnimatedBackdrop(
    modifier: Modifier = Modifier,
    activeChannelIndex: Int = 0,
) {
    val context = LocalContext.current
    val rev = X360Custom.revision
    LaunchedEffect(rev) {
        X360ThemeEngine.reload(context)
    }
    X360ThemeEngine.ensureLoaded(context)

    val bgFile = remember(rev) { X360Custom.background(context) }
    val dimPercent = remember(rev) { X360Custom.backgroundDim(context) }
    val ext = bgFile?.extension?.lowercase().orEmpty()
    val palette = X360ThemeEngine.current

    Box(modifier = modifier.fillMaxSize().background(palette.bgBottom)) {
        when {
            bgFile != null && ext in VIDEO_EXTS -> {
                AnimatedVideoBackground(
                    file = bgFile,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            bgFile != null && ext in ANIMATED_IMG_EXTS -> {
                AnimatedDrawableBackground(
                    file = bgFile,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            bgFile != null -> {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(bgFile)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            X360ThemeEngine.liveBackdropEnabled -> {
                LiveProceduralBackdrop(
                    preset = X360ThemeEngine.preset,
                    palette = palette,
                    channelIndex = activeChannelIndex,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            else -> {
                StaticGradientBackdrop(palette = palette, modifier = Modifier.fillMaxSize())
            }
        }

        // Assombrissement configurable (Background dimming) uniquement lorsqu'un média externe est actif
        if (bgFile != null && dimPercent > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = (dimPercent / 100f).coerceIn(0f, 0.85f)))
            )
        }
    }
}

@Composable
fun AnimatedVideoBackground(
    file: File,
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val playerHolder = remember(file.absolutePath, file.lastModified()) { arrayOfNulls<MediaPlayer>(1) }

    DisposableEffect(lifecycleOwner, file.absolutePath) {
        val observer = LifecycleEventObserver { _, event ->
            val mp = playerHolder[0] ?: return@LifecycleEventObserver
            runCatching {
                when (event) {
                    Lifecycle.Event.ON_PAUSE -> if (mp.isPlaying) mp.pause()
                    Lifecycle.Event.ON_RESUME -> if (!mp.isPlaying) mp.start()
                    else -> Unit
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { playerHolder[0]?.release() }
            playerHolder[0] = null
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextureView(ctx).apply {
                isOpaque = true
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                        runCatching {
                            playerHolder[0]?.release()
                            val mp = MediaPlayer().apply {
                                setSurface(Surface(st))
                                setDataSource(file.absolutePath)
                                isLooping = true
                                setVolume(0f, 0f)
                                setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
                                setOnPreparedListener { start() }
                                prepareAsync()
                            }
                            playerHolder[0] = mp
                        }
                    }
                    override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) = Unit
                    override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                    override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                        runCatching { playerHolder[0]?.release() }
                        playerHolder[0] = null
                        return true
                    }
                }
            }
        }
    )
}

@Composable
private fun AnimatedDrawableBackground(file: File, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val lifecycleOwner = LocalLifecycleOwner.current
        val animHolder = remember(file.absolutePath, file.lastModified()) { arrayOfNulls<AnimatedImageDrawable>(1) }

        DisposableEffect(lifecycleOwner, file.absolutePath) {
            val observer = LifecycleEventObserver { _, event ->
                val anim = animHolder[0] ?: return@LifecycleEventObserver
                runCatching {
                    when (event) {
                        Lifecycle.Event.ON_PAUSE -> if (anim.isRunning) anim.stop()
                        Lifecycle.Event.ON_RESUME -> if (!anim.isRunning) anim.start()
                        else -> Unit
                    }
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                runCatching { animHolder[0]?.stop() }
                animHolder[0] = null
            }
        }

        AndroidView(
            modifier = modifier,
            factory = { ctx ->
                ImageView(ctx).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    tag = file.lastModified()
                    runCatching {
                        val source = ImageDecoder.createSource(file)
                        val drawable = ImageDecoder.decodeDrawable(source)
                        setImageDrawable(drawable)
                        if (drawable is AnimatedImageDrawable) {
                            animHolder[0] = drawable
                            drawable.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
                            drawable.start()
                        }
                    }
                }
            },
            update = { view ->
                if (view.tag != file.lastModified()) {
                    view.tag = file.lastModified()
                    runCatching {
                        animHolder[0]?.stop()
                        animHolder[0] = null
                        val source = ImageDecoder.createSource(file)
                        val drawable = ImageDecoder.decodeDrawable(source)
                        view.setImageDrawable(drawable)
                        if (drawable is AnimatedImageDrawable) {
                            animHolder[0] = drawable
                            drawable.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
                            drawable.start()
                        }
                    }
                }
            }
        )
    } else {
        AsyncImage(
            model = ImageRequest.Builder(context).data(file).crossfade(false).build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    }
}

@Composable
private fun StaticGradientBackdrop(palette: X360Palette, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(listOf(palette.bgTop, palette.bgMid, palette.bgBottom))
        )
    )
}

/**
 * Fond animé temps réel 60–144 FPS sans aucune vidéo requise.
 * Réagit en douceur au canal actif et tourne avec un coût GPU minimal.
 */
@Composable
fun LiveProceduralBackdrop(
    preset: X360ThemePreset,
    palette: X360Palette,
    channelIndex: Int,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "x360_live_bg")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )

    Canvas(modifier = modifier) {
        when (preset) {
            X360ThemePreset.CRIMSON_CHROME -> drawCrimsonChromeLive(palette, phase, channelIndex)
            X360ThemePreset.WILD_JUNGLE -> drawWildJungleLive(palette, phase, channelIndex)
            X360ThemePreset.CLASSIC -> drawClassicLive(palette, phase, channelIndex)
        }
    }
}

private fun DrawScope.drawCrimsonChromeLive(palette: X360Palette, phase: Float, ch: Int) {
    val w = size.width
    val h = size.height
    val chShift = (ch % 6) * 0.04f

    // 1. Fond titane sombre
    drawRect(Brush.verticalGradient(listOf(palette.bgTop, palette.bgMid, palette.bgBottom)))

    // 2. Auras cramoisies mouvantes
    val cx1 = w * (0.18f + chShift + 0.08f * cos(phase))
    val cy1 = h * (0.52f + 0.07f * sin(phase))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.green.copy(alpha = 0.42f), Color.Transparent),
            center = Offset(cx1, cy1),
            radius = w * 0.48f,
        ),
        radius = w * 0.48f,
        center = Offset(cx1, cy1),
    )

    val cx2 = w * (0.84f - chShift * 0.6f + 0.06f * sin(phase))
    val cy2 = h * (0.26f + 0.06f * cos(phase))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.focusGlow.copy(alpha = 0.26f), Color.Transparent),
            center = Offset(cx2, cy2),
            radius = w * 0.42f,
        ),
        radius = w * 0.42f,
        center = Offset(cx2, cy2),
    )

    // 3. Ondes liquides cramoisi + filet chrome
    val horizonY = h * 0.76f
    val pathRed = Path()
    val pathChrome = Path()
    val steps = 40
    for (i in 0..steps) {
        val fx = i / steps.toFloat()
        val px = fx * w
        val wy = h * (0.69f - 0.09f * sin(fx * PI.toFloat() * 1.4f + phase) - 0.025f * cos(fx * PI.toFloat() * 2.8f - phase))
        if (i == 0) {
            pathRed.moveTo(px, wy)
            pathChrome.moveTo(px, wy - 7f)
        } else {
            pathRed.lineTo(px, wy)
            pathChrome.lineTo(px, wy - 7f)
        }
    }
    drawPath(pathRed, color = palette.green.copy(alpha = 0.55f), style = Stroke(width = 24f, cap = StrokeCap.Round))
    drawPath(pathRed, color = palette.focusGlow.copy(alpha = 0.85f), style = Stroke(width = 8f, cap = StrokeCap.Round))
    drawPath(pathChrome, color = palette.focusShimmer.copy(alpha = 0.78f), style = Stroke(width = 3.5f, cap = StrokeCap.Round))

    // 4. Sol titane poli + ligne d'horizon
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(palette.floorTop, palette.floorMid, palette.floorBottom.copy(alpha = 0.55f)),
            startY = horizonY,
            endY = h,
        ),
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY),
    )
    drawLine(palette.focusShimmer.copy(alpha = 0.85f), Offset(0f, horizonY), Offset(w, horizonY), strokeWidth = 2.5f)
    drawLine(palette.green.copy(alpha = 0.90f), Offset(0f, horizonY + 3f), Offset(w, horizonY + 3f), strokeWidth = 2.5f)

    // 5. Braises & reflets métalliques flottants
    for (k in 0 until 24) {
        val seed = k * 1.6180339f
        val px = ((seed * 0.37f + 0.02f * sin(phase + seed)) % 1f) * w
        val py = (1f - ((seed * 0.29f + phase / (2f * PI.toFloat())) % 1f)) * h
        val a = (0.3f + 0.5f * (0.5f + 0.5f * sin(phase * 2f + seed))).coerceIn(0f, 1f)
        val col = if (k % 2 == 0) palette.focusGlow else palette.focusShimmer
        drawCircle(col.copy(alpha = a), radius = 2.5f + (k % 3) * 1.4f, center = Offset(px, py))
    }
}

private fun DrawScope.drawWildJungleLive(palette: X360Palette, phase: Float, ch: Int) {
    val w = size.width
    val h = size.height

    // 1. Ciel canopée émeraude
    drawRect(Brush.verticalGradient(listOf(palette.bgTop, palette.bgMid, palette.bgBottom)))

    // 2. Rayons solaires dorés oscillants
    val rayCenters = floatArrayOf(0.32f, 0.48f, 0.64f)
    for ((idx, baseCx) in rayCenters.withIndex()) {
        val sway = 0.03f * sin(phase + idx * 1.8f)
        val topX = w * (baseCx + sway)
        val botX = w * (baseCx - 0.22f + sway)
        val rw = w * (0.06f + idx * 0.015f)
        val rayPath = Path().apply {
            moveTo(topX - rw * 0.5f, 0f)
            lineTo(topX + rw * 0.5f, 0f)
            lineTo(botX + rw * 1.3f, h)
            lineTo(botX - rw * 1.3f, h)
            close()
        }
        val intensity = 0.14f + 0.08f * sin(phase + idx * 2.1f)
        drawPath(
            path = rayPath,
            brush = Brush.verticalGradient(
                listOf(palette.focusGlow.copy(alpha = intensity), Color.Transparent)
            ),
        )
    }

    // 3. Brume bioluminescente au niveau de l'horizon
    val mistX = w * (0.5f + 0.14f * cos(phase + ch * 0.5f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.green.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(mistX, h * 0.68f),
            radius = w * 0.55f,
        ),
        radius = w * 0.55f,
        center = Offset(mistX, h * 0.68f),
    )

    // 4. Sol moussu + filet ambre gravé
    val horizonY = h * 0.77f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(palette.floorTop, palette.floorMid),
            startY = horizonY,
            endY = h,
        ),
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY),
    )
    drawLine(palette.focusGlow.copy(alpha = 0.55f), Offset(0f, horizonY), Offset(w, horizonY), strokeWidth = 2f)

    // 5. Lucioles dorées & émeraude sur orbites fluides
    for (k in 0 until 28) {
        val s = k * 2.39996f
        val bx = ((k * 0.173f) % 0.88f) + 0.06f
        val by = ((k * 0.271f) % 0.78f) + 0.08f
        val px = (bx + 0.035f * sin(phase + s)) * w
        val py = (by + 0.030f * cos(phase * 2f + s)) * h
        val glow = (0.35f + 0.65f * (0.5f + 0.5f * sin(phase * 2f + s * 1.3f))).coerceIn(0f, 1f)
        val col = if (k % 3 != 0) palette.focusGlow else palette.focusShimmer
        drawCircle(col.copy(alpha = glow * 0.30f), radius = 10f + (k % 3) * 3f, center = Offset(px, py))
        drawCircle(col.copy(alpha = glow), radius = 3f + (k % 2) * 1.5f, center = Offset(px, py))
    }
}

private fun DrawScope.drawClassicLive(palette: X360Palette, phase: Float, ch: Int) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(palette.bgTop, palette.bgMid, palette.bgBottom)))
    val cx = w * (0.5f + 0.12f * sin(phase + ch * 0.4f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.green.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(cx, h * 0.42f),
            radius = w * 0.52f,
        ),
        radius = w * 0.52f,
        center = Offset(cx, h * 0.42f),
    )
    val horizonY = h * 0.76f
    drawRect(
        brush = Brush.verticalGradient(listOf(palette.floorTop, palette.floorMid, palette.floorBottom), horizonY, h),
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY),
    )
}

/**
 * Effet de halo animé + reflet balayant sur la tuile actuellement sélectionnée dans X360FocusBox.
 */
fun Modifier.x360FocusGlow(focused: Boolean): Modifier = composed {
    if (!focused || !X360ThemeEngine.focusGlowEnabled) return@composed this
    val palette = X360ThemeEngine.current
    val tr = rememberInfiniteTransition(label = "x360_focus_glow")
    val pulse by tr.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulse",
    )
    val sweep by tr.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep",
    )

    drawWithContent {
        drawContent()
        val glowCol = palette.focusGlow
        // Halo externe pulsant
        drawRoundRect(
            color = glowCol.copy(alpha = 0.28f * pulse),
            topLeft = Offset(-6f, -6f),
            size = Size(size.width + 12f, size.height + 12f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 8f),
        )
        // Bordure lumineuse nette avec balayage spéculaire
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    palette.green,
                    palette.focusShimmer.copy(alpha = 0.95f),
                    palette.green,
                ),
                start = Offset(size.width * (sweep - 0.25f), 0f),
                end = Offset(size.width * (sweep + 0.25f), size.height),
            ),
            style = Stroke(width = 3.5f),
        )
    }
}
