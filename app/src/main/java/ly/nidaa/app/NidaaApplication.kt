package ly.nidaa.app

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import ly.nidaa.app.alarm.AlarmWatchdogWorker
import ly.nidaa.app.alarm.NidaaNotificationChannels
import ly.nidaa.app.alarm.PrayerAlarmScheduler

class NidaaApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        NidaaNotificationChannels.ensureAll(this)
        AlarmWatchdogWorker.enqueue(this)
        appScope.launch {
            runCatching { PrayerAlarmScheduler.rescheduleAllFromStorage(this@NidaaApplication) }
        }
    }
}
