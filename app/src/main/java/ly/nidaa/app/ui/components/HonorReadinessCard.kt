package ly.nidaa.app.ui.components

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ly.nidaa.app.alarm.ReadinessChecker
import ly.nidaa.app.alarm.ReadinessState
import ly.nidaa.app.data.local.AlarmAuditLogEntity
import ly.nidaa.app.ui.theme.NidaaIcons
import ly.nidaa.app.ui.theme.NidaaTheme
import ly.nidaa.app.ui.theme.TabularSmallStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HonorReadinessCard(
    readiness: ReadinessState,
    latestLog: AlarmAuditLogEntity?,
    testCountdownSeconds: Int,
    onRequestNotifications: () -> Unit,
    onTriggerTenSecondTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = NidaaTheme.colors
    val context = LocalContext.current

    ObsidianGlassCard(
        modifier = modifier,
        cornerRadius = 24.dp,
        borderColor = if (readiness.allCoreReady) c.success.copy(alpha = 0.45f) else c.warning.copy(alpha = 0.55f),
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (readiness.allCoreReady) c.successContainer else c.warningContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (readiness.allCoreReady) NidaaIcons.ShieldCheck else NidaaIcons.WarningTriangle,
                        contentDescription = null,
                        tint = if (readiness.allCoreReady) c.success else c.warning,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "فحص الجاهزية لهواتف Honor / Android",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.textPrimary
                    )
                    Text(
                        text = readiness.deviceLabel.ifBlank { "ضمان عمل الأذان في السكون العميق" },
                        style = MaterialTheme.typography.labelMedium,
                        color = c.textMuted
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        ReadinessCheckRow(
            title = "إذن الإشعارات",
            subtitle = if (readiness.notificationsGranted) "مفعّل ويعرض شريط الأذان والعداد" else "اضغط للتفعيل الفوري",
            ok = readiness.notificationsGranted,
            actionLabel = "تفعيل",
            onClick = {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    onRequestNotifications()
                } else {
                    ReadinessChecker.openNotificationSettings(context)
                }
            }
        )
        Spacer(Modifier.height(8.dp))
        ReadinessCheckRow(
            title = "المنبهات الدقيقة (setAlarmClock)",
            subtitle = if (readiness.exactAlarmsGranted) "مفعّل لإيقاظ الهاتف بدقة الثانية" else "ضروري لعدم تأخر الأذان",
            ok = readiness.exactAlarmsGranted,
            actionLabel = "سماح",
            onClick = { ReadinessChecker.openExactAlarmSettings(context) }
        )
        Spacer(Modifier.height(8.dp))
        ReadinessCheckRow(
            title = "استثناء توفير البطارية",
            subtitle = if (readiness.batteryOptimizationIgnored) "مستثنى من إغلاق الخلفية" else "مهم لمنع Honor/Android من قتل الأذان",
            ok = readiness.batteryOptimizationIgnored,
            actionLabel = "استثناء",
            onClick = { ReadinessChecker.openBatteryOptimizationSettings(context) }
        )

        Spacer(Modifier.height(12.dp))

        // Honor MagicOS / Huawei Manual Launch Checklist
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(c.surfaceElevated)
                .border(1.dp, c.surfaceBorder, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Text(
                text = "قائمة ضبط Honor MagicOS (Magic 8 Pro وغيرها)",
                style = MaterialTheme.typography.labelLarge,
                color = c.goldText
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "الإعدادات ← التطبيقات ← تشغيل التطبيقات ← نداء ← إدارة يدوية ← فعّل: التشغيل التلقائي + التشغيل الثانوي + التشغيل في الخلفية.",
                style = MaterialTheme.typography.bodyMedium,
                color = c.textSecondary
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(c.goldContainer)
                    .border(1.dp, c.gold.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .clickable { ReadinessChecker.openHonorStartupManager(context) }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "فتح مدير التشغيل التلقائي",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.goldText
                )
            }
        }

        if (latestLog != null) {
            Spacer(Modifier.height(10.dp))
            val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(latestLog.timestampMillis))
            Text(
                text = "آخر فحص مجدول ($timeFmt): ${latestLog.label}",
                style = TabularSmallStyle,
                color = c.textMuted
            )
        }

        Spacer(Modifier.height(14.dp))

        // Real 10-second setAlarmClock() test button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (testCountdownSeconds > 0) c.tealContainer else c.gold)
                .border(
                    1.dp,
                    if (testCountdownSeconds > 0) c.teal else Color.Transparent,
                    RoundedCornerShape(16.dp)
                )
                .clickable(enabled = testCountdownSeconds == 0, onClick = onTriggerTenSecondTest)
                .padding(vertical = 13.dp, horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (testCountdownSeconds > 0) NidaaIcons.CrescentWave else NidaaIcons.Play,
                    contentDescription = null,
                    tint = if (testCountdownSeconds > 0) c.tealText else c.onGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (testCountdownSeconds > 0) {
                        "أغلق الشاشة الآن... ينطلق الأذان خلال $testCountdownSeconds ث"
                    } else {
                        "اختبار الأذان بعد 10 ثوانٍ (أغلق الشاشة)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (testCountdownSeconds > 0) c.tealText else c.onGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ReadinessCheckRow(
    title: String,
    subtitle: String,
    ok: Boolean,
    actionLabel: String,
    onClick: () -> Unit
) {
    val c = NidaaTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.surfaceElevated.copy(alpha = 0.7f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (ok) NidaaIcons.CheckCircle else NidaaIcons.WarningTriangle,
            contentDescription = null,
            tint = if (ok) c.success else c.warning,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = c.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        }
        if (!ok) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(c.gold)
                    .clickable(onClick = onClick)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.onGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
