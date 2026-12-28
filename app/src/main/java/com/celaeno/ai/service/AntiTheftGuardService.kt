package com.celaeno.ai.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import com.celaeno.ai.MainActivity
import com.celaeno.ai.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * MAX-inspired Anti-Theft Guard foreground service:
 * Monitors sharp phone movement (accelerometer) and charger unplug events,
 * triggering a loud alarm ringtone until disarmed.
 */
class AntiTheftGuardService : Service(), SensorEventListener {

    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var ringtone: Ringtone? = null
    private var armedAtMs = 0L
    private var lastAccelMag = SensorManager.GRAVITY_EARTH
    private var powerReceiverRegistered = false

    private val powerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_POWER_DISCONNECTED && _isArmedFlow.value) {
                triggerAlarm("charger unplugged")
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                disarm()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                arm()
                return START_STICKY
            }
            else -> return START_NOT_STICKY
        }
    }

    private fun arm() {
        armedAtMs = SystemClock.elapsedRealtime()
        _isArmedFlow.value = true
        _isAlarmingFlow.value = false
        _lastReasonFlow.value = "guard armed · monitoring motion & charger"

        startForeground(NOTIFICATION_ID, buildNotification("anti-theft guard armed"))

        val sm = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        sensorManager = sm
        accelerometer = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        accelerometer?.let {
            sm.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        if (!powerReceiverRegistered) {
            val filter = IntentFilter(Intent.ACTION_POWER_DISCONNECTED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(powerReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(powerReceiver, filter)
            }
            powerReceiverRegistered = true
        }
    }

    private fun disarm() {
        _isArmedFlow.value = false
        _isAlarmingFlow.value = false
        _lastReasonFlow.value = "guard disarmed"
        stopAlarmSound()
        runCatching { sensorManager?.unregisterListener(this) }
        if (powerReceiverRegistered) {
            runCatching { unregisterReceiver(powerReceiver) }
            powerReceiverRegistered = false
        }
    }

    private fun triggerAlarm(reason: String) {
        if (_isAlarmingFlow.value) return
        _isAlarmingFlow.value = true
        _lastReasonFlow.value = "ALERT: $reason"

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification("ALERT: $reason — tap stop"))

        runCatching {
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            val rt = RingtoneManager.getRingtone(applicationContext, alarmUri)
            rt.audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                rt.isLooping = true
            }
            rt.play()
            ringtone = rt
        }
    }

    private fun stopAlarmSound() {
        runCatching { ringtone?.stop() }
        ringtone = null
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (!_isArmedFlow.value || event == null) return
        // Give the user 3 seconds after arming to set the phone down.
        if (SystemClock.elapsedRealtime() - armedAtMs < ARM_GRACE_MS) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val mag = sqrt(x * x + y * y + z * z)
        val delta = abs(mag - lastAccelMag)
        lastAccelMag = mag

        if (delta > MOTION_THRESHOLD) {
            triggerAlarm("motion detected")
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroy() {
        disarm()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(text: String): Notification {
        val openPending = PendingIntent.getActivity(
            this,
            21,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopPending = PendingIntent.getService(
            this,
            22,
            Intent(this, AntiTheftGuardService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(text)
            .setContentIntent(openPending)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(0, "Stop Guard", stopPending)
            .build()
    }

    private fun ensureChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            val ch = NotificationChannel(
                CHANNEL_ID,
                "celaeno.ai anti-theft guard",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                setShowBadge(true)
            }
            nm.createNotificationChannel(ch)
        }
    }

    companion object {
        private const val CHANNEL_ID = "celaeno_antitheft_channel"
        private const val NOTIFICATION_ID = 1003
        private const val ARM_GRACE_MS = 3_000L
        private const val MOTION_THRESHOLD = 4.2f

        const val ACTION_START = "com.celaeno.ai.GUARD_START"
        const val ACTION_STOP = "com.celaeno.ai.GUARD_STOP"

        private val _isArmedFlow = MutableStateFlow(false)
        val isArmedFlow: StateFlow<Boolean> = _isArmedFlow.asStateFlow()

        private val _isAlarmingFlow = MutableStateFlow(false)
        val isAlarmingFlow: StateFlow<Boolean> = _isAlarmingFlow.asStateFlow()

        private val _lastReasonFlow = MutableStateFlow("guard inactive")
        val lastReasonFlow: StateFlow<String> = _lastReasonFlow.asStateFlow()

        fun start(context: Context) {
            val intent = Intent(context, AntiTheftGuardService::class.java).apply {
                action = ACTION_START
            }
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, AntiTheftGuardService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.startService(intent) }
        }
    }
}
