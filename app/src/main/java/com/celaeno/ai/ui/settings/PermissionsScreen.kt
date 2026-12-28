package com.celaeno.ai.ui.settings

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.celaeno.ai.service.JarvisAccessibilityService
import com.celaeno.ai.ui.theme.JarvisTypography
import com.celaeno.ai.ui.theme.LocalJarvisPalette

/**
 * Full permissions hub showing live status and one-tap grant/settings buttons for
 * microphone, camera, notifications, contacts, phone calls, accessibility, battery, overlay,
 * and screen sharing.
 */
@Composable
fun PermissionsScreen(
    isScreenSharing: Boolean,
    onRequestScreenShare: () -> Unit,
    onStopScreenShare: () -> Unit,
    onOpenAccessibilityExplainer: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scrollState = rememberScrollState()

    var refreshTick by remember { mutableIntStateOf(0) }

    val singlePermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        refreshTick++
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val micOk = remember(refreshTick) { hasPerm(context, Manifest.permission.RECORD_AUDIO) }
    val camOk = remember(refreshTick) { hasPerm(context, Manifest.permission.CAMERA) }
    val notifOk = remember(refreshTick) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasPerm(context, Manifest.permission.POST_NOTIFICATIONS)
        } else {
            true
        }
    }
    val contactsOk = remember(refreshTick) { hasPerm(context, Manifest.permission.READ_CONTACTS) }
    val callOk = remember(refreshTick) { hasPerm(context, Manifest.permission.CALL_PHONE) }
    val a11yOk = remember(refreshTick) { JarvisAccessibilityService.isEnabled(context) }
    val overlayOk = remember(refreshTick) { Settings.canDrawOverlays(context) }
    val batteryOk = remember(refreshTick) {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        SettingsTopBar(title = "permissions", backLabel = "back", onBack = onBack)

        Text(
            text = "grant only the permissions you need for voice, vision, screen sharing, and phone control.",
            style = JarvisTypography.bodyLight,
            color = palette.secondary,
            modifier = Modifier.padding(bottom = 18.dp)
        )

        PermissionCard {
            PermissionRow(
                title = "microphone",
                subtitle = "voice commands & wake word",
                granted = micOk,
                actionLabel = if (micOk) "granted" else "allow"
            ) {
                if (!micOk) singlePermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                else openAppDetails(context)
            }
            HairlineDivider()
            PermissionRow(
                title = "camera",
                subtitle = "snap photos for live visual help",
                granted = camOk,
                actionLabel = if (camOk) "granted" else "allow"
            ) {
                if (!camOk) singlePermLauncher.launch(Manifest.permission.CAMERA)
                else openAppDetails(context)
            }
            HairlineDivider()
            PermissionRow(
                title = "notifications",
                subtitle = "background listening & share controls",
                granted = notifOk,
                actionLabel = if (notifOk) "granted" else "allow"
            ) {
                if (!notifOk && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    singlePermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    openAppDetails(context)
                }
            }
            HairlineDivider()
            PermissionRow(
                title = "contacts",
                subtitle = "look up people when calling by name",
                granted = contactsOk,
                actionLabel = if (contactsOk) "granted" else "allow"
            ) {
                if (!contactsOk) singlePermLauncher.launch(Manifest.permission.READ_CONTACTS)
                else openAppDetails(context)
            }
            HairlineDivider()
            PermissionRow(
                title = "phone calls",
                subtitle = "place calls directly on voice command",
                granted = callOk,
                actionLabel = if (callOk) "granted" else "allow"
            ) {
                if (!callOk) singlePermLauncher.launch(Manifest.permission.CALL_PHONE)
                else openAppDetails(context)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "special access",
            style = JarvisTypography.statusMono,
            color = palette.secondary,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        PermissionCard {
            PermissionRow(
                title = "accessibility (phone control)",
                subtitle = "read screen & tap/type/scroll by voice",
                granted = a11yOk,
                actionLabel = if (a11yOk) "on" else "setup"
            ) {
                onOpenAccessibilityExplainer()
            }
            HairlineDivider()
            PermissionRow(
                title = "screen sharing",
                subtitle = "stream screen frames to gemini live",
                granted = isScreenSharing,
                actionLabel = if (isScreenSharing) "stop" else "start"
            ) {
                if (isScreenSharing) onStopScreenShare() else onRequestScreenShare()
            }
            HairlineDivider()
            PermissionRow(
                title = "draw over apps",
                subtitle = "floating overlay permission",
                granted = overlayOk,
                actionLabel = if (overlayOk) "on" else "open"
            ) {
                runCatching {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                }
            }
            HairlineDivider()
            PermissionRow(
                title = "unrestricted battery",
                subtitle = "keep wake word active when screen is off",
                granted = batteryOk,
                actionLabel = if (batteryOk) "on" else "allow"
            ) {
                openBatterySettings(context)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun PermissionCard(content: @Composable () -> Unit) {
    val palette = LocalJarvisPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surface)
            .border(1.dp, palette.divider, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp)
    ) {
        content()
    }
}

@Composable
private fun PermissionRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    onClick: () -> Unit
) {
    val palette = LocalJarvisPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = JarvisTypography.bodyLight,
                color = palette.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = JarvisTypography.statusMono,
                color = palette.secondary
            )
        }
        Text(
            text = actionLabel,
            style = JarvisTypography.statusMono,
            color = if (granted) palette.accent else palette.primary,
            modifier = Modifier
                .padding(start = 10.dp)
                .clip(RoundedCornerShape(6.dp))
                .border(
                    1.dp,
                    if (granted) palette.accent else palette.divider,
                    RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

private fun hasPerm(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

private fun openAppDetails(context: Context) {
    runCatching {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

@SuppressLint("BatteryLife")
private fun openBatterySettings(context: Context) {
    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
        data = Uri.parse("package:${context.packageName}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
