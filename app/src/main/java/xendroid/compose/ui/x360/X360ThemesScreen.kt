package xendroid.compose.ui.x360

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xendroid.compose.ui.design.XdCard
import xendroid.compose.ui.design.XdIcons

/**
 * Screen de gestion des thèmes X360.
 * Affiche les presets extensions et les options.
 * N'utilise que des composants Compose standard et XdCard.
 */
@Composable
fun X360ThemesScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var selectedExtraPreset by remember { mutableStateOf<X360ExtraPreset?>(null) }
    var transitionEnabled by remember { mutableStateOf(true) }
    var particlesEnabled by remember { mutableStateOf(true) }

    // Charger l'état initial
    remember(context) {
        X360ThemeExtensions.ensureLoaded(context)
        selectedExtraPreset = X360ThemeExtensions.extraPreset
        transitionEnabled = X360ThemeExtensions.transitionEnabled
        particlesEnabled = X360ThemeExtensions.particlesEnabled
    }

    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Thèmes X360",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }

        // Presets extensions
        item {
            XdCard(title = "Presets extensions", icon = XdIcons.monitor) {
                X360ExtraPreset.entries.forEach { preset ->
                    val palette = X360ExtraPalettes.forPreset(preset)
                    ThemePresetRow(
                        title = preset.title,
                        subtitle = preset.subtitle,
                        color = palette.accent,
                        isSelected = selectedExtraPreset == preset,
                        onClick = {
                            selectedExtraPreset = preset
                            X360ThemeExtensions.setExtraPreset(context, preset)
                        },
                    )
                }
                // Option "Aucun"
                ThemePresetRow(
                    title = "Aucun",
                    subtitle = "Désactiver les presets extensions",
                    color = Color(0xFF555555),
                    isSelected = selectedExtraPreset == null,
                    onClick = {
                        selectedExtraPreset = null
                        X360ThemeExtensions.setExtraPreset(context, null)
                    },
                )
            }
        }

        // Options
        item {
            XdCard(title = "Options", icon = XdIcons.sliders) {
                OptionRow(
                    title = "Transitions fluides",
                    subtitle = "Fondu entre les changements de thème",
                    checked = transitionEnabled,
                    onCheckedChange = {
                        transitionEnabled = it
                        X360ThemeExtensions.setTransitionEnabled(context, it)
                    },
                )
                OptionRow(
                    title = "Particules",
                    subtitle = "Effets de particules adaptatifs",
                    checked = particlesEnabled,
                    onCheckedChange = {
                        particlesEnabled = it
                        X360ThemeExtensions.setParticlesEnabled(context, it)
                    },
                )
            }
        }

        // Preset VERTIGO
        item {
            XdCard(title = "Presets spéciaux", icon = XdIcons.star) {
                ThemePresetRow(
                    title = VertigoTheme.THEME_TITLE,
                    subtitle = VertigoTheme.THEME_SUBTITLE,
                    color = VertigoTheme.Palette.green,
                    isSelected = false,
                    onClick = { VertigoTheme.apply(context) },
                )
            }
        }

        // Blades Dashboard
        item {
            XdCard(title = "Dashboard Blades", icon = XdIcons.monitor) {
                Text(
                    text = "Interface Xbox 360 Blades avec onglets verticaux",
                    color = Color(0xFFAAAAAA),
                    fontSize = 12.sp,
                )
                androidx.compose.material3.Button(
                    onClick = {
                        val navController = androidx.navigation.compose.LocalNavController.current
                        navController.navigate("blades")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Ouvrir Blades Dashboard")
                }
            }
        }
    }
}

@Composable
private fun ThemePresetRow(
    title: String,
    subtitle: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) color.copy(alpha = 0.2f) else Color(0xFF2A2A2A))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .height(24.dp)
                .width(4.dp)
                .background(color),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                color = if (isSelected) color else Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subtitle,
                color = Color(0xFFAAAAAA),
                fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun OptionRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subtitle,
                color = Color(0xFFAAAAAA),
                fontSize = 11.sp,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
