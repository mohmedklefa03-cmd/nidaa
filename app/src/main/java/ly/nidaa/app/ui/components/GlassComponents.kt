package ly.nidaa.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ly.nidaa.app.domain.model.DayPeriod
import ly.nidaa.app.ui.theme.NidaaIcons
import ly.nidaa.app.ui.theme.NidaaTheme

@Composable
fun AmbientSkyBackdrop(
    period: DayPeriod,
    modifier: Modifier = Modifier
) {
    val colors = NidaaTheme.colors
    val glowColor = colors.ambientGlow(period)
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = colors.background)
        // Soft dynamic sky glow from top center
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = if (colors.isDark) 0.55f else 0.72f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.08f),
                radius = size.width * 0.92f
            )
        )
        // Secondary subtle luminous teal whisper on upper end
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(colors.teal.copy(alpha = if (colors.isDark) 0.09f else 0.06f), Color.Transparent),
                center = Offset(size.width * 0.14f, size.height * 0.24f),
                radius = size.width * 0.7f
            )
        )
    }
}

@Composable
fun ObsidianGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    borderColor: Color? = null,
    backgroundColor: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = NidaaTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = backgroundColor ?: c.surface,
        border = BorderStroke(1.dp, borderColor ?: c.surfaceBorder)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

enum class NidaaTab(val titleAr: String, val icon: ImageVector) {
    PRAYERS("المواقيت", NidaaIcons.PrayerTab),
    ADHKAR("الأذكار", NidaaIcons.AdhkarTab),
    QIBLA("القبلة", NidaaIcons.QiblaTab),
    SETTINGS("الإعدادات", NidaaIcons.SettingsTab)
}

@Composable
fun FloatingGlassPillNavBar(
    selectedTab: NidaaTab,
    onTabSelected: (NidaaTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = NidaaTheme.colors
    val shape = RoundedCornerShape(32.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(c.pillBackground)
                .border(1.dp, c.surfaceBorder, shape)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NidaaTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val bg = if (isSelected) c.goldContainer else Color.Transparent
                val fg = if (isSelected) c.goldText else c.textMuted
                val border = if (isSelected) c.gold.copy(alpha = 0.35f) else Color.Transparent

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(bg)
                        .border(1.dp, border, RoundedCornerShape(24.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onTabSelected(tab) }
                        )
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.titleAr,
                        tint = fg,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = tab.titleAr,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun AdhanPlayingBanner(
    titleAr: String,
    subtitleAr: String,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = NidaaTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.goldContainer)
            .border(1.dp, c.gold, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(c.gold.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = NidaaIcons.CrescentWave,
                contentDescription = null,
                tint = c.goldText,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titleAr,
                style = MaterialTheme.typography.titleMedium,
                color = c.goldText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitleAr,
                style = MaterialTheme.typography.bodyMedium,
                color = c.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(c.gold)
                .clickable(onClick = onStop)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = NidaaIcons.Stop,
                contentDescription = null,
                tint = c.onGold,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "كتم",
                style = MaterialTheme.typography.labelLarge,
                color = c.onGold
            )
        }
    }
}
