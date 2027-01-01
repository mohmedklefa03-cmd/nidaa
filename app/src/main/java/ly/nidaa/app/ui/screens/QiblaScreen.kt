package ly.nidaa.app.ui.screens

import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ly.nidaa.app.ui.NidaaUiState
import ly.nidaa.app.ui.components.ObsidianGlassCard
import ly.nidaa.app.ui.qibla.CompassReading
import ly.nidaa.app.ui.qibla.CompassSensorController
import ly.nidaa.app.ui.theme.NidaaIcons
import ly.nidaa.app.ui.theme.NidaaTheme
import ly.nidaa.app.ui.theme.TabularHeroCountdownStyle
import ly.nidaa.app.ui.theme.TabularTimeStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaScreen(
    state: NidaaUiState,
    modifier: Modifier = Modifier
) {
    val c = NidaaTheme.colors
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var reading by remember { mutableStateOf(CompassReading()) }
    var wasAligned by remember { mutableStateOf(false) }

    val lat = state.settings.effectiveLatitude
    val lon = state.settings.effectiveLongitude

    DisposableEffect(lat, lon) {
        val controller = CompassSensorController(context, lat, lon) { r ->
            reading = r
        }
        controller.start()
        onDispose { controller.stop() }
    }

    val qiblaBearing = state.qiblaBearingDeg.toFloat()
    val relativeAngle = ((qiblaBearing - reading.azimuthDegrees + 540f) % 360f) - 180f
    val isAligned = reading.hasSensor && abs(relativeAngle) <= 3.5f

    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val animatedDialRotation by animateFloatAsState(
        targetValue = -reading.azimuthDegrees,
        animationSpec = tween(durationMillis = 120),
        label = "dial_rot"
    )
    val animatedQiblaNeedle by animateFloatAsState(
        targetValue = qiblaBearing - reading.azimuthDegrees,
        animationSpec = tween(durationMillis = 120),
        label = "qibla_rot"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "اتجاه القبلة",
                    style = MaterialTheme.typography.headlineMedium,
                    color = c.textPrimary
                )
                Text(
                    text = "${state.settings.effectiveLocationName} • دون إنترنت بالكامل",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textSecondary
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isAligned) c.tealContainer else c.goldContainer)
                    .border(
                        1.dp,
                        if (isAligned) c.teal else c.gold.copy(alpha = 0.45f),
                        RoundedCornerShape(50)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isAligned) "مطابق للقبلة" else "زاوية ${qiblaBearing.toInt()}°",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isAligned) c.tealText else c.goldText
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Main Obsidian & Gold Compass Dial
        ObsidianGlassCard(
            cornerRadius = 30.dp,
            borderColor = if (isAligned) c.teal else c.activeBorder.copy(alpha = 0.7f),
            contentPadding = 18.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp),
                contentAlignment = Alignment.Center
            ) {
                val labelColor = android.graphics.Color.rgb(
                    (c.textSecondary.red * 255).toInt(),
                    (c.textSecondary.green * 255).toInt(),
                    (c.textSecondary.blue * 255).toInt()
                )
                val goldColorInt = android.graphics.Color.rgb(
                    (c.gold.red * 255).toInt(),
                    (c.gold.green * 255).toInt(),
                    (c.gold.blue * 255).toInt()
                )

                Canvas(modifier = Modifier.size(276.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension / 2f - 12.dp.toPx()

                    // Alignment glow
                    if (isAligned) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(c.teal.copy(alpha = 0.25f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = r + 10.dp.toPx()
                            ),
                            radius = r + 10.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                    }

                    // Outer ring
                    drawCircle(
                        color = if (isAligned) c.teal else c.surfaceBorder,
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                    drawCircle(
                        color = c.surfaceElevated.copy(alpha = 0.55f),
                        radius = r - 18.dp.toPx(),
                        center = Offset(cx, cy)
                    )

                    // Fixed top alignment notch
                    drawLine(
                        color = if (isAligned) c.teal else c.gold,
                        start = Offset(cx, cy - r - 6.dp.toPx()),
                        end = Offset(cx, cy - r + 12.dp.toPx()),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Rotating compass rose
                    rotate(degrees = animatedDialRotation, pivot = Offset(cx, cy)) {
                        for (deg in 0 until 360 step 5) {
                            val major = deg % 30 == 0
                            val rad = (deg - 90) * PI / 180.0
                            val outer = r - 4.dp.toPx()
                            val inner = outer - if (major) 12.dp.toPx() else 6.dp.toPx()
                            drawLine(
                                color = if (deg == 0) c.gold else c.textMuted.copy(alpha = if (major) 0.7f else 0.35f),
                                start = Offset(cx + outer * cos(rad).toFloat(), cy + outer * sin(rad).toFloat()),
                                end = Offset(cx + inner * cos(rad).toFloat(), cy + inner * sin(rad).toFloat()),
                                strokeWidth = if (major) 2.dp.toPx() else 1.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        val cardinals = listOf(0 to "ش", 90 to "ق", 180 to "ج", 270 to "غ")
                        val paint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            textAlign = android.graphics.Paint.Align.CENTER
                            textSize = 15.dp.toPx()
                            isFakeBoldText = true
                        }
                        cardinals.forEach { (deg, txt) ->
                            val rad = (deg - 90) * PI / 180.0
                            val lr = r - 30.dp.toPx()
                            paint.color = if (deg == 0) goldColorInt else labelColor
                            drawContext.canvas.nativeCanvas.drawText(
                                txt,
                                cx + lr * cos(rad).toFloat(),
                                cy + lr * sin(rad).toFloat() + 5.dp.toPx(),
                                paint
                            )
                        }
                    }

                    // Rotating Qibla chevron arrow + Kaaba beacon
                    rotate(degrees = animatedQiblaNeedle, pivot = Offset(cx, cy)) {
                        val arrowPath = Path().apply {
                            moveTo(cx, cy - r + 24.dp.toPx())
                            lineTo(cx - 11.dp.toPx(), cy - 28.dp.toPx())
                            lineTo(cx, cy - 38.dp.toPx())
                            lineTo(cx + 11.dp.toPx(), cy - 28.dp.toPx())
                            close()
                        }
                        drawPath(
                            path = arrowPath,
                            color = if (isAligned) c.teal else c.gold
                        )
                        // Small stylized Kaaba square marker at tip
                        drawRect(
                            color = if (isAligned) c.tealText else c.gold,
                            topLeft = Offset(cx - 7.dp.toPx(), cy - r + 8.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(14.dp.toPx(), 14.dp.toPx())
                        )
                    }

                    // Phone-level bubble indicator at center
                    val levelR = 26.dp.toPx()
                    drawCircle(
                        color = c.surface,
                        radius = levelR,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = c.surfaceBorder,
                        radius = levelR,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    val bubbleX = (cx + (reading.rollDegrees / 45f).coerceIn(-1f, 1f) * (levelR - 8.dp.toPx()))
                    val bubbleY = (cy + (reading.pitchDegrees / 45f).coerceIn(-1f, 1f) * (levelR - 8.dp.toPx()))
                    val isLevel = abs(reading.pitchDegrees) < 6f && abs(reading.rollDegrees) < 6f
                    drawCircle(
                        color = if (isLevel) c.teal else c.gold.copy(alpha = 0.85f),
                        radius = 6.dp.toPx(),
                        center = Offset(bubbleX, bubbleY)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = when {
                    !reading.hasSensor -> "مستشعر البوصلة غير متوفر — وجّه الهاتف وفق الزاوية المبيّنة أدناه"
                    isAligned -> "الهاتف موجّه الآن باتجاه الكعبة المشرفة"
                    relativeAngle > 0 -> "أدر الهاتف لليمين بمقدار ${abs(relativeAngle).toInt()}°"
                    else -> "أدر الهاتف لليسار بمقدار ${abs(relativeAngle).toInt()}°"
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (isAligned) c.tealText else c.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(14.dp))

        // Numeric readouts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ObsidianGlassCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                Text("زاوية القبلة", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = String.format(Locale.US, "%.1f°", state.qiblaBearingDeg),
                    style = TabularHeroCountdownStyle.copy(fontSize = TabularTimeStyle.fontSize * 1.4f),
                    color = c.goldText
                )
                Text("من الشمال الحقيقي", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
            }
            ObsidianGlassCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                Text("المسافة إلى مكة", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${state.qiblaDistanceKm.toInt()} كم",
                    style = TabularHeroCountdownStyle.copy(fontSize = TabularTimeStyle.fontSize * 1.4f),
                    color = c.tealText
                )
                Text("مسافة فلكية مباشرة", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
            }
        }

        if (reading.hasSensor && reading.accuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.warningContainer)
                    .border(1.dp, c.warning.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = NidaaIcons.WarningTriangle,
                    contentDescription = null,
                    tint = c.warning,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "دقة المستشعر منخفضة — حرّك الهاتف في الهواء على شكل الرقم 8 بعيدًا عن المعادن للمعايرة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textPrimary
                )
            }
        }
    }
}
