package xendroid.compose.ui.x360

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Xbox 360 Blades Dashboard — recrée le style iconique de l'interface Xbox 360 originale.
 *
 * Features :
 * - Onglets verticaux latéraux (games, marketplace, xbox live, media, hardware, system)
 * - Couleurs par section (vert, bleu, orange)
 * - Layout en lame avec glissement horizontal
 * - Logo Xbox 360 en haut à droite
 */

/** Sections du dashboard Blades avec leurs couleurs. */
enum class BladesSection(
    val id: String,
    val label: String,
    val color: Color,
    val accentColor: Color,
) {
    GAMES("games", "Games", Color(0xFF4C9A2A), Color(0xFF6FC33A)),
    MARKETPLACE("marketplace", "Marketplace", Color(0xFF2E7BB8), Color(0xFF4A9FDD)),
    XBOX_LIVE("xboxlive", "Xbox Live", Color(0xFFE8891A), Color(0xFFF5A623)),
    MEDIA("media", "Media", Color(0xFF8B4A9E), Color(0xFFA55FBC)),
    HARDWARE("hardware", "Hardware", Color(0xFF5A6B7A), Color(0xFF7A8B9A)),
    SYSTEM("system", "System", Color(0xFF6B5A4A), Color(0xFF8B7A6A)),
}

/** Item d'une liste dans le dashboard Blades. */
data class BladesItem(
    val title: String,
    val subtitle: String? = null,
    val icon: String? = null,
)

@Composable
fun BladesDashboard(
    sections: List<BladesSection> = BladesSection.entries,
    items: List<BladesItem> = emptyList(),
    modifier: Modifier = Modifier,
    onSectionSelected: (BladesSection) -> Unit = {},
    onItemSelected: (BladesItem) -> Unit = {},
) {
    var selectedSection by remember { mutableStateOf(BladesSection.GAMES) }
    var selectedIndex by remember { mutableStateOf(0) }

    Row(modifier = modifier.fillMaxSize()) {
        // Barre latérale gauche avec onglets verticaux
        BladesSidebar(
            sections = sections,
            selectedSection = selectedSection,
            onSectionSelected = { section ->
                selectedSection = section
                selectedIndex = 0
                onSectionSelected(section)
            },
            modifier = Modifier.weight(0.15f),
        )

        // Contenu principal
        BladesContent(
            section = selectedSection,
            items = items,
            selectedIndex = selectedIndex,
            onItemSelected = { index, item ->
                selectedIndex = index
                onItemSelected(item)
            },
            modifier = Modifier.weight(0.7f),
        )

        // Barre latérale droite (mirror du gauche pour le style Blades)
        BladesSidebar(
            sections = sections.reversed(),
            selectedSection = selectedSection,
            onSectionSelected = { section ->
                selectedSection = section
                selectedIndex = 0
                onSectionSelected(section)
            },
            modifier = Modifier.weight(0.15f),
        )
    }
}

@Composable
private fun BladesSidebar(
    sections: List<BladesSection>,
    selectedSection: BladesSection,
    onSectionSelected: (BladesSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1A1A),
                        Color(0xFF2A2A2A),
                        Color(0xFF1A1A1A),
                    )
                )
            )
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        sections.forEach { section ->
            BladesTab(
                section = section,
                isSelected = section == selectedSection,
                onClick = { onSectionSelected(section) },
            )
        }
    }
}

@Composable
private fun BladesTab(
    section: BladesSection,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1.0f,
        animationSpec = tween(200),
        label = "tabScale",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(horizontal = 4.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(
                if (isSelected) section.color else Color(0xFF3A3A3A)
            )
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = section.label.uppercase(),
            color = if (isSelected) Color.White else Color(0xFFAAAAAA),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun BladesContent(
    section: BladesSection,
    items: List<BladesItem>,
    selectedIndex: Int,
    onItemSelected: (Int, BladesItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 8.dp, vertical = 16.dp),
    ) {
        // Header avec logo Xbox 360
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = section.label,
                color = section.color,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "XBOX 360",
                color = Color(0xFF6FC33A),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Liste des items
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(items) { item ->
                BladesListItem(
                    item = item,
                    isSelected = items.indexOf(item) == selectedIndex,
                    accentColor = section.accentColor,
                    onClick = { onItemSelected(items.indexOf(item), item) },
                )
            }
        }

        // Barre de navigation en bas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "B  Back",
                color = Color(0xFF888888),
                fontSize = 12.sp,
            )
            Text(
                text = "A  Select",
                color = section.accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun BladesListItem(
    item: BladesItem,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(
                if (isSelected) accentColor.copy(alpha = 0.3f) else Color(0xFF2A2A2A)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
    ) {
        Column {
            Text(
                text = item.title,
                color = if (isSelected) Color.White else Color(0xFFCCCCCC),
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            )
            item.subtitle?.let { subtitle ->
                Text(
                    text = subtitle,
                    color = Color(0xFF888888),
                    fontSize = 11.sp,
                )
            }
        }
    }
}

/** Données d'exemple pour tester le dashboard Blades. */
fun sampleBladesItems(): List<BladesItem> = listOf(
    BladesItem("Kameo: Elements of Power", "Action-adventure"),
    BladesItem("Project Gotham Racing 3", "Racing"),
    BladesItem("Call of Duty 2", "Shooter"),
    BladesItem("Peter Jackson's King Kong", "Action-adventure"),
    BladesItem("Need for Speed: Most Wanted", "Racing"),
    BladesItem("Guitar Hero", "Music"),
)
