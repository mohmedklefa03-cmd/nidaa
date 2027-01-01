package ly.nidaa.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ly.nidaa.app.domain.model.DayPrayerTimes
import ly.nidaa.app.domain.model.IqamaOffsets
import ly.nidaa.app.domain.model.NextPrayerSnapshot
import ly.nidaa.app.domain.model.PrayerType
import ly.nidaa.app.ui.formatDurationHms
import ly.nidaa.app.ui.formatTime
import ly.nidaa.app.ui.theme.NidaaTheme
import ly.nidaa.app.ui.theme.TabularHeroCountdownStyle
import ly.nidaa.app.ui.theme.TabularSmallStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CelestialSunArcHero(
    today: DayPrayerTimes,
    snapshot: NextPrayerSnapshot,
    iqamaOffsets: IqamaOffsets,
    use24h: Boolean,
    modifier: Modifier = Modifier
) {
    val c = NidaaTheme.colors
    var inspectedPrayer by remember { mutableStateOf<PrayerType?>(null) }

    val animatedProgress by animateFloatAsState(
        targetValue = snapshot.progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650),
        label = "sun_arc_progress"
    )

    val displayedPrayer = inspectedPrayer ?: snapshot.nextPrayer
    val isNextFriday = snapshot.nextDateTime.toLocalDate().dayOfWeek == java.time.DayOfWeek.FRIDAY
    val displayTitle = displayedPrayer.displayTitle(
        if (inspectedPrayer != null) today.isFriday else isNextFriday
    )

    ObsidianGlassCard(
        modifier = modifier,
        cornerRadius = 28.dp,
        borderColor = c.activeBorder.copy(alpha = 0.7f),
        contentPadding = 18.dp
    ) {
        // Subtle header row: Period pill + preset badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(c.tealContainer)
                    .border(1.dp, c.teal.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = snapshot.dayPeriod.labelAr,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.tealText
                )
            }
            if (inspectedPrayer != null) {
                Text(
                    text = "عودة للعد التنازلي",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.goldText,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { inspectedPrayer = null }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            } else {
                Text(
                    text = if (snapshot.isNextTomorrow) "فجر الغد" else "الصلاة القادمة",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.textMuted
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Interactive Celestial Sun-Arc Canvas with centered countdown
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
            ) {
                val strokeW = 5.dp.toPx()
                val arcW = size.width - 36.dp.toPx()
                val arcR = (arcW / 2f).coerceAtMost(size.height - 26.dp.toPx())
                val centerX = size.width / 2f
                val centerY = size.height - 14.dp.toPx()
                val arcTopLeft = Offset(centerX - arcR, centerY - arcR)
                val arcSize = Size(arcR * 2f, arcR * 2f)

                // Soft horizon line
                drawLine(
                    color = c.surfaceBorder,
                    start = Offset(centerX - arcR - 10.dp.toPx(), centerY),
                    end = Offset(centerX + arcR + 10.dp.toPx(), centerY),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                )

                // Subtle radial halo beneath arc
                drawArc(
                    brush = Brush.verticalGradient(
                        colors = listOf(c.teal.copy(alpha = 0.14f), Color.Transparent),
                        startY = centerY - arcR,
                        endY = centerY
                    ),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = arcTopLeft,
                    size = arcSize
                )

                // Base inactive celestial track
                drawArc(
                    color = c.surfaceBorder.copy(alpha = 0.9f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )

                // Active luminous teal → brushed gold arc sweep
                val sweep = 180f * animatedProgress
                if (sweep > 0.5f) {
                    drawArc(
                        brush = Brush.horizontalGradient(
                            colors = listOf(c.teal, c.gold),
                            startX = centerX - arcR,
                            endX = centerX + arcR
                        ),
                        startAngle = 180f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }

                // Prayer node markers along the arc
                val nodeCount = 5
                for (i in 0 until nodeCount) {
                    val frac = i.toFloat() / (nodeCount - 1).toFloat()
                    val rad = PI * (1.0 - frac)
                    val nx = centerX + arcR * cos(rad).toFloat()
                    val ny = centerY - arcR * sin(rad).toFloat()
                    drawCircle(
                        color = if (frac <= animatedProgress) c.teal else c.surfaceBorder,
                        radius = 4.dp.toPx(),
                        center = Offset(nx, ny)
                    )
                }

                // Glowing brushed gold celestial orb at current progress
                val orbRad = PI * (1.0 - animatedProgress)
                val ox = centerX + arcR * cos(orbRad).toFloat()
                val oy = centerY - arcR * sin(orbRad).toFloat()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c.gold.copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(ox, oy),
                        radius = 20.dp.toPx()
                    ),
                    radius = 20.dp.toPx(),
                    center = Offset(ox, oy)
                )
                drawCircle(
                    color = c.gold,
                    radius = 7.5.dp.toPx(),
                    center = Offset(ox, oy)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = 2.6.dp.toPx(),
                    center = Offset(ox - 1.5.dp.toPx(), oy - 1.5.dp.toPx())
                )
            }

            // Centered Hero Info inside the arc
            Column(
                modifier = Modifier.padding(bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = c.goldText,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(2.dp))
                if (inspectedPrayer != null) {
                    val t = today.timeFor(inspectedPrayer!!)
                    Text(
                        text = formatTime(t, use24h),
                        style = TabularHeroCountdownStyle,
                        color = c.textPrimary
                    )
                    val iq = today.iqamaTimeFor(inspectedPrayer!!, iqamaOffsets)
                    Text(
                        text = if (iq != null) "الإقامة الساعة ${formatTime(iq, use24h)}" else "وقت الشروق الفلكي",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.tealText
                    )
                } else {
                    Text(
                        text = formatDurationHms(snapshot.remaining),
                        style = TabularHeroCountdownStyle,
                        color = c.textPrimary
                    )
                    val targetTimeStr = formatTime(snapshot.nextDateTime.toLocalTime(), use24h)
                    val iqamaMin = iqamaOffsets.forPrayer(snapshot.nextPrayer)
                    val sub = if (iqamaMin != null) {
                        "الأذان $targetTimeStr  •  الإقامة بعد $iqamaMin دقيقة"
                    } else {
                        "الموعد $targetTimeStr"
                    }
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Interactive node selector strip beneath arc for quick inspection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PrayerType.FIVE_DAILY.forEach { prayer ->
                val isCurrentNext = prayer == snapshot.nextPrayer
                val isSelected = prayer == inspectedPrayer
                val bg = when {
                    isSelected -> c.goldContainer
                    isCurrentNext -> c.tealContainer
                    else -> c.surfaceElevated.copy(alpha = 0.65f)
                }
                val border = when {
                    isSelected -> c.gold
                    isCurrentNext -> c.teal.copy(alpha = 0.6f)
                    else -> Color.Transparent
                }
                val fg = when {
                    isSelected -> c.goldText
                    isCurrentNext -> c.tealText
                    else -> c.textMuted
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bg)
                        .border(1.dp, border, RoundedCornerShape(12.dp))
                        .clickable {
                            inspectedPrayer = if (inspectedPrayer == prayer) null else prayer
                        }
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = prayer.displayShortTitle(today.isFriday),
                        style = MaterialTheme.typography.labelMedium,
                        color = fg,
                        maxLines = 1
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = formatTime(today.timeFor(prayer), use24h).substringBefore(" "),
                        style = TabularSmallStyle,
                        color = if (isSelected || isCurrentNext) c.textPrimary else c.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
