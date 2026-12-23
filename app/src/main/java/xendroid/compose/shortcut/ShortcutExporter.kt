package xendroid.compose.shortcut

import android.content.Context
import android.net.Uri
import android.util.Log
import xendroid.compose.core.FrontendLaunch
import xendroid.compose.data.Game
import java.io.OutputStream

/**
 * Exporte un jeu de la bibliothèque vers un fichier `.xendroid` pour les frontends tiers.
 *
 * Self-contained : n.modifie aucun fichier existant. Utilise les helpers déjà présents
 * dans [FrontendLaunch] pour le formatage et le nommage.
 */
object ShortcutExporter {
    private const val TAG = "ShortcutExporter"

    data class ExportResult(
        val success: Boolean,
        val errorMessage: String? = null,
    )

    /**
     * Écrit le contenu `.xendroid` du jeu [game] vers l'URI de destination [destinationUri].
     *
     * @param context Contexte Android pour accéder au ContentResolver.
     * @param game Jeu à exporter.
     * @param destinationUri URI de destination fournie par le system file picker.
     * @return [ExportResult] indiquant le succès ou l'erreur.
     */
    fun export(
        context: Context,
        game: Game,
        destinationUri: Uri,
    ): ExportResult {
        return runCatching {
            val content = FrontendLaunch.formatShortcut(
                path = game.launchUri,
                titleId = game.titleId,
                name = game.name,
            )
            val bytes = content.toByteArray(Charsets.UTF_8)

            val resolver = context.contentResolver
            val stream: OutputStream = resolver.openOutputStream(destinationUri, "wt")
                ?: resolver.openOutputStream(destinationUri)
                ?: throw IllegalStateException("Cannot open output stream for $destinationUri")

            stream.use { out ->
                out.write(bytes)
                out.flush()
            }
            ExportResult(success = true)
        }.getOrElse { error ->
            Log.w(TAG, "Failed to export shortcut for ${game.name}", error)
            ExportResult(
                success = false,
                errorMessage = error.message ?: error.javaClass.simpleName,
            )
        }
    }

    /**
     * Suggère un nom de fichier `.xendroid` pour le jeu [game].
     * À passer au system file picker via `Intent.EXTRA_TITLE`.
     */
    fun suggestFileName(game: Game): String =
        FrontendLaunch.suggestShortcutFileName(game.name, fallback = "game")
}
