package ly.nidaa.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ly.nidaa.app.domain.engine.HijriCalendarEngine
import ly.nidaa.app.domain.engine.WorshipAccent
import ly.nidaa.app.domain.engine.WorshipActionTarget
import ly.nidaa.app.domain.engine.WorshipNowAction
import ly.nidaa.app.domain.model.DayPrayerTimes
import ly.nidaa.app.domain.model.PrayerAlertMode
import ly.nidaa.app.domain.model.PrayerType
import ly.nidaa.app.ui.NidaaUiState
import ly.nidaa.app.ui.components.AdhanPlayingBanner
import ly.nidaa.app.ui.components.CelestialSunArcHero
import ly.nidaa.app.ui.components.ObsidianGlassCard
import ly.nidaa.app.ui.formatTime
import ly.nidaa.app.ui.theme.NidaaIcons
import ly.nidaa.app.ui.theme.NidaaTheme
import ly.nidaa.app.ui.theme.TabularSmallStyle
import ly.nidaa.app.ui.theme.TabularTimeStyle

@Composable
fun HomeScreen(
    state: NidaaUiState,
    onOpenCityPicker: () -> Unit,
    onCycleAlertMode: (PrayerType) -> Unit,
    onWorshipActionClick: (WorshipActionTarget) -> Unit,
    onStopAdhan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = NidaaTheme.colors
    val today = state.todayTimes ?: return
    val snapshot = state.nextSnapshot ?: return
    var showProhibited by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 106.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header: Brand mark + City glass pill + Date
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.goldContainer)
                            .border(1.dp, c.gold.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = NidaaIcons.CrescentWave,
                            contentDescription = "نداء",
                            tint = c.goldText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "نداء",
                            style = MaterialTheme.typography.titleLarge,
                            color = c.textPrimary
                        )
                        Text(
                            text = state.hijriInfo?.formattedShort ?: "",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(c.surface)
                        .border(1.dp, c.surfaceBorder, RoundedCornerShape(50))
                        .clickable(onClick = onOpenCityPicker)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = NidaaIcons.LocationPin,
                        contentDescription = null,
                        tint = c.goldText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = state.settings.effectiveLocationName,
                        style = MaterialTheme.typography.labelLarge,
                        color = c.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Floating live Adhan playing banner with instant mute
        if (state.playbackState.isPlaying) {
            item {
                AdhanPlayingBanner(
                    titleAr = state.playbackState.titleAr,
                    subtitleAr = state.playbackState.subtitleAr,
                    onStop = onStopAdhan
                )
            }
        }

        // Date subtitle & preset chip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val gregStr = "${HijriCalendarEngine.arabicWeekday(today.date.dayOfWeek)}، ${HijriCalendarEngine.formatGregorianArabic(today.date)}"
                Text(
                    text = gregStr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textMuted
                )
                Text(
                    text = state.settings.preset.titleAr,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.tealText
                )
            }
        }

        // Interactive Celestial Sun-Arc Hero
        item {
            CelestialSunArcHero(
                today = today,
                snapshot = snapshot,
                iqamaOffsets = state.settings.iqamaOffsets,
                use24h = state.settings.use24HourFormat
            )
        }

        // "أعمال الآن" Smart Contextual Pill
        state.worshipAction?.let { action ->
            item {
                WorshipNowPill(
                    action = action,
                    onClick = {
                        if (action.target == WorshipActionTarget.PROHIBITED_INFO) {
                            showProhibited = true
                        } else {
                            onWorshipActionClick(action.target)
                        }
                    }
                )
            }
        }

        // Prayer Cards Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "مواقيت اليوم",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary
                )
                Text(
                    text = "اضغط الجرس لتبديل: أذان / صامت / إيقاف",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.textMuted
                )
            }
        }

        // Vertical Prayer List (all 7 timings: ف1, الفجر, الشروق, الظهر/الجمعة, العصر, المغرب, العشاء)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PrayerType.entries.forEach { prayer ->
                    val isNext = prayer == snapshot.nextPrayer && !snapshot.isNextTomorrow
                    PrayerRowCard(
                        prayer = prayer,
                        dayTimes = today,
                        iqamaTime = today.iqamaTimeFor(prayer, state.settings.iqamaOffsets),
                        alertMode = state.settings.alertModeFor(prayer),
                        isHighlighted = isNext,
                        use24h = state.settings.use24HourFormat,
                        onToggleAlert = { onCycleAlertMode(prayer) }
                    )
                }
            }
        }

        // Night & Sunnah Times Card (الضحى، نصف الليل، الثلث الأخير + أوقات النهي)
        item {
            NightAndSunnahCard(
                dayTimes = today,
                use24h = state.settings.use24HourFormat,
                expandedProhibited = showProhibited,
                onToggleProhibited = { showProhibited = !showProhibited }
            )
        }
    }
}

@Composable
private fun WorshipNowPill(
    action: WorshipNowAction,
    onClick: () -> Unit
) {
    val c = NidaaTheme.colors
    val accentBg = when (action.accent) {
        WorshipAccent.GOLD -> c.goldContainer
        WorshipAccent.TEAL -> c.tealContainer
        WorshipAccent.AMBER_WARNING -> c.warningContainer
    }
    val accentBorder = when (action.accent) {
        WorshipAccent.GOLD -> c.gold.copy(alpha = 0.45f)
        WorshipAccent.TEAL -> c.teal.copy(alpha = 0.45f)
        WorshipAccent.AMBER_WARNING -> c.warning.copy(alpha = 0.55f)
    }
    val accentText = when (action.accent) {
        WorshipAccent.GOLD -> c.goldText
        WorshipAccent.TEAL -> c.tealText
        WorshipAccent.AMBER_WARNING -> c.warning
    }
    val iconVec = when (action.accent) {
        WorshipAccent.AMBER_WARNING -> NidaaIcons.WarningTriangle
        else -> NidaaIcons.Sparkle
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(accentBg)
            .border(1.dp, accentBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accentText.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVec,
                contentDescription = null,
                tint = accentText,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = action.badgeAr,
                    style = MaterialTheme.typography.labelMedium,
                    color = accentText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = action.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = action.subtitleAr,
                style = MaterialTheme.typography.bodyMedium,
                color = c.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(6.dp))
        Icon(
            imageVector = NidaaIcons.ChevronLeft,
            contentDescription = null,
            tint = accentText,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun PrayerRowCard(
    prayer: PrayerType,
    dayTimes: DayPrayerTimes,
    iqamaTime: java.time.LocalTime?,
    alertMode: PrayerAlertMode,
    isHighlighted: Boolean,
    use24h: Boolean,
    onToggleAlert: () -> Unit
) {
    val c = NidaaTheme.colors
    val icon: ImageVector = when (prayer) {
        PrayerType.FAJR_1 -> NidaaIcons.CrescentWave
        PrayerType.FAJR_2 -> NidaaIcons.SunriseIcon
        PrayerType.SUNRISE -> NidaaIcons.SunFull
        PrayerType.DHUHR -> NidaaIcons.SunFull
        PrayerType.ASR -> NidaaIcons.SunsetIcon
        PrayerType.MAGHRIB -> NidaaIcons.SunsetIcon
        PrayerType.ISHA -> NidaaIcons.MoonIcon
    }

    val shape = RoundedCornerShape(18.dp)
    val bg = when {
        isHighlighted -> c.goldContainer
        prayer == PrayerType.FAJR_1 || prayer == PrayerType.SUNRISE -> c.surface.copy(alpha = 0.78f)
        else -> c.surface
    }
    val border = if (isHighlighted) c.gold.copy(alpha = 0.75f) else c.surfaceBorder

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isHighlighted) c.gold.copy(alpha = 0.16f) else c.surfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = when {
                    isHighlighted -> c.goldText
                    prayer == PrayerType.FAJR_1 -> c.tealText
                    prayer == PrayerType.SUNRISE -> c.textMuted
                    else -> c.tealText
                },
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = prayer.displayTitle(dayTimes.isFriday),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                    color = if (isHighlighted) c.goldText else c.textPrimary
                )
                if (isHighlighted) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(c.gold)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "القادمة",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.onGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            val sub = when {
                iqamaTime != null -> "إقامة ${formatTime(iqamaTime, use24h)}"
                prayer == PrayerType.FAJR_1 -> "قبل الفجر بـ 15 دقيقة"
                else -> "وقت طلوع الشمس"
            }
            Text(
                text = sub,
                style = TabularSmallStyle,
                color = c.textMuted
            )
        }

        Text(
            text = formatTime(dayTimes.timeFor(prayer), use24h),
            style = TabularTimeStyle,
            color = if (isHighlighted) c.textPrimary else c.textPrimary.copy(alpha = 0.92f)
        )

        Spacer(Modifier.width(10.dp))

        if (prayer.hasAdhan) {
            val bellIcon = when (alertMode) {
                PrayerAlertMode.ADHAN -> NidaaIcons.BellActive
                PrayerAlertMode.SILENT_NOTIFICATION -> NidaaIcons.BellSilent
                PrayerAlertMode.OFF -> NidaaIcons.BellOff
            }
            val bellTint = when (alertMode) {
                PrayerAlertMode.ADHAN -> c.goldText
                PrayerAlertMode.SILENT_NOTIFICATION -> c.tealText
                PrayerAlertMode.OFF -> c.textMuted
            }
            val bellBg = when (alertMode) {
                PrayerAlertMode.ADHAN -> c.gold.copy(alpha = 0.14f)
                PrayerAlertMode.SILENT_NOTIFICATION -> c.tealContainer
                PrayerAlertMode.OFF -> c.surfaceElevated
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(bellBg)
                    .clickable(onClick = onToggleAlert),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = bellIcon,
                    contentDescription = alertMode.labelAr,
                    tint = bellTint,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            Spacer(Modifier.width(36.dp))
        }
    }
}

@Composable
private fun NightAndSunnahCard(
    dayTimes: DayPrayerTimes,
    use24h: Boolean,
    expandedProhibited: Boolean,
    onToggleProhibited: () -> Unit
) {
    val c = NidaaTheme.colors
    ObsidianGlassCard(cornerRadius = 22.dp, contentPadding = 16.dp) {
        Text(
            text = "الأوقات المباركة والقيام",
            style = MaterialTheme.typography.titleMedium,
            color = c.textPrimary
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniStatBox(
                label = "الضحى",
                value = formatTime(dayTimes.duhaStart, use24h),
                accent = c.goldText,
                modifier = Modifier.weight(1f)
            )
            MiniStatBox(
                label = "نصف الليل",
                value = formatTime(dayTimes.midnight, use24h),
                accent = c.tealText,
                modifier = Modifier.weight(1f)
            )
            MiniStatBox(
                label = "الثلث الأخير",
                value = formatTime(dayTimes.lastThirdStart, use24h),
                accent = c.tealText,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.surfaceElevated)
                .clickable(onClick = onToggleProhibited)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = NidaaIcons.WarningTriangle,
                    contentDescription = null,
                    tint = c.warning,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "أوقات النهي والكراهة اليوم",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.textPrimary
                )
            }
            Text(
                text = if (expandedProhibited) "إخفاء" else "عرض",
                style = MaterialTheme.typography.labelMedium,
                color = c.goldText
            )
        }

        AnimatedVisibility(visible = expandedProhibited) {
            Column(
                modifier = Modifier.padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dayTimes.prohibitedWindows.forEach { window ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (window.isStrict) c.warningContainer.copy(alpha = 0.65f)
                                else c.surfaceElevated.copy(alpha = 0.65f)
                            )
                            .border(
                                1.dp,
                                if (window.isStrict) c.warning.copy(alpha = 0.35f) else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = window.titleAr,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (window.isStrict) c.warning else c.textPrimary
                            )
                            Text(
                                text = window.detailAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.textSecondary
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${formatTime(window.start, use24h)} - ${formatTime(window.end, use24h)}",
                            style = TabularSmallStyle,
                            color = c.textPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val c = NidaaTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(c.surfaceElevated)
            .border(1.dp, c.surfaceBorder, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = c.textMuted,
            maxLines = 1
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = TabularTimeStyle,
            color = accent,
            maxLines = 1
        )
    }
}
