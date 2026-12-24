package xendroid.compose.ui.x360

import android.content.Context
import android.graphics.Color as AndroidColor
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import org.json.JSONObject
import java.io.File

/**
 * Moteur de thèmes dynamiques pour le mode Xbox 360 Experience de Xendroid+.
 * - Sauvegarde dans SharedPreferences("ui_look") avec clés `x360_*`
 *   -> automatiquement inclus dans les exports/imports .zip de X360Custom !
 * - Supporte 3 presets intégrés + override externe via `x360-custom/theme_colors.json`.
 */
enum class X360ThemePreset(
    val id: String,
    val title: String,
    val subtitle: String,
) {
    CLASSIC("classic", "Xbox 360 Classic", "Metro 2012 vert & gris d'origine"),
    CRIMSON_CHROME("crimson_chrome", "Rouge & Argent", "Crimson Chrome sombre + reflets métal"),
    WILD_JUNGLE("wild_jungle", "Jungle Sauvage", "Canopée émeraude sombre + rayons dorés");

    companion object {
        fun fromId(raw: String?): X360ThemePreset =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: CLASSIC
    }
}

data class X360Palette(
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val green: Color,
    val greenDeep: Color,
    val channel: Color,
    val channelIdle: Color,
    val text: Color,
    val textSoft: Color,
    val ink: Color,
    val inkSoft: Color,
    val frame: Color,
    val panel: Color,
    val gameBase: Color,
    val tileLight: Color,
    val tileLightCap: Color,
    val floorTop: Color,
    val floorMid: Color,
    val floorBottom: Color,
    val focusGlow: Color,
    val focusShimmer: Color,
)

object X360ThemeEngine {
    private const val PREFS_NAME = "ui_look"
    private const val KEY_PRESET = "x360_theme_preset"
    private const val KEY_LIVE_BACKDROP = "x360_live_backdrop"
    private const val KEY_FOCUS_GLOW = "x360_focus_glow"
    private const val EXTERNAL_JSON = "theme_colors.json"

    val ClassicPalette = X360Palette(
        bgTop = Color(0xFF3A3E3C),
        bgMid = Color(0xFF1E2120),
        bgBottom = Color(0xFF0B0C0C),
        green = Color(0xFF4C9A2A),
        greenDeep = Color(0xFF3A7D1F),
        channel = Color(0xFFFFFFFF),
        channelIdle = Color(0xFF7D8280),
        text = Color(0xFFF1F3F2),
        textSoft = Color(0xFFA3A8A6),
        ink = Color(0xFF2C2E2D),
        inkSoft = Color(0xFF6C706E),
        frame = Color(0xFFFFFFFF),
        panel = Color(0x24FFFFFF),
        gameBase = Color(0xFF262A28),
        tileLight = Color(0xFFEEF0EF),
        tileLightCap = Color(0xFF5C6160),
        floorTop = Color(0xFF2A2D2C),
        floorMid = Color(0xFF5E6361),
        floorBottom = Color(0xFFEDEFEE),
        focusGlow = Color(0xFF74D863),
        focusShimmer = Color(0xFFFFFFFF),
    )

    val CrimsonChromePalette = X360Palette(
        bgTop = Color(0xFF1A1E25),
        bgMid = Color(0xFF111419),
        bgBottom = Color(0xFF080A0D),
        green = Color(0xFFD01432),
        greenDeep = Color(0xFF940D22),
        channel = Color(0xFFFFFFFF),
        channelIdle = Color(0xFF8A94A4),
        text = Color(0xFFF2F5F9),
        textSoft = Color(0xFFB0BAC8),
        ink = Color(0xFFF0F4F8),
        inkSoft = Color(0xFFA0ACBC),
        frame = Color(0xFFFFFFFF),
        panel = Color(0x28FFFFFF),
        gameBase = Color(0xFF191D24),
        tileLight = Color(0xFF1F242D),
        tileLightCap = Color(0xFF2C3340),
        floorTop = Color(0xFF14181F),
        floorMid = Color(0xFF2A313D),
        floorBottom = Color(0xFF545E6E),
        focusGlow = Color(0xFFFF2A48),
        focusShimmer = Color(0xFFDCE4EE),
    )

    val WildJunglePalette = X360Palette(
        bgTop = Color(0xFF0E2618),
        bgMid = Color(0xFF081A10),
        bgBottom = Color(0xFF040D08),
        green = Color(0xFF22A854),
        greenDeep = Color(0xFF157539),
        channel = Color(0xFFFFFFFF),
        channelIdle = Color(0xFF6C927A),
        text = Color(0xFFEBF6EE),
        textSoft = Color(0xFF96BAA3),
        ink = Color(0xFFEBF6EE),
        inkSoft = Color(0xFF90B59E),
        frame = Color(0xFFFFFFFF),
        panel = Color(0x26FFFFFF),
        gameBase = Color(0xFF0D2317),
        tileLight = Color(0xFF12291C),
        tileLightCap = Color(0xFF1C3F2B),
        floorTop = Color(0xFF0A1D12),
        floorMid = Color(0xFF173B26),
        floorBottom = Color(0xFF2E6142),
        focusGlow = Color(0xFFF0BE32),
        focusShimmer = Color(0xFF4CE07A),
    )

    var preset by mutableStateOf(X360ThemePreset.CRIMSON_CHROME)
        private set

    var liveBackdropEnabled by mutableStateOf(true)
        private set

    var focusGlowEnabled by mutableStateOf(true)
        private set

    var current by mutableStateOf(CrimsonChromePalette)
        private set

    private var initialized = false

    fun ensureLoaded(context: Context) {
        if (!initialized) {
            reload(context)
            initialized = true
        }
    }

    fun reload(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val loadedPreset = X360ThemePreset.fromId(prefs.getString(KEY_PRESET, X360ThemePreset.CRIMSON_CHROME.id))
        preset = loadedPreset
        liveBackdropEnabled = prefs.getBoolean(KEY_LIVE_BACKDROP, true)
        focusGlowEnabled = prefs.getBoolean(KEY_FOCUS_GLOW, true)
        current = applyExternalJsonOverride(context, paletteFor(loadedPreset))
    }

    fun setPreset(context: Context, newPreset: X360ThemePreset) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_PRESET, newPreset.id).apply()
        preset = newPreset
        current = applyExternalJsonOverride(context, paletteFor(newPreset))
    }

    fun setLiveBackdrop(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_LIVE_BACKDROP, enabled).apply()
        liveBackdropEnabled = enabled
    }

    fun setFocusGlow(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_FOCUS_GLOW, enabled).apply()
        focusGlowEnabled = enabled
    }

    fun paletteFor(p: X360ThemePreset): X360Palette = when (p) {
        X360ThemePreset.CLASSIC -> ClassicPalette
        X360ThemePreset.CRIMSON_CHROME -> CrimsonChromePalette
        X360ThemePreset.WILD_JUNGLE -> WildJunglePalette
    }

    private fun applyExternalJsonOverride(context: Context, base: X360Palette): X360Palette {
        val customDir = File(context.filesDir, "x360-custom")
        val jsonFile = File(customDir, EXTERNAL_JSON)
        if (!jsonFile.isFile) return base
        return runCatching {
            val j = JSONObject(jsonFile.readText())
            // Applique l'override JSON uniquement s'il correspond au preset actif (ou sans champ preset)
            val filePreset = j.optString("preset", "").trim()
            if (filePreset.isNotEmpty() && !filePreset.equals(preset.id, ignoreCase = true)) {
                return base
            }
            base.copy(
                bgTop = j.optColor("bgTop", base.bgTop),
                bgMid = j.optColor("bgMid", base.bgMid),
                bgBottom = j.optColor("bgBottom", base.bgBottom),
                green = j.optColor("green", base.green),
                greenDeep = j.optColor("greenDeep", base.greenDeep),
                channel = j.optColor("channel", base.channel),
                channelIdle = j.optColor("channelIdle", base.channelIdle),
                text = j.optColor("text", base.text),
                textSoft = j.optColor("textSoft", base.textSoft),
                ink = j.optColor("ink", base.ink),
                inkSoft = j.optColor("inkSoft", base.inkSoft),
                frame = j.optColor("frame", base.frame),
                panel = j.optColor("panel", base.panel),
                gameBase = j.optColor("gameBase", base.gameBase),
                tileLight = j.optColor("tileLight", base.tileLight),
                tileLightCap = j.optColor("tileLightCap", base.tileLightCap),
                floorTop = j.optColor("floorTop", base.floorTop),
                floorMid = j.optColor("floorMid", base.floorMid),
                floorBottom = j.optColor("floorBottom", base.floorBottom),
                focusGlow = j.optColor("focusGlow", base.focusGlow),
                focusShimmer = j.optColor("focusShimmer", base.focusShimmer),
            )
        }.getOrDefault(base)
    }

    private fun JSONObject.optColor(key: String, fallback: Color): Color {
        val s = optString(key, "").trim()
        if (s.isEmpty()) return fallback
        return runCatching { Color(AndroidColor.parseColor(s)) }.getOrDefault(fallback)
    }
}
