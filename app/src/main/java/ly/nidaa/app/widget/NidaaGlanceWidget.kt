package ly.nidaa.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import ly.nidaa.app.MainActivity
import ly.nidaa.app.data.preferences.NidaaPreferencesRepository
import ly.nidaa.app.domain.engine.HijriCalendarEngine
import ly.nidaa.app.domain.engine.LibyaPrayerEngine
import ly.nidaa.app.domain.model.PrayerType
import ly.nidaa.app.ui.formatDurationArabicCompact
import ly.nidaa.app.ui.formatTime
import java.time.ZonedDateTime

private val ObsidianBg = Color(0xFF070B14)
private val ObsidianCard = Color(0xFF101829)
private val ObsidianHighlight = Color(0xFF282112)
private val GoldAccent = Color(0xFFF5B942)
private val TealAccent = Color(0xFF2DD4BF)
private val TextPrimary = Color(0xFFF4F7FC)
private val TextSecondary = Color(0xFFA8B7D0)

/**
 * Clean Obsidian & Brushed Gold Arabic home screen widget built strictly with Jetpack Glance.
 */
class NidaaGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = NidaaPreferencesRepository(context).currentSettings()
        val now = ZonedDateTime.now(LibyaPrayerEngine.LIBYA_ZONE)
        val today = LibyaPrayerEngine.calculateDay(
            date = now.toLocalDate(),
            latitude = settings.effectiveLatitude,
            longitude = settings.effectiveLongitude,
            preset = settings.preset,
            offsets = settings.prayerOffsets
        )
        val tomorrow = LibyaPrayerEngine.calculateDay(
            date = now.toLocalDate().plusDays(1),
            latitude = settings.effectiveLatitude,
            longitude = settings.effectiveLongitude,
            preset = settings.preset,
            offsets = settings.prayerOffsets
        )
        val snapshot = LibyaPrayerEngine.computeNextPrayerState(now, today, tomorrow)
        val hijri = HijriCalendarEngine.toHijri(now.toLocalDate(), settings.hijriDayOffset)

        val isNextFriday = snapshot.nextDateTime.toLocalDate().dayOfWeek == java.time.DayOfWeek.FRIDAY
        val nextName = snapshot.nextPrayer.displayTitle(isNextFriday)
        val nextTimeStr = formatTime(snapshot.nextDateTime.toLocalTime(), settings.use24HourFormat)
        val remainingStr = formatDurationArabicCompact(snapshot.remaining)

        val prayerPairs = PrayerType.FIVE_DAILY.map { prayer ->
            Triple(
                prayer,
                prayer.displayShortTitle(today.isFriday),
                formatTime(today.timeFor(prayer), settings.use24HourFormat).substringBefore(" ")
            )
        }

        provideContent {
            NidaaWidgetContent(
                cityName = settings.effectiveLocationName,
                hijriShort = hijri.formattedShort,
                nextPrayerName = nextName,
                nextPrayerTime = nextTimeStr,
                remainingText = "بعد $remainingStr",
                nextPrayerType = snapshot.nextPrayer,
                prayers = prayerPairs
            )
        }
    }

    companion object {
        suspend fun updateAllWidgets(context: Context) {
            NidaaGlanceWidget().updateAll(context)
        }
    }
}

@Composable
private fun NidaaWidgetContent(
    cityName: String,
    hijriShort: String,
    nextPrayerName: String,
    nextPrayerTime: String,
    remainingText: String,
    nextPrayerType: PrayerType,
    prayers: List<Triple<PrayerType, String, String>>
) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ObsidianBg)
            .cornerRadius(22.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp)
    ) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            // Top row: City + Hijri date
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hijriShort,
                    style = TextStyle(
                        color = ColorProvider(TextSecondary),
                        fontSize = 11.sp
                    )
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = cityName,
                    style = TextStyle(
                        color = ColorProvider(GoldAccent),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            // Middle hero row: Next prayer + time + remaining
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(ObsidianCard)
                    .cornerRadius(14.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = remainingText,
                    style = TextStyle(
                        color = ColorProvider(TealAccent),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = nextPrayerName,
                        style = TextStyle(
                            color = ColorProvider(GoldAccent),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = nextPrayerTime,
                        style = TextStyle(
                            color = ColorProvider(TextPrimary),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            // Bottom row: All 5 daily prayers (flows naturally right-to-left on Arabic devices)
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                prayers.forEachIndexed { idx, (type, label, timeStr) ->
                    val isNext = type == nextPrayerType
                    if (idx > 0) Spacer(modifier = GlanceModifier.width(4.dp))
                    Column(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .background(if (isNext) ObsidianHighlight else ObsidianCard)
                            .cornerRadius(10.dp)
                            .padding(vertical = 6.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                color = ColorProvider(if (isNext) GoldAccent else TextSecondary),
                                fontSize = 10.sp,
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal
                            )
                        )
                        Spacer(modifier = GlanceModifier.height(2.dp))
                        Text(
                            text = timeStr,
                            style = TextStyle(
                                color = ColorProvider(if (isNext) TextPrimary else TextSecondary),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}
