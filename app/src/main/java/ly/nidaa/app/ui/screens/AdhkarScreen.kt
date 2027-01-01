package ly.nidaa.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ly.nidaa.app.domain.data.AdhkarCatalog
import ly.nidaa.app.domain.data.AdhkarCategory
import ly.nidaa.app.domain.data.DhikrItem
import ly.nidaa.app.ui.theme.NidaaIcons
import ly.nidaa.app.ui.theme.NidaaTheme
import ly.nidaa.app.ui.theme.TabularSmallStyle

@Composable
fun AdhkarScreen(
    selectedCategory: AdhkarCategory,
    progressMap: Map<String, Int>,
    onSelectCategory: (AdhkarCategory) -> Unit,
    onIncrement: (String, Int) -> Unit,
    onResetOne: (String) -> Unit,
    onResetCategory: (AdhkarCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = NidaaTheme.colors
    val haptics = LocalHapticFeedback.current
    val categoryItems = AdhkarCatalog.byCategory(selectedCategory)
    val completedCount = categoryItems.count { (progressMap[it.id] ?: 0) >= it.targetCount }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 106.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "الأذكار اليومية",
                        style = MaterialTheme.typography.headlineMedium,
                        color = c.textPrimary
                    )
                    Text(
                        text = "مكتمل $completedCount من ${categoryItems.size} • اضغط البطاقة للعدّ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary
                    )
                }
                if (completedCount > 0 || categoryItems.any { (progressMap[it.id] ?: 0) > 0 }) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.surface)
                            .border(1.dp, c.surfaceBorder, RoundedCornerShape(12.dp))
                            .clickable { onResetCategory(selectedCategory) }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = NidaaIcons.Reset,
                                contentDescription = "إعادة تعيين",
                                tint = c.textSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "إعادة",
                                style = MaterialTheme.typography.labelLarge,
                                color = c.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // Category pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdhkarCategory.entries.forEach { cat ->
                    val active = cat == selectedCategory
                    val catItems = AdhkarCatalog.byCategory(cat)
                    val done = catItems.count { (progressMap[it.id] ?: 0) >= it.targetCount }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) c.goldContainer else c.surface)
                            .border(
                                1.dp,
                                if (active) c.gold else c.surfaceBorder,
                                RoundedCornerShape(50)
                            )
                            .clickable { onSelectCategory(cat) }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = cat.titleAr,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) c.goldText else c.textPrimary
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "$done/${catItems.size}",
                            style = TabularSmallStyle,
                            color = if (active) c.tealText else c.textMuted
                        )
                    }
                }
            }
        }

        items(categoryItems, key = { it.id }) { item ->
            val current = progressMap[item.id] ?: 0
            DhikrCard(
                item = item,
                currentCount = current,
                onTap = {
                    if (current < item.targetCount) {
                        val willComplete = current + 1 >= item.targetCount
                        haptics.performHapticFeedback(
                            if (willComplete) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                        )
                        onIncrement(item.id, item.targetCount)
                    }
                },
                onReset = { onResetOne(item.id) }
            )
        }
    }
}

@Composable
private fun DhikrCard(
    item: DhikrItem,
    currentCount: Int,
    onTap: () -> Unit,
    onReset: () -> Unit
) {
    val c = NidaaTheme.colors
    val isDone = currentCount >= item.targetCount
    val targetProgress = (currentCount.toFloat() / item.targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(220),
        label = "dhikr_ring"
    )

    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isDone) c.successContainer.copy(alpha = 0.65f) else c.surface)
            .border(
                1.dp,
                if (isDone) c.success.copy(alpha = 0.55f) else c.surfaceBorder,
                shape
            )
            .clickable(onClick = onTap)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.titleAr,
                style = MaterialTheme.typography.titleMedium,
                color = if (isDone) c.success else c.goldText,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (currentCount > 0) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(c.surfaceElevated)
                        .clickable(onClick = onReset),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = NidaaIcons.Reset,
                        contentDescription = "إعادة",
                        tint = c.textMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = item.textAr,
            style = MaterialTheme.typography.bodyLarge,
            color = c.textPrimary
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.fadlAr,
                style = MaterialTheme.typography.bodyMedium,
                color = c.textSecondary,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))

            // Animated circular progress ring counter
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 4.dp.toPx()
                    drawCircle(
                        color = c.surfaceBorder,
                        style = Stroke(width = strokeW)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = if (isDone) listOf(c.success, c.teal, c.success)
                            else listOf(c.teal, c.gold, c.teal)
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
                if (isDone) {
                    Icon(
                        imageVector = NidaaIcons.CheckCircle,
                        contentDescription = "مكتمل",
                        tint = c.success,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        text = "$currentCount/${item.targetCount}",
                        style = TabularSmallStyle,
                        fontWeight = FontWeight.Bold,
                        color = c.textPrimary
                    )
                }
            }
        }
    }
}
