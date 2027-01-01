package ly.nidaa.app.ui.qibla

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class CompassReading(
    val azimuthDegrees: Float = 0f,
    val pitchDegrees: Float = 0f,
    val rollDegrees: Float = 0f,
    val accuracy: Int = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM,
    val hasSensor: Boolean = true
)

/**
 * Smooth damped offline compass controller using TYPE_ROTATION_VECTOR (with accelerometer +
 * magnetometer fallback), GeomagneticField true-north declination correction, and sin/cos
 * exponential low-pass filtering eliminating 0°/360° wrap jumps.
 */
class CompassSensorController(
    context: Context,
    private val latitude: Double,
    private val longitude: Double,
    private val onReading: (CompassReading) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val declinationDeg: Float = runCatching {
        GeomagneticField(
            latitude.toFloat(),
            longitude.toFloat(),
            100f,
            System.currentTimeMillis()
        ).declination
    }.getOrDefault(0f)

    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private val lastAccel = FloatArray(3)
    private val lastMag = FloatArray(3)
    private var hasAccel = false
    private var hasMag = false

    private var filteredSin = 0.0
    private var filteredCos = 1.0
    private var filteredPitch = 0f
    private var filteredRoll = 0f
    private var initialized = false
    private var currentAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM

    fun start() {
        val sm = sensorManager ?: run {
            onReading(CompassReading(hasSensor = false))
            return
        }
        if (rotationSensor != null) {
            sm.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_GAME)
        } else if (accelSensor != null && magSensor != null) {
            sm.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_GAME)
            sm.registerListener(this, magSensor, SensorManager.SENSOR_DELAY_GAME)
        } else {
            onReading(CompassReading(hasSensor = false))
        }
    }

    fun stop() {
        runCatching { sensorManager?.unregisterListener(this) }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                emitFromMatrix()
            }
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, lastAccel, 0, 3)
                hasAccel = true
                if (hasMag && SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMag)) {
                    emitFromMatrix()
                }
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, lastMag, 0, 3)
                hasMag = true
                if (hasAccel && SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMag)) {
                    emitFromMatrix()
                }
            }
        }
    }

    private fun emitFromMatrix() {
        SensorManager.getOrientation(rotationMatrix, orientationAngles)
        val magneticAzimuthDeg = Math.toDegrees(orientationAngles[0].toDouble())
        val trueAzimuthRad = ((magneticAzimuthDeg + declinationDeg + 360.0) % 360.0) * (PI / 180.0)
        val rawPitch = Math.toDegrees(orientationAngles[1].toDouble()).toFloat()
        val rawRoll = Math.toDegrees(orientationAngles[2].toDouble()).toFloat()

        val alpha = 0.14
        if (!initialized) {
            filteredSin = sin(trueAzimuthRad)
            filteredCos = cos(trueAzimuthRad)
            filteredPitch = rawPitch
            filteredRoll = rawRoll
            initialized = true
        } else {
            filteredSin = filteredSin * (1.0 - alpha) + sin(trueAzimuthRad) * alpha
            filteredCos = filteredCos * (1.0 - alpha) + cos(trueAzimuthRad) * alpha
            filteredPitch = filteredPitch * 0.85f + rawPitch * 0.15f
            filteredRoll = filteredRoll * 0.85f + rawRoll * 0.15f
        }

        val smoothedAzimuth = ((Math.toDegrees(atan2(filteredSin, filteredCos)) + 360.0) % 360.0).toFloat()
        onReading(
            CompassReading(
                azimuthDegrees = smoothedAzimuth,
                pitchDegrees = filteredPitch,
                rollDegrees = filteredRoll,
                accuracy = currentAccuracy,
                hasSensor = true
            )
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        currentAccuracy = accuracy
    }
}
