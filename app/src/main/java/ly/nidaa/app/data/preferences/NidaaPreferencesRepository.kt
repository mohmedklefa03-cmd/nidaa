package ly.nidaa.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import ly.nidaa.app.domain.data.LibyanCitiesCatalog
import ly.nidaa.app.domain.model.CalculationPreset
import ly.nidaa.app.domain.model.IqamaOffsets
import ly.nidaa.app.domain.model.LibyanCity
import ly.nidaa.app.domain.model.PrayerAlertMode
import ly.nidaa.app.domain.model.PrayerOffsets
import ly.nidaa.app.domain.model.PrayerType
import ly.nidaa.app.domain.model.ThemeMode
import java.io.IOException

private val Context.nidaaDataStore: DataStore<Preferences> by preferencesDataStore(name = "nidaa_settings")

data class UserSettings(
    val selectedCityId: String = LibyanCitiesCatalog.DEFAULT_CITY_ID,
    val useExactGpsCoordinates: Boolean = false,
    val customLatitude: Double? = null,
    val customLongitude: Double? = null,
    val customLocationLabel: String? = null,
    val preset: CalculationPreset = CalculationPreset.LIBYA_MOSQUES,
    val prayerOffsets: PrayerOffsets = PrayerOffsets(),
    val iqamaOffsets: IqamaOffsets = IqamaOffsets(),
    val fajr1AlertMode: PrayerAlertMode = PrayerAlertMode.ADHAN,
    val fajr2AlertMode: PrayerAlertMode = PrayerAlertMode.ADHAN,
    val dhuhrAlertMode: PrayerAlertMode = PrayerAlertMode.ADHAN,
    val asrAlertMode: PrayerAlertMode = PrayerAlertMode.ADHAN,
    val maghribAlertMode: PrayerAlertMode = PrayerAlertMode.ADHAN,
    val ishaAlertMode: PrayerAlertMode = PrayerAlertMode.ADHAN,
    val preAdhanMinutes: Int = 10,
    val iqamaAlertEnabled: Boolean = true,
    val customStandardAdhanUri: String? = null,
    val customStandardAdhanName: String? = null,
    val customFajrAdhanUri: String? = null,
    val customFajrAdhanName: String? = null,
    val flipToMuteEnabled: Boolean = true,
    val ongoingCountdownEnabled: Boolean = true,
    val hijriDayOffset: Int = 0,
    val use24HourFormat: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.OBSIDIAN_DARK,
    val morningAdhkarAlert: Boolean = true,
    val eveningAdhkarAlert: Boolean = true,
    val fridayKahfAlert: Boolean = true,
    val mondayThursdayFastingAlert: Boolean = true,
    val whiteDaysFastingAlert: Boolean = true,
    val qiyamLastThirdAlert: Boolean = false
) {
    val activeCity: LibyanCity
        get() = LibyanCitiesCatalog.findById(selectedCityId)

    val effectiveLatitude: Double
        get() = if (useExactGpsCoordinates && customLatitude != null) customLatitude else activeCity.latitude

    val effectiveLongitude: Double
        get() = if (useExactGpsCoordinates && customLongitude != null) customLongitude else activeCity.longitude

    val effectiveLocationName: String
        get() = if (useExactGpsCoordinates && !customLocationLabel.isNullOrBlank()) {
            customLocationLabel
        } else {
            activeCity.nameAr
        }

    fun alertModeFor(prayer: PrayerType): PrayerAlertMode = when (prayer) {
        PrayerType.FAJR_1 -> fajr1AlertMode
        PrayerType.FAJR_2 -> fajr2AlertMode
        PrayerType.DHUHR -> dhuhrAlertMode
        PrayerType.ASR -> asrAlertMode
        PrayerType.MAGHRIB -> maghribAlertMode
        PrayerType.ISHA -> ishaAlertMode
        PrayerType.SUNRISE -> PrayerAlertMode.OFF
    }
}

class NidaaPreferencesRepository(private val context: Context) {

    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val USE_EXACT_GPS = booleanPreferencesKey("use_exact_gps")
        val CUSTOM_LAT = doublePreferencesKey("custom_lat")
        val CUSTOM_LON = doublePreferencesKey("custom_lon")
        val CUSTOM_LABEL = stringPreferencesKey("custom_label")
        val PRESET = stringPreferencesKey("calc_preset")

        val OFFSET_FAJR1 = intPreferencesKey("offset_fajr1")
        val OFFSET_FAJR2 = intPreferencesKey("offset_fajr2")
        val OFFSET_SUNRISE = intPreferencesKey("offset_sunrise")
        val OFFSET_DHUHR = intPreferencesKey("offset_dhuhr")
        val OFFSET_ASR = intPreferencesKey("offset_asr")
        val OFFSET_MAGHRIB = intPreferencesKey("offset_maghrib")
        val OFFSET_ISHA = intPreferencesKey("offset_isha")

        val IQAMA_FAJR = intPreferencesKey("iqama_fajr")
        val IQAMA_DHUHR = intPreferencesKey("iqama_dhuhr")
        val IQAMA_ASR = intPreferencesKey("iqama_asr")
        val IQAMA_MAGHRIB = intPreferencesKey("iqama_maghrib")
        val IQAMA_ISHA = intPreferencesKey("iqama_isha")

        val ALERT_FAJR1 = stringPreferencesKey("alert_fajr1")
        val ALERT_FAJR2 = stringPreferencesKey("alert_fajr2")
        val ALERT_DHUHR = stringPreferencesKey("alert_dhuhr")
        val ALERT_ASR = stringPreferencesKey("alert_asr")
        val ALERT_MAGHRIB = stringPreferencesKey("alert_maghrib")
        val ALERT_ISHA = stringPreferencesKey("alert_isha")

        val PRE_ADHAN_MIN = intPreferencesKey("pre_adhan_minutes")
        val IQAMA_ALERT_ENABLED = booleanPreferencesKey("iqama_alert_enabled")
        val CUSTOM_STD_URI = stringPreferencesKey("custom_std_adhan_uri")
        val CUSTOM_STD_NAME = stringPreferencesKey("custom_std_adhan_name")
        val CUSTOM_FAJR_URI = stringPreferencesKey("custom_fajr_adhan_uri")
        val CUSTOM_FAJR_NAME = stringPreferencesKey("custom_fajr_adhan_name")
        val FLIP_TO_MUTE = booleanPreferencesKey("flip_to_mute")
        val ONGOING_COUNTDOWN = booleanPreferencesKey("ongoing_countdown")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val USE_24H = booleanPreferencesKey("use_24h")
        val THEME_MODE = stringPreferencesKey("theme_mode")

        val WORSHIP_MORNING = booleanPreferencesKey("worship_morning")
        val WORSHIP_EVENING = booleanPreferencesKey("worship_evening")
        val WORSHIP_KAHF = booleanPreferencesKey("worship_kahf")
        val WORSHIP_MON_THU = booleanPreferencesKey("worship_mon_thu")
        val WORSHIP_WHITE_DAYS = booleanPreferencesKey("worship_white_days")
        val WORSHIP_QIYAM = booleanPreferencesKey("worship_qiyam")
    }

    val settingsFlow: Flow<UserSettings> = context.nidaaDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { p ->
            UserSettings(
                selectedCityId = p[Keys.CITY_ID] ?: LibyanCitiesCatalog.DEFAULT_CITY_ID,
                useExactGpsCoordinates = p[Keys.USE_EXACT_GPS] ?: false,
                customLatitude = p[Keys.CUSTOM_LAT],
                customLongitude = p[Keys.CUSTOM_LON],
                customLocationLabel = p[Keys.CUSTOM_LABEL],
                preset = CalculationPreset.fromId(p[Keys.PRESET]),
                prayerOffsets = PrayerOffsets(
                    fajr1 = p[Keys.OFFSET_FAJR1] ?: 0,
                    fajr2 = p[Keys.OFFSET_FAJR2] ?: 0,
                    sunrise = p[Keys.OFFSET_SUNRISE] ?: 0,
                    dhuhr = p[Keys.OFFSET_DHUHR] ?: 0,
                    asr = p[Keys.OFFSET_ASR] ?: 0,
                    maghrib = p[Keys.OFFSET_MAGHRIB] ?: 0,
                    isha = p[Keys.OFFSET_ISHA] ?: 0
                ).clamped(),
                iqamaOffsets = IqamaOffsets(
                    fajr = p[Keys.IQAMA_FAJR] ?: 20,
                    dhuhr = p[Keys.IQAMA_DHUHR] ?: 15,
                    asr = p[Keys.IQAMA_ASR] ?: 15,
                    maghrib = p[Keys.IQAMA_MAGHRIB] ?: 10,
                    isha = p[Keys.IQAMA_ISHA] ?: 15
                ).clamped(),
                fajr1AlertMode = PrayerAlertMode.fromId(p[Keys.ALERT_FAJR1]),
                fajr2AlertMode = PrayerAlertMode.fromId(p[Keys.ALERT_FAJR2]),
                dhuhrAlertMode = PrayerAlertMode.fromId(p[Keys.ALERT_DHUHR]),
                asrAlertMode = PrayerAlertMode.fromId(p[Keys.ALERT_ASR]),
                maghribAlertMode = PrayerAlertMode.fromId(p[Keys.ALERT_MAGHRIB]),
                ishaAlertMode = PrayerAlertMode.fromId(p[Keys.ALERT_ISHA]),
                preAdhanMinutes = p[Keys.PRE_ADHAN_MIN] ?: 10,
                iqamaAlertEnabled = p[Keys.IQAMA_ALERT_ENABLED] ?: true,
                customStandardAdhanUri = p[Keys.CUSTOM_STD_URI],
                customStandardAdhanName = p[Keys.CUSTOM_STD_NAME],
                customFajrAdhanUri = p[Keys.CUSTOM_FAJR_URI],
                customFajrAdhanName = p[Keys.CUSTOM_FAJR_NAME],
                flipToMuteEnabled = p[Keys.FLIP_TO_MUTE] ?: true,
                ongoingCountdownEnabled = p[Keys.ONGOING_COUNTDOWN] ?: true,
                hijriDayOffset = (p[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
                use24HourFormat = p[Keys.USE_24H] ?: true,
                themeMode = ThemeMode.fromId(p[Keys.THEME_MODE]),
                morningAdhkarAlert = p[Keys.WORSHIP_MORNING] ?: true,
                eveningAdhkarAlert = p[Keys.WORSHIP_EVENING] ?: true,
                fridayKahfAlert = p[Keys.WORSHIP_KAHF] ?: true,
                mondayThursdayFastingAlert = p[Keys.WORSHIP_MON_THU] ?: true,
                whiteDaysFastingAlert = p[Keys.WORSHIP_WHITE_DAYS] ?: true,
                qiyamLastThirdAlert = p[Keys.WORSHIP_QIYAM] ?: false
            )
        }

    suspend fun currentSettings(): UserSettings = settingsFlow.first()

    suspend fun selectCity(cityId: String) {
        context.nidaaDataStore.edit { p ->
            p[Keys.CITY_ID] = cityId
            p[Keys.USE_EXACT_GPS] = false
        }
    }

    suspend fun setExactGpsLocation(nearestCityId: String, latitude: Double, longitude: Double, label: String) {
        context.nidaaDataStore.edit { p ->
            p[Keys.CITY_ID] = nearestCityId
            p[Keys.USE_EXACT_GPS] = true
            p[Keys.CUSTOM_LAT] = latitude
            p[Keys.CUSTOM_LON] = longitude
            p[Keys.CUSTOM_LABEL] = label
        }
    }

    suspend fun setPreset(preset: CalculationPreset) {
        context.nidaaDataStore.edit { it[Keys.PRESET] = preset.id }
    }

    suspend fun setPrayerOffset(prayer: PrayerType, minutes: Int) {
        val m = minutes.coerceIn(PrayerOffsets.MIN_OFFSET, PrayerOffsets.MAX_OFFSET)
        context.nidaaDataStore.edit { p ->
            when (prayer) {
                PrayerType.FAJR_1 -> p[Keys.OFFSET_FAJR1] = m
                PrayerType.FAJR_2 -> p[Keys.OFFSET_FAJR2] = m
                PrayerType.SUNRISE -> p[Keys.OFFSET_SUNRISE] = m
                PrayerType.DHUHR -> p[Keys.OFFSET_DHUHR] = m
                PrayerType.ASR -> p[Keys.OFFSET_ASR] = m
                PrayerType.MAGHRIB -> p[Keys.OFFSET_MAGHRIB] = m
                PrayerType.ISHA -> p[Keys.OFFSET_ISHA] = m
            }
        }
    }

    suspend fun resetAllOffsets() {
        context.nidaaDataStore.edit { p ->
            p[Keys.OFFSET_FAJR1] = 0
            p[Keys.OFFSET_FAJR2] = 0
            p[Keys.OFFSET_SUNRISE] = 0
            p[Keys.OFFSET_DHUHR] = 0
            p[Keys.OFFSET_ASR] = 0
            p[Keys.OFFSET_MAGHRIB] = 0
            p[Keys.OFFSET_ISHA] = 0
        }
    }

    suspend fun setIqamaOffset(prayer: PrayerType, minutes: Int) {
        context.nidaaDataStore.edit { p ->
            when (prayer) {
                PrayerType.FAJR_2 -> p[Keys.IQAMA_FAJR] = minutes.coerceIn(5, 45)
                PrayerType.DHUHR -> p[Keys.IQAMA_DHUHR] = minutes.coerceIn(5, 45)
                PrayerType.ASR -> p[Keys.IQAMA_ASR] = minutes.coerceIn(5, 45)
                PrayerType.MAGHRIB -> p[Keys.IQAMA_MAGHRIB] = minutes.coerceIn(5, 30)
                PrayerType.ISHA -> p[Keys.IQAMA_ISHA] = minutes.coerceIn(5, 45)
                PrayerType.FAJR_1, PrayerType.SUNRISE -> Unit
            }
        }
    }

    suspend fun setPrayerAlertMode(prayer: PrayerType, mode: PrayerAlertMode) {
        context.nidaaDataStore.edit { p ->
            when (prayer) {
                PrayerType.FAJR_1 -> p[Keys.ALERT_FAJR1] = mode.id
                PrayerType.FAJR_2 -> p[Keys.ALERT_FAJR2] = mode.id
                PrayerType.DHUHR -> p[Keys.ALERT_DHUHR] = mode.id
                PrayerType.ASR -> p[Keys.ALERT_ASR] = mode.id
                PrayerType.MAGHRIB -> p[Keys.ALERT_MAGHRIB] = mode.id
                PrayerType.ISHA -> p[Keys.ALERT_ISHA] = mode.id
                PrayerType.SUNRISE -> Unit
            }
        }
    }

    suspend fun setPreAdhanMinutes(minutes: Int) {
        context.nidaaDataStore.edit { it[Keys.PRE_ADHAN_MIN] = minutes }
    }

    suspend fun setIqamaAlertEnabled(enabled: Boolean) {
        context.nidaaDataStore.edit { it[Keys.IQAMA_ALERT_ENABLED] = enabled }
    }

    suspend fun setCustomStandardAdhan(uri: String?, displayName: String?) {
        context.nidaaDataStore.edit { p ->
            if (uri == null) {
                p.remove(Keys.CUSTOM_STD_URI)
                p.remove(Keys.CUSTOM_STD_NAME)
            } else {
                p[Keys.CUSTOM_STD_URI] = uri
                p[Keys.CUSTOM_STD_NAME] = displayName ?: "ملف صوتي مخصص"
            }
        }
    }

    suspend fun setCustomFajrAdhan(uri: String?, displayName: String?) {
        context.nidaaDataStore.edit { p ->
            if (uri == null) {
                p.remove(Keys.CUSTOM_FAJR_URI)
                p.remove(Keys.CUSTOM_FAJR_NAME)
            } else {
                p[Keys.CUSTOM_FAJR_URI] = uri
                p[Keys.CUSTOM_FAJR_NAME] = displayName ?: "أذان فجر مخصص"
            }
        }
    }

    suspend fun setFlipToMute(enabled: Boolean) {
        context.nidaaDataStore.edit { it[Keys.FLIP_TO_MUTE] = enabled }
    }

    suspend fun setOngoingCountdown(enabled: Boolean) {
        context.nidaaDataStore.edit { it[Keys.ONGOING_COUNTDOWN] = enabled }
    }

    suspend fun setHijriDayOffset(offset: Int) {
        context.nidaaDataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun setUse24HourFormat(use24h: Boolean) {
        context.nidaaDataStore.edit { it[Keys.USE_24H] = use24h }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.nidaaDataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setWorshipAlert(key: WorshipAlertKey, enabled: Boolean) {
        context.nidaaDataStore.edit { p ->
            when (key) {
                WorshipAlertKey.MORNING_ADHKAR -> p[Keys.WORSHIP_MORNING] = enabled
                WorshipAlertKey.EVENING_ADHKAR -> p[Keys.WORSHIP_EVENING] = enabled
                WorshipAlertKey.FRIDAY_KAHF -> p[Keys.WORSHIP_KAHF] = enabled
                WorshipAlertKey.MONDAY_THURSDAY_FASTING -> p[Keys.WORSHIP_MON_THU] = enabled
                WorshipAlertKey.WHITE_DAYS_FASTING -> p[Keys.WORSHIP_WHITE_DAYS] = enabled
                WorshipAlertKey.QIYAM_LAST_THIRD -> p[Keys.WORSHIP_QIYAM] = enabled
            }
        }
    }
}

enum class WorshipAlertKey {
    MORNING_ADHKAR,
    EVENING_ADHKAR,
    FRIDAY_KAHF,
    MONDAY_THURSDAY_FASTING,
    WHITE_DAYS_FASTING,
    QIYAM_LAST_THIRD
}
