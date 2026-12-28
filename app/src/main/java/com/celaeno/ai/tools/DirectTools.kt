package com.celaeno.ai.tools

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import android.provider.AlarmClock
import android.provider.ContactsContract
import android.provider.Settings
import android.view.KeyEvent
import androidx.core.content.ContextCompat
import com.google.gson.JsonObject
import kotlinx.coroutines.runBlocking

/**
 * Direct system/app tools that bypass UI tapping whenever possible.
 */
class DirectTools(private val context: Context) {

    private val calledContacts = HashSet<String>()

    fun openApp(appName: String): JsonObject {
        val query = appName.trim()
        if (query.isEmpty()) return fail("invalid_arg", "app_name is required.")
        if (BlockedApps.isBlockedAppOrPackage(null, query)) {
            return fail("blocked_app", "Opening banking, payment, wallet, or password apps is blocked.")
        }

        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val candidates = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)

        val matched = candidates.firstOrNull { ri ->
            val label = ri.loadLabel(pm)?.toString().orEmpty()
            label.equals(query, ignoreCase = true)
        } ?: candidates.firstOrNull { ri ->
            val label = ri.loadLabel(pm)?.toString().orEmpty()
            label.contains(query, ignoreCase = true)
        } ?: return fail("app_not_found", "No launcher app matching '$query'.")

        val pkg = matched.activityInfo.packageName
        if (BlockedApps.isBlockedAppOrPackage(pkg, matched.loadLabel(pm)?.toString())) {
            return fail("blocked_app", "Sensitive financial or credential app is blocked.")
        }

        val launch = pm.getLaunchIntentForPackage(pkg)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: return fail("launch_failed", "App '$query' has no launch intent.")

        return runCatching {
            context.startActivity(launch)
            ok("Opened ${matched.loadLabel(pm)}", mapOf("package" to pkg))
        }.getOrElse {
            fail("launch_failed", it.message ?: "Failed to launch app.")
        }
    }

    fun openUrl(url: String): JsonObject {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return fail("invalid_arg", "url is required.")
        val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            ok("Opened URL", mapOf("url" to normalized))
        }.getOrElse {
            fail("open_url_failed", it.message ?: "Could not open URL.")
        }
    }

    fun mediaControl(action: String): JsonObject {
        val keyCode = when (action.lowercase().trim()) {
            "play" -> KeyEvent.KEYCODE_MEDIA_PLAY
            "pause" -> KeyEvent.KEYCODE_MEDIA_PAUSE
            "play_pause", "toggle" -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
            "next", "skip" -> KeyEvent.KEYCODE_MEDIA_NEXT
            "previous", "prev", "back" -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
            "stop" -> KeyEvent.KEYCODE_MEDIA_STOP
            else -> return fail("invalid_action", "Unknown media action: $action")
        }
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val eventTime = SystemClock.uptimeMillis()
        audioManager.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0))
        audioManager.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0))
        return ok("Media $action sent")
    }

    fun setVolume(percent: Int?, direction: String?): JsonObject {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val stream = AudioManager.STREAM_MUSIC
        val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)

        when {
            percent != null -> {
                val clamped = percent.coerceIn(0, 100)
                val target = ((clamped / 100f) * max).toInt().coerceIn(0, max)
                am.setStreamVolume(stream, target, 0)
            }
            direction.equals("up", ignoreCase = true) -> {
                am.adjustStreamVolume(stream, AudioManager.ADJUST_RAISE, 0)
            }
            direction.equals("down", ignoreCase = true) -> {
                am.adjustStreamVolume(stream, AudioManager.ADJUST_LOWER, 0)
            }
            direction.equals("mute", ignoreCase = true) -> {
                am.adjustStreamVolume(stream, AudioManager.ADJUST_MUTE, 0)
            }
            direction.equals("unmute", ignoreCase = true) -> {
                am.adjustStreamVolume(stream, AudioManager.ADJUST_UNMUTE, 0)
            }
            else -> return fail("invalid_arg", "Provide percent or direction (up/down/mute/unmute).")
        }
        val nowPct = ((am.getStreamVolume(stream).toFloat() / max) * 100).toInt()
        return ok("Media volume is $nowPct%", mapOf("percent" to nowPct.toString()))
    }

    fun setFlashlight(on: Boolean): JsonObject {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        return runCatching {
            val cameraId = cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return fail("no_flash", "No flashlight hardware available.")
            cm.setTorchMode(cameraId, on)
            ok(if (on) "Flashlight on" else "Flashlight off")
        }.getOrElse {
            fail("flashlight_failed", it.message ?: "Could not toggle flashlight.")
        }
    }

    fun setAlarm(hour: Int, minute: Int, label: String?): JsonObject {
        if (hour !in 0..23 || minute !in 0..59) {
            return fail("invalid_time", "Hour must be 0..23 and minute 0..59.")
        }
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            putExtra(AlarmClock.EXTRA_SKIP_UI, true)
            if (!label.isNullOrBlank()) {
                putExtra(AlarmClock.EXTRA_MESSAGE, label.trim())
            }
        }
        return runCatching {
            context.startActivity(intent)
            ok("Alarm set for %02d:%02d".format(hour, minute))
        }.getOrElse {
            fail("alarm_failed", it.message ?: "Could not set alarm.")
        }
    }

    fun setTimer(seconds: Int, label: String?): JsonObject {
        if (seconds <= 0) return fail("invalid_duration", "Timer seconds must be positive.")
        val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(AlarmClock.EXTRA_LENGTH, seconds)
            putExtra(AlarmClock.EXTRA_SKIP_UI, true)
            if (!label.isNullOrBlank()) {
                putExtra(AlarmClock.EXTRA_MESSAGE, label.trim())
            }
        }
        return runCatching {
            context.startActivity(intent)
            ok("Timer started for $seconds seconds")
        }.getOrElse {
            fail("timer_failed", it.message ?: "Could not set timer.")
        }
    }

    fun callContact(name: String, userConfirmed: Boolean, speaker: Boolean = false): JsonObject {
        val query = name.trim()
        if (query.isEmpty()) return fail("invalid_arg", "Contact name or number is required.")

        val granted = runBlocking {
            PermissionProxyActivity.ensurePermissions(
                context,
                arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.CALL_PHONE)
            )
        }
        if (!granted) {
            return fail("permission_denied", "Contacts or call permission was denied.")
        }

        val resolvedNumber = resolveContactPhone(query) ?: query.takeIf {
            it.any(Char::isDigit)
        } ?: return fail("contact_not_found", "No contact found matching '$query'.")

        val key = resolvedNumber.filter { it.isDigit() || it == '+' }
        if (key !in calledContacts && !userConfirmed) {
            return fail(
                "needs_confirmation",
                "Ask the user to confirm calling $query before passing user_confirmed=true."
            )
        }
        calledContacts.add(key)

        val hasCallPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED

        if (speaker) {
            runCatching {
                val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                am.mode = AudioManager.MODE_IN_COMMUNICATION
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = true
            }
        }

        val intent = Intent(
            if (hasCallPermission) Intent.ACTION_CALL else Intent.ACTION_DIAL,
            Uri.parse("tel:$resolvedNumber")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            ok(if (speaker) "Calling $query on speaker" else "Calling $query")
        }.getOrElse {
            fail("call_failed", it.message ?: "Could not place call.")
        }
    }

    fun checkBattery(): JsonObject {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) (level * 100 / scale) else -1
        val state = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "charging"
            BatteryManager.BATTERY_STATUS_FULL -> "full"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "discharging"
            else -> "unknown"
        }
        return ok("Battery is $pct% ($state)", mapOf("percent" to "$pct", "status" to state))
    }

    fun openSystemPanel(target: String): JsonObject {
        val action = when (target.lowercase().trim()) {
            "wifi", "internet" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Settings.Panel.ACTION_INTERNET_CONNECTIVITY
            } else {
                Settings.ACTION_WIFI_SETTINGS
            }
            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "brightness", "display" -> Settings.ACTION_DISPLAY_SETTINGS
            "sound", "volume" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Settings.Panel.ACTION_VOLUME
            } else {
                Settings.ACTION_SOUND_SETTINGS
            }
            "airplane" -> Settings.ACTION_AIRPLANE_MODE_SETTINGS
            "battery" -> Settings.ACTION_BATTERY_SAVER_SETTINGS
            "location" -> Settings.ACTION_LOCATION_SOURCE_SETTINGS
            else -> Settings.ACTION_SETTINGS
        }
        val intent = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        return runCatching {
            context.startActivity(intent)
            ok("Opened $target settings")
        }.getOrElse {
            fail("settings_failed", it.message ?: "Could not open $target settings.")
        }
    }

    fun webSearch(query: String): JsonObject {
        val q = query.trim()
        if (q.isEmpty()) return fail("invalid_arg", "Search query is required.")
        val url = "https://www.google.com/search?q=${Uri.encode(q)}"
        return openUrl(url)
    }

    fun sendSms(contactOrNumber: String, message: String): JsonObject {
        val target = contactOrNumber.trim()
        if (target.isEmpty()) return fail("invalid_arg", "Recipient is required.")
        val resolved = if (target.any(Char::isDigit)) {
            target
        } else {
            resolveContactPhone(target) ?: return fail("contact_not_found", "No contact matching '$target'.")
        }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$resolved")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra("sms_body", message)
        }
        return runCatching {
            context.startActivity(intent)
            ok("Opened SMS composer for $target")
        }.getOrElse {
            fail("sms_failed", it.message ?: "Could not open SMS app.")
        }
    }

    fun sendWhatsApp(contactOrNumber: String, message: String): JsonObject {
        val target = contactOrNumber.trim()
        val digits = if (target.any(Char::isDigit)) {
            target.filter { it.isDigit() }
        } else {
            resolveContactPhone(target)?.filter { it.isDigit() }.orEmpty()
        }
        val url = if (digits.isNotBlank()) {
            "https://api.whatsapp.com/send?phone=$digits&text=${Uri.encode(message)}"
        } else {
            "https://api.whatsapp.com/send?text=${Uri.encode(message)}"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            setPackage("com.whatsapp")
        }
        return runCatching {
            context.startActivity(intent)
            ok("Opened WhatsApp draft for ${target.ifBlank { "contact" }}")
        }.recoverCatching {
            openUrl(url)
            ok("Opened WhatsApp link")
        }.getOrElse {
            fail("whatsapp_failed", it.message ?: "Could not open WhatsApp.")
        }
    }

    fun openSosDialer(sosName: String, sosNumber: String): JsonObject {
        val num = sosNumber.trim().ifBlank { "112" }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$num")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            ok("Opened SOS dialer for ${sosName.ifBlank { num }}")
        }.getOrElse {
            fail("sos_failed", it.message ?: "Could not open dialer.")
        }
    }

    private fun resolveContactPhone(query: String): String? {
        val cursor = context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            ),
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?",
            arrayOf("%$query%"),
            null
        ) ?: return null

        cursor.use { c ->
            while (c.moveToNext()) {
                val number = c.getString(1)?.trim()
                if (!number.isNullOrBlank()) return number
            }
        }
        return null
    }

    private fun ok(message: String, extras: Map<String, String> = emptyMap()): JsonObject {
        return JsonObject().apply {
            addProperty("ok", true)
            addProperty("message", message)
            for ((k, v) in extras) addProperty(k, v)
        }
    }

    private fun fail(error: String, hint: String): JsonObject {
        return JsonObject().apply {
            addProperty("ok", false)
            addProperty("error", error)
            addProperty("hint", hint)
        }
    }
}
