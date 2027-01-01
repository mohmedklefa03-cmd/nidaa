package ly.nidaa.app.ui.screens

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ly.nidaa.app.data.preferences.WorshipAlertKey
import ly.nidaa.app.domain.engine.HijriCalendarEngine
import ly.nidaa.app.domain.model.CalculationPreset
import ly.nidaa.app.domain.model.PrayerOffsets
import ly.nidaa.app.domain.model.PrayerType
import ly.nidaa.app.domain.model.ThemeMode
import ly.nidaa.app.ui.NidaaUiState
import ly.nidaa.app.ui.components.HonorReadinessCard
import ly.nidaa.app.ui.components.ObsidianGlassCard
import ly.nidaa.app.ui.theme.NidaaIcons
import ly.nidaa.app.ui.theme.NidaaTheme
import ly.nidaa.app.ui.theme.TabularSmallStyle
import java.time.YearMonth

@Composable
fun SettingsAndOccasionsScreen(
    state: NidaaUiState,
    onOpenCityPicker: () -> Unit,
    onRequestNotifications: () -> Unit,
    onTriggerTenSecondTest: () -> Unit,
    onSetPreset: (CalculationPreset) -> Unit,
    onAdjustPrayerOffset: (PrayerType, Int) -> Unit,
    onResetOffsets: () -> Unit,
    onAdjustIqamaOffset: (PrayerType, Int) -> Unit,
    onSetPreAdhanMinutes: (Int) -> Unit,
    onSetIqamaAlertEnabled: (Boolean) -> Unit,
    onPickCustomStandardAdhan: () -> Unit,
    onResetCustomStandardAdhan: () -> Unit,
    onPickCustomFajrAdhan: () -> Unit,
    onResetCustomFajrAdhan: () -> Unit,
    onPreviewAdhan: (Boolean) -> Unit,
    onPreviewPreAdhanChime: () -> Unit,
    onSetFlipToMute: (Boolean) -> Unit,
    onSetOngoingCountdown: (Boolean) -> Unit,
    onSetHijriOffset: (Int) -> Unit,
    onSetUse24h: (Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetWorshipAlert: (WorshipAlertKey, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = NidaaTheme.colors
    val settings = state.settings
    val today = state.now.toLocalDate()
    var viewedMonth by remember { mutableStateOf(YearMonth.from(today)) }
    val occasions = remember(today, settings.hijriDayOffset) {
        HijriCalendarEngine.upcomingOccasions(today, settings.hijriDayOffset)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "المناسبات والإعدادات",
                    style = MaterialTheme.typography.headlineMedium,
                    color = c.textPrimary
                )
                Text(
                    text = "بدون إعلانات • بدون تتبع • 100% دون إنترنت",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.tealText
                )
            }
        }

        // 1. Honor MagicOS / Android Readiness Check Card
        item {
            HonorReadinessCard(
                readiness = state.readiness,
                latestLog = state.auditLogs.firstOrNull(),
                testCountdownSeconds = state.testCountdownSeconds,
                onRequestNotifications = onRequestNotifications,
                onTriggerTenSecondTest = onTriggerTenSecondTest
            )
        }

        // 2. City & Theme quick card
        item {
            ObsidianGlassCard(cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenCityPicker)
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(NidaaIcons.LocationPin, null, tint = c.goldText, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("المدينة المختارة", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                            Text(settings.effectiveLocationName, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                        }
                    }
                    Text("تغيير", style = MaterialTheme.typography.labelLarge, color = c.goldText)
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = c.surfaceBorder)
                Spacer(Modifier.height(12.dp))

                Text("المظهر", style = MaterialTheme.typography.labelLarge, color = c.textSecondary)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val active = settings.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) c.goldContainer else c.surfaceElevated)
                                .border(1.dp, if (active) c.gold else c.surfaceBorder, RoundedCornerShape(12.dp))
                                .clickable { onSetThemeMode(mode) }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.labelAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) c.goldText else c.textSecondary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                ToggleSettingRow(
                    title = "نظام 24 ساعة",
                    subtitle = "إظهار الأوقات بصيغة 17:41 بدلًا من 05:41 م",
                    checked = settings.use24HourFormat,
                    onCheckedChange = onSetUse24h
                )
            }
        }

        // 3. Offline Hijri/Gregorian Calendar & Islamic Occasions
        item {
            ObsidianGlassCard(cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(NidaaIcons.CalendarIcon, null, tint = c.goldText, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("التقويم الهجري والمناسبات", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StepperButton(NidaaIcons.Minus) { onSetHijriOffset(settings.hijriDayOffset - 1) }
                        Text(
                            text = if (settings.hijriDayOffset > 0) "+${settings.hijriDayOffset} ي" else "${settings.hijriDayOffset} ي",
                            style = TabularSmallStyle,
                            color = c.goldText,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        StepperButton(NidaaIcons.Plus) { onSetHijriOffset(settings.hijriDayOffset + 1) }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Month navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = NidaaIcons.ChevronRight,
                        contentDescription = "الشهر السابق",
                        tint = c.textSecondary,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable { viewedMonth = viewedMonth.minusMonths(1) }
                            .padding(5.dp)
                    )
                    Text(
                        text = "${HijriCalendarEngine.GREGORIAN_MONTHS_AR[viewedMonth.monthValue - 1]} ${viewedMonth.year}",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.textPrimary
                    )
                    Icon(
                        imageVector = NidaaIcons.ChevronLeft,
                        contentDescription = "الشهر التالي",
                        tint = c.textSecondary,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable { viewedMonth = viewedMonth.plusMonths(1) }
                            .padding(5.dp)
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Weekday headers (Sun..Sat)
                val headers = listOf("أح", "اث", "ثل", "أر", "خم", "جم", "سب")
                Row(modifier = Modifier.fillMaxWidth()) {
                    headers.forEachIndexed { idx, label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (idx == 5) c.goldText else c.textMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))

                val grid = remember(viewedMonth, today, settings.hijriDayOffset) {
                    HijriCalendarEngine.buildMonthGrid(viewedMonth, today, settings.hijriDayOffset)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    grid.chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            week.forEach { cell ->
                                val cellBg = when {
                                    cell.isToday -> c.goldContainer
                                    cell.hijri.isWhiteDay && cell.isCurrentMonth -> c.tealContainer.copy(alpha = 0.7f)
                                    else -> Color.Transparent
                                }
                                val cellBorder = when {
                                    cell.isToday -> c.gold
                                    else -> Color.Transparent
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(cellBg)
                                        .border(1.dp, cellBorder, RoundedCornerShape(8.dp))
                                        .padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${cell.gregorian.dayOfMonth}",
                                        style = TabularSmallStyle,
                                        color = when {
                                            cell.isToday -> c.goldText
                                            !cell.isCurrentMonth -> c.textMuted.copy(alpha = 0.4f)
                                            cell.isFriday -> c.goldText
                                            else -> c.textPrimary
                                        }
                                    )
                                    Text(
                                        text = "${cell.hijri.day}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when {
                                            cell.hijri.isWhiteDay && cell.isCurrentMonth -> c.tealText
                                            !cell.isCurrentMonth -> c.textMuted.copy(alpha = 0.3f)
                                            else -> c.textMuted
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "الأيام المظلّلة بالفيروزي هي الأيام البيض (13-14-15 هـ).",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.tealText
                )

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = c.surfaceBorder)
                Spacer(Modifier.height(10.dp))

                Text("المناسبات الإسلامية القادمة", style = MaterialTheme.typography.labelLarge, color = c.textPrimary)
                Spacer(Modifier.height(8.dp))
                occasions.take(5).forEach { occ ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(occ.titleAr, style = MaterialTheme.typography.bodyLarge, color = c.textPrimary)
                            Text(
                                text = "${HijriCalendarEngine.formatGregorianArabic(occ.gregorianDate)} • ${occ.hijriDay} ${HijriCalendarEngine.HIJRI_MONTHS_AR[occ.hijriMonth - 1]}",
                                style = MaterialTheme.typography.labelMedium,
                                color = c.textMuted
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(c.surfaceElevated)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (occ.daysRemaining == 0L) "اليوم" else "بعد ${occ.daysRemaining} ي",
                                style = TabularSmallStyle,
                                color = c.goldText
                            )
                        }
                    }
                }
            }
        }

        // 4. Calculation Preset & Per-Prayer Fine Calibration (-10..+10 min)
        item {
            ObsidianGlassCard(cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("المعايرة الدقيقة للمواقيت", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                    if (settings.prayerOffsets.hasAnyAdjustment) {
                        Text(
                            text = "تصفير الكل",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.goldText,
                            modifier = Modifier.clickable(onClick = onResetOffsets)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                CalculationPreset.entries.forEach { preset ->
                    val selected = settings.preset == preset
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) c.goldContainer else c.surfaceElevated)
                            .border(1.dp, if (selected) c.gold else c.surfaceBorder, RoundedCornerShape(14.dp))
                            .clickable { onSetPreset(preset) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (selected) NidaaIcons.CheckCircle else NidaaIcons.CrescentWave,
                            contentDescription = null,
                            tint = if (selected) c.goldText else c.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(preset.titleAr, style = MaterialTheme.typography.labelLarge, color = if (selected) c.goldText else c.textPrimary)
                            Text(preset.subtitleAr, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "تعديل يدوي لكل صلاة (${PrayerOffsets.MIN_OFFSET} إلى +${PrayerOffsets.MAX_OFFSET} دقيقة)",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.textMuted
                )
                Spacer(Modifier.height(6.dp))
                PrayerType.entries.forEach { prayer ->
                    val offsetVal = settings.prayerOffsets.forPrayer(prayer)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(prayer.titleAr, style = MaterialTheme.typography.bodyLarge, color = c.textPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StepperButton(NidaaIcons.Minus) { onAdjustPrayerOffset(prayer, -1) }
                            Text(
                                text = when {
                                    offsetVal > 0 -> "+$offsetVal د"
                                    else -> "$offsetVal د"
                                },
                                style = TabularSmallStyle,
                                color = if (offsetVal != 0) c.goldText else c.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(54.dp)
                            )
                            StepperButton(NidaaIcons.Plus) { onAdjustPrayerOffset(prayer, 1) }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = c.surfaceBorder)
                Spacer(Modifier.height(10.dp))
                Text("مدد الإقامة بعد الأذان (دقائق)", style = MaterialTheme.typography.labelLarge, color = c.textPrimary)
                Spacer(Modifier.height(6.dp))
                PrayerType.FIVE_DAILY.forEach { prayer ->
                    val iqVal = settings.iqamaOffsets.forPrayer(prayer) ?: 15
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(prayer.titleAr, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StepperButton(NidaaIcons.Minus) { onAdjustIqamaOffset(prayer, -1) }
                            Text(
                                text = "$iqVal د",
                                style = TabularSmallStyle,
                                color = c.tealText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(54.dp)
                            )
                            StepperButton(NidaaIcons.Plus) { onAdjustIqamaOffset(prayer, 1) }
                        }
                    }
                }
            }
        }

        // 5. Adhan Audio, Pre-Adhan Chime & Behavior
        item {
            ObsidianGlassCard(cornerRadius = 22.dp) {
                Text("الأذان والأصوات", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Spacer(Modifier.height(10.dp))

                Text("تنبيه ما قبل الأذان (نغمة هادئة)", style = MaterialTheme.typography.labelLarge, color = c.textSecondary)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0, 5, 10, 15, 30).forEach { min ->
                        val active = settings.preAdhanMinutes == min
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) c.tealContainer else c.surfaceElevated)
                                .border(1.dp, if (active) c.teal else c.surfaceBorder, RoundedCornerShape(10.dp))
                                .clickable { onSetPreAdhanMinutes(min) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (min == 0) "إيقاف" else "$min د",
                                style = TabularSmallStyle,
                                color = if (active) c.tealText else c.textSecondary
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "تجربة نغمة ما قبل الأذان",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.tealText,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onPreviewPreAdhanChime)
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                )

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = c.surfaceBorder)
                Spacer(Modifier.height(10.dp))

                AudioPickerRow(
                    title = "صوت الأذان الأساسي",
                    fileName = settings.customStandardAdhanName ?: "الأذان المدمج (CC0)",
                    hasCustom = settings.customStandardAdhanUri != null,
                    onPick = onPickCustomStandardAdhan,
                    onPreview = { onPreviewAdhan(false) },
                    onReset = onResetCustomStandardAdhan
                )
                Spacer(Modifier.height(10.dp))
                AudioPickerRow(
                    title = "صوت أذان الفجر",
                    fileName = settings.customFajrAdhanName ?: "أذان الفجر المدمج",
                    hasCustom = settings.customFajrAdhanUri != null,
                    onPick = onPickCustomFajrAdhan,
                    onPreview = { onPreviewAdhan(true) },
                    onReset = onResetCustomFajrAdhan
                )

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = c.surfaceBorder)
                Spacer(Modifier.height(8.dp))

                ToggleSettingRow(
                    title = "تنبيه الإقامة",
                    subtitle = "تشغيل نغمة هادئة عند وقت إقامة كل صلاة",
                    checked = settings.iqamaAlertEnabled,
                    onCheckedChange = onSetIqamaAlertEnabled
                )
                ToggleSettingRow(
                    title = "قلب الهاتف لكتم الأذان",
                    subtitle = "اكتم الأذان بقلب الجهاز أو الضغط على زر الصوت",
                    checked = settings.flipToMuteEnabled,
                    onCheckedChange = onSetFlipToMute
                )
                ToggleSettingRow(
                    title = "إشعار العد التنازلي المستمر",
                    subtitle = "شريط صامت يبقي الصلاة القادمة ظاهرة ويعزز عمل الخلفية",
                    checked = settings.ongoingCountdownEnabled,
                    onCheckedChange = onSetOngoingCountdown
                )
            }
        }

        // 6. Optional Worship Alerts
        item {
            ObsidianGlassCard(cornerRadius = 22.dp) {
                Text("تنبيهات العبادات اليومية (اختيارية)", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Spacer(Modifier.height(8.dp))
                ToggleSettingRow("أذكار الصباح", "بعد الشروق بربع ساعة", settings.morningAdhkarAlert) {
                    onSetWorshipAlert(WorshipAlertKey.MORNING_ADHKAR, it)
                }
                ToggleSettingRow("أذكار المساء", "بعد العصر بعشرين دقيقة", settings.eveningAdhkarAlert) {
                    onSetWorshipAlert(WorshipAlertKey.EVENING_ADHKAR, it)
                }
                ToggleSettingRow("سورة الكهف والجمعة", "تذكير صباح يوم الجمعة 09:30", settings.fridayKahfAlert) {
                    onSetWorshipAlert(WorshipAlertKey.FRIDAY_KAHF, it)
                }
                ToggleSettingRow("صيام الاثنين والخميس", "تذكير مسائي قبلها بيوم 20:30", settings.mondayThursdayFastingAlert) {
                    onSetWorshipAlert(WorshipAlertKey.MONDAY_THURSDAY_FASTING, it)
                }
                ToggleSettingRow("صيام الأيام البيض", "تذكير ليلة 13 و14 و15 هـ", settings.whiteDaysFastingAlert) {
                    onSetWorshipAlert(WorshipAlertKey.WHITE_DAYS_FASTING, it)
                }
                ToggleSettingRow("قيام الليل (الثلث الأخير)", "تنبيه هادئ مع دخول الثلث الأخير", settings.qiyamLastThirdAlert) {
                    onSetWorshipAlert(WorshipAlertKey.QIYAM_LAST_THIRD, it)
                }
            }
        }
    }
}

@Composable
private fun AudioPickerRow(
    title: String,
    fileName: String,
    hasCustom: Boolean,
    onPick: () -> Unit,
    onPreview: () -> Unit,
    onReset: () -> Unit
) {
    val c = NidaaTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.surfaceElevated)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(NidaaIcons.AudioFile, null, tint = c.goldText, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = c.textPrimary)
                Text(fileName, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(c.goldContainer)
                    .clickable(onClick = onPick)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("اختيار MP3", style = MaterialTheme.typography.labelMedium, color = c.goldText)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(c.tealContainer)
                    .clickable(onClick = onPreview)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("معاينة", style = MaterialTheme.typography.labelMedium, color = c.tealText)
            }
            if (hasCustom) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.surface)
                        .clickable(onClick = onReset)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("الافتراضي", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val c = NidaaTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = c.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = c.onGold,
                checkedTrackColor = c.gold,
                uncheckedThumbColor = c.textMuted,
                uncheckedTrackColor = c.surfaceElevated
            )
        )
    }
}

@Composable
private fun StepperButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val c = NidaaTheme.colors
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(c.surfaceElevated)
            .border(1.dp, c.surfaceBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(14.dp))
    }
}
