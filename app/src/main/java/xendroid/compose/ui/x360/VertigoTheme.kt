package xendroid.compose.ui.x360

import androidx.compose.ui.graphics.Color

/**
 *Preset VERTIGO — Super-héros vert/argent avec références Xbox.
 * Inspiré de l'énergie Xbox 360 (vert #4C9A2A) avec une touche super-héros.
 *
 * Palette complète couvrant tous les éléments UI du mode Xbox 360 Experience :
 * backgrounds, channels, tiles, text, frames, floor, focus effects.
 */
object VertigoTheme {
    /** Palette complète VERTIGO avec toutes les couleurs UI. */
    val Palette = X360Palette(
        // Backgrounds — dégradé vert foncé vers noir
        bgTop = Color(0xFF1A2E1A),        // Vert forêt sombre
        bgMid = Color(0xFF0D1A0D),        // Vert très foncé
        bgBottom = Color(0xFF050A05),     // Quasi noir avec teinte verte

        // Couleurs principales — vert Xbox + argent
        green = Color(0xFF00FF41),        // Vert néon VERTIGO
        greenDeep = Color(0xFF008000),    // Vert Xbox classique profond
        channel = Color(0xFFFFFFFF),      // Blanc pur (canaux)
        channelIdle = Color(0xFFC0C0C0),  // Argent métallisé (canaux inactifs)

        // Texte
        text = Color(0xFFFFFFFF),         // Blanc pur
        textSoft = Color(0xFFE0E0E0),     // Blanc cassé
        ink = Color(0xFF1A1A1A),          // Noir graphite (texte sur fond clair)
        inkSoft = Color(0xFF4A4A4A),      // Gris foncé

        // Frames et panels
        frame = Color(0xFFC0C0C0),        // Argent métallisé
        panel = Color(0x33C0C0C0),        // Argent transparent

        // Game base (fond des jeux)
        gameBase = Color(0xFF0A140A),     // Vert très sombre

        // Tiles (tuiles de jeux)
        tileLight = Color(0xFF1A2E1A),    // Vert forêt
        tileLightCap = Color(0xFF2E4A2E), // Vert moyen

        // Floor (sol 3D)
        floorTop = Color(0xFF0D1A0D),     // Vert foncé
        floorMid = Color(0xFF1A2E1A),     // Vert forêt
        floorBottom = Color(0xFFC0C0C0),  // Argent métallisé (reflet)

        // Focus effects — vert électrique
        focusGlow = Color(0xFF69F0AE),    // Vert luminescent
        focusShimmer = Color(0xFFFFFFFF), // Blanc scintillant
    )

    /** Couleurs étendues pour les effets de particules et accents. */
    val ExtraPalette = X360ExtraPalette(
        accent = Color(0xFF00FF41),       // Vert néon principal
        accentGlow = Color(0xFF69F0AE),   // Glow vert
        particleColor = Color(0xFFB9F6CA), // Particules vert clair
        shimmerColor = Color(0xFFFFFFFF),  // Scintillement blanc
    )

    /** Métadonnées du preset. */
    val Info = X360ExtraPreset(
        id = "vertigo",
        title = "VERTIGO",
        subtitle = "Super-héros vert/argent · Énergie Xbox",
    )

    /**
     * Applique le thème VERTIGO au moteur de thèmes existant.
     * À appeler depuis l'UI pour activer ce preset.
     */
    fun apply(context: android.content.Context) {
        // Sauvegarde dans SharedPreferences pour que le thème persiste
        val prefs = context.getSharedPreferences("ui_look", android.content.Context.MODE_PRIVATE)
        prefs.edit()
            .putString("x360_theme_preset", "vertigo")
            .putString("x360_extra_preset", "vertigo")
            .apply()
    }

    /**
     * Génère un fichier JSON de override pour import manuel.
     * À placer dans filesDir/x360-custom/theme_colors.json
     */
    fun generateJsonOverride(): String = """
        {
          "preset": "vertigo",
          "bgTop": "#1A2E1A",
          "bgMid": "#0D1A0D",
          "bgBottom": "#050A05",
          "green": "#00FF41",
          "greenDeep": "#008000",
          "channel": "#FFFFFF",
          "channelIdle": "#C0C0C0",
          "text": "#FFFFFF",
          "textSoft": "#E0E0E0",
          "ink": "#1A1A1A",
          "inkSoft": "#4A4A4A",
          "frame": "#C0C0C0",
          "panel": "#33C0C0C0",
          "gameBase": "#0A140A",
          "tileLight": "#1A2E1A",
          "tileLightCap": "#2E4A2E",
          "floorTop": "#0D1A0D",
          "floorMid": "#1A2E1A",
          "floorBottom": "#C0C0C0",
          "focusGlow": "#69F0AE",
          "focusShimmer": "#FFFFFF"
        }
    """.trimIndent()
}
