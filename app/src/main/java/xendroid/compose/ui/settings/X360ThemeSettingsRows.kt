package xendroid.compose.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xendroid.compose.ui.x360.X360ThemeEngine
import xendroid.compose.ui.x360.X360ThemePreset

/**
 * Bloc de paramètres à afficher dans l'onglet Apparence / Xbox 360 Experience :
 * - Choix instantané du thème (Classic / Rouge & Argent / Jungle Sauvage)
 * - Activation du fond animé temps réel (60–144 FPS)
 * - Activation du halo animé sur la tuile active
 */
@Composable
fun X360ThemeSettingsSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    X360ThemeEngine.ensureLoaded(context)

    val activePreset = X360ThemeEngine.preset
    val liveBg = X360ThemeEngine.liveBackdropEnabled
    val focusGlow = X360ThemeEngine.focusGlowEnabled

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Thème Xbox 360 Experience",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            X360ThemePreset.entries.forEach { preset ->
                val pal = X360ThemeEngine.paletteFor(preset)
                val selected = preset == activePreset
                val borderCol = if (selected) pal.focusGlow else Color.White.copy(alpha = 0.18f)

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(pal.bgTop)
                        .border(BorderStroke(if (selected) 2.dp else 1.dp, borderCol), RoundedCornerShape(8.dp))
                        .clickable { X360ThemeEngine.setPreset(context, preset) }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(pal.green)
                            .border(1.dp, pal.focusShimmer, CircleShape)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = preset.title,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = pal.text,
                            maxLines = 1,
                        )
                        Text(
                            text = if (selected) "Actif" else "Choisir",
                            fontSize = 11.sp,
                            color = pal.textSoft,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Fond animé temps réel (60–144 FPS)", fontSize = 14.sp, color = Color.White)
                Text(
                    "Animation native si aucun fond vidéo/image n'est importé",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.65f),
                )
            }
            Switch(
                checked = liveBg,
                onCheckedChange = { X360ThemeEngine.setLiveBackdrop(context, it) },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Halo & reflet animé sur la tuile active", fontSize = 14.sp, color = Color.White)
                Text(
                    "Pulsation et balayage lumineux sur la sélection manette",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.65f),
                )
            }
            Switch(
                checked = focusGlow,
                onCheckedChange = { X360ThemeEngine.setFocusGlow(context, it) },
            )
        }
    }
}
