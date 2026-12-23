package xendroid.compose.ui.x360

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * Extensions pour le système de thèmes X360.
 * Ajoute des presets supplémentaires, des transitions fluides et des effets adaptatifs.
 * Ne modifie pas le payload existant — pure extension.
 */

/** Presets supplémentaires au-delà de ceux du payload. */
enum class X360ExtraPreset(
    val id: String,
    val title: String,
    val subtitle: String,
) {
    OCEAN_BLUE("ocean_blue", "Ocean Blue", "Profondeurs océaniques bleues"),
    SUNSET_ORANGE("sunset_orange", "Sunset Orange", "Coucher de soleil incendié"),
    MATRIX_GREEN("matrix_green", "Matrix Green", "Code vert cascading"),
    CRIMSON_NIGHT("crimson_night", "Crimson Night", "Nuit écarlate profonde");

    companion object {
        fun fromId(raw: String?): X360ExtraPreset? =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) }
    }
}

/** Palette étendue avec des couleurs supplémentaires pour les effets. */
data class X360ExtraPalette(
    val accent: Color,
    val accentGlow: Color,
    val particleColor: Color,
    val shimmerColor: Color,
)

/** Presets supplémentaires avec leurs palettes. */
object X360ExtraPalettes {
    val OceanBlue = X360ExtraPalette(
        accent = Color(0xFF2196F3),
        accentGlow = Color(0xFF64B5F6),
        particleColor = Color(0xFF90CAF9),
        shimmerColor = Color(0xFFE3F2FD),
    )

    val SunsetOrange = X360ExtraPalette(
        accent = Color(0xFFFF5722),
        accentGlow = Color(0xFFFF8A65),
        particleColor = Color(0xFFFFAB91),
        shimmerColor = Color(0xFFFFCCBC),
    )

    val MatrixGreen = X360ExtraPalette(
        accent = Color(0xFF00FF41),
        accentGlow = Color(0xFF69F0AE),
        particleColor = Color(0xFFB9F6CA),
        shimmerColor = Color(0xFFE8F5E9),
    )

    val CrimsonNight = X360ExtraPalette(
        accent = Color(0xFFB71C1C),
        accentGlow = Color(0xFFE53935),
        particleColor = Color(0xFFEF5350),
        shimmerColor = Color(0xFFFFCDD2),
    )

    fun forPreset(preset: X360ExtraPreset): X360ExtraPalette = when (preset) {
        X360ExtraPreset.OCEAN_BLUE -> OceanBlue
        X360ExtraPreset.SUNSET_ORANGE -> SunsetOrange
        X360ExtraPreset.MATRIX_GREEN -> MatrixGreen
        X360ExtraPreset.CRIMSON_NIGHT -> CrimsonNight
    }
}

/**
 * Gestionnaire d'extensions de thèmes.
 * Gère les presets supplémentaires et les transitions.
 */
object X360ThemeExtensions {
    private const val PREFS_NAME = "ui_look"
    private const val KEY_EXTRA_PRESET = "x360_extra_preset"
    private const val KEY_TRANSITION_ENABLED = "x360_transition_enabled"
    private const val KEY_PARTICLES_ENABLED = "x360_particles_enabled"

    var extraPreset by mutableStateOf<X360ExtraPreset?>(null)
        private set

    var transitionEnabled by mutableStateOf(true)
        private set

    var particlesEnabled by mutableStateOf(true)
        private set

    var currentExtraPalette by mutableStateOf<X360ExtraPalette?>(null)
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
        val loadedExtra = X360ExtraPreset.fromId(prefs.getString(KEY_EXTRA_PRESET, null))
        extraPreset = loadedExtra
        transitionEnabled = prefs.getBoolean(KEY_TRANSITION_ENABLED, true)
        particlesEnabled = prefs.getBoolean(KEY_PARTICLES_ENABLED, true)
        currentExtraPalette = loadedExtra?.let { X360ExtraPalettes.forPreset(it) }
    }

    fun setExtraPreset(context: Context, preset: X360ExtraPreset?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (preset == null) {
            prefs.edit().remove(KEY_EXTRA_PRESET).apply()
            extraPreset = null
            currentExtraPalette = null
        } else {
            prefs.edit().putString(KEY_EXTRA_PRESET, preset.id).apply()
            extraPreset = preset
            currentExtraPalette = X360ExtraPalettes.forPreset(preset)
        }
    }

    fun setTransitionEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_TRANSITION_ENABLED, enabled).apply()
        transitionEnabled = enabled
    }

    fun setParticlesEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_PARTICLES_ENABLED, enabled).apply()
        particlesEnabled = enabled
    }

    /** Liste de tous les presets disponibles (base + extensions). */
    fun allPresets(): List<Pair<String, String>> = buildList {
        add("classic" to "Xbox 360 Classic")
        add("crimson_chrome" to "Crimson Chrome")
        add("wild_jungle" to "Wild Jungle")
        addAll(X360ExtraPreset.entries.map { it.id to it.title })
    }
}
