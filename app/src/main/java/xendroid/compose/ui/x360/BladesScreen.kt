package xendroid.compose.ui.x360

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Écran qui affiche le dashboard Xbox 360 Blades.
 * Appele le composant BladesDashboard créé précédemment.
 */
@Composable
fun BladesScreen(modifier: Modifier = Modifier) {
    BladesDashboard(
        modifier = modifier,
        items = sampleBladesItems(),
    )
}
