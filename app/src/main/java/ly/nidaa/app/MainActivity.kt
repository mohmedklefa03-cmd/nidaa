package ly.nidaa.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ly.nidaa.app.domain.data.AdhkarCategory
import ly.nidaa.app.domain.engine.WorshipActionTarget
import ly.nidaa.app.domain.model.DayPeriod
import ly.nidaa.app.ui.NidaaViewModel
import ly.nidaa.app.ui.components.AmbientSkyBackdrop
import ly.nidaa.app.ui.components.CityPickerSheet
import ly.nidaa.app.ui.components.FloatingGlassPillNavBar
import ly.nidaa.app.ui.components.NidaaTab
import ly.nidaa.app.ui.screens.AdhkarScreen
import ly.nidaa.app.ui.screens.HomeScreen
import ly.nidaa.app.ui.screens.QiblaScreen
import ly.nidaa.app.ui.screens.SettingsAndOccasionsScreen
import ly.nidaa.app.ui.theme.NidaaAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            NidaaRootApp()
        }
    }
}

@Composable
private fun NidaaRootApp(viewModel: NidaaViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var selectedTab by remember { mutableStateOf(NidaaTab.PRAYERS) }
    var selectedAdhkarCategory by remember { mutableStateOf(AdhkarCategory.MORNING) }
    var showCityPicker by remember { mutableStateOf(false) }

    // Refresh readiness checks whenever the user returns from system settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshReadiness()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshReadiness()
        viewModel.rescheduleAlarmsNow()
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val ok = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (ok) {
            viewModel.detectOfflineGpsLocation()
        }
    }

    val standardAdhanPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.saveCustomAdhanUri(uri, isFajr = false)
    }

    val fajrAdhanPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.saveCustomAdhanUri(uri, isFajr = true)
    }

    val requestNotifications: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val requestOfflineGps: () -> Unit = {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            viewModel.detectOfflineGpsLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    NidaaAppTheme(themeMode = state.settings.themeMode) {
        Box(modifier = Modifier.fillMaxSize()) {
            AmbientSkyBackdrop(
                period = state.nextSnapshot?.dayPeriod ?: DayPeriod.NIGHT
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Crossfade(targetState = selectedTab, label = "tab_crossfade") { tab ->
                    when (tab) {
                        NidaaTab.PRAYERS -> HomeScreen(
                            state = state,
                            onOpenCityPicker = { showCityPicker = true },
                            onCycleAlertMode = viewModel::cyclePrayerAlertMode,
                            onWorshipActionClick = { target ->
                                when (target) {
                                    WorshipActionTarget.ADHKAR_MORNING -> {
                                        selectedAdhkarCategory = AdhkarCategory.MORNING
                                        selectedTab = NidaaTab.ADHKAR
                                    }
                                    WorshipActionTarget.ADHKAR_EVENING -> {
                                        selectedAdhkarCategory = AdhkarCategory.EVENING
                                        selectedTab = NidaaTab.ADHKAR
                                    }
                                    WorshipActionTarget.ADHKAR_AFTER_PRAYER -> {
                                        selectedAdhkarCategory = AdhkarCategory.AFTER_PRAYER
                                        selectedTab = NidaaTab.ADHKAR
                                    }
                                    WorshipActionTarget.ADHKAR_SLEEP -> {
                                        selectedAdhkarCategory = AdhkarCategory.SLEEP
                                        selectedTab = NidaaTab.ADHKAR
                                    }
                                    WorshipActionTarget.ADHKAR_DAILY -> {
                                        selectedAdhkarCategory = AdhkarCategory.DAILY
                                        selectedTab = NidaaTab.ADHKAR
                                    }
                                    WorshipActionTarget.CALENDAR_INFO -> {
                                        selectedTab = NidaaTab.SETTINGS
                                    }
                                    WorshipActionTarget.PROHIBITED_INFO -> Unit
                                }
                            },
                            onStopAdhan = viewModel::stopAdhanPlayback
                        )

                        NidaaTab.ADHKAR -> AdhkarScreen(
                            selectedCategory = selectedAdhkarCategory,
                            progressMap = state.adhkarProgress,
                            onSelectCategory = { selectedAdhkarCategory = it },
                            onIncrement = viewModel::incrementDhikr,
                            onResetOne = viewModel::resetDhikr,
                            onResetCategory = viewModel::resetCategoryAdhkar
                        )

                        NidaaTab.QIBLA -> QiblaScreen(state = state)

                        NidaaTab.SETTINGS -> SettingsAndOccasionsScreen(
                            state = state,
                            onOpenCityPicker = { showCityPicker = true },
                            onRequestNotifications = requestNotifications,
                            onTriggerTenSecondTest = viewModel::triggerTenSecondAlarmTest,
                            onSetPreset = viewModel::setPreset,
                            onAdjustPrayerOffset = viewModel::adjustPrayerOffset,
                            onResetOffsets = viewModel::resetAllOffsets,
                            onAdjustIqamaOffset = viewModel::adjustIqamaOffset,
                            onSetPreAdhanMinutes = viewModel::setPreAdhanMinutes,
                            onSetIqamaAlertEnabled = viewModel::setIqamaAlertEnabled,
                            onPickCustomStandardAdhan = { standardAdhanPicker.launch(arrayOf("audio/*")) },
                            onResetCustomStandardAdhan = { viewModel.resetCustomAdhan(isFajr = false) },
                            onPickCustomFajrAdhan = { fajrAdhanPicker.launch(arrayOf("audio/*")) },
                            onResetCustomFajrAdhan = { viewModel.resetCustomAdhan(isFajr = true) },
                            onPreviewAdhan = viewModel::previewAdhan,
                            onPreviewPreAdhanChime = viewModel::previewPreAdhanChime,
                            onSetFlipToMute = viewModel::setFlipToMute,
                            onSetOngoingCountdown = viewModel::setOngoingCountdown,
                            onSetHijriOffset = viewModel::setHijriDayOffset,
                            onSetUse24h = viewModel::setUse24HourFormat,
                            onSetThemeMode = viewModel::setThemeMode,
                            onSetWorshipAlert = viewModel::setWorshipAlert
                        )
                    }
                }

                // Floating Glass Pill Navigation Bar
                FloatingGlassPillNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                )
            }

            if (showCityPicker) {
                CityPickerSheet(
                    selectedCityId = state.settings.selectedCityId,
                    useExactGps = state.settings.useExactGpsCoordinates,
                    isDetectingGps = state.isDetectingGps,
                    gpsStatusMessage = state.gpsStatusMessage,
                    onDismiss = {
                        showCityPicker = false
                        viewModel.clearGpsMessage()
                    },
                    onCitySelected = { city -> viewModel.selectCity(city.id) },
                    onRequestGps = requestOfflineGps
                )
            }
        }
    }
}
