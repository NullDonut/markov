package com.markov.toolbox.tools

import android.Manifest
import android.content.ClipData
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.markov.toolbox.ui.ToolScaffold

// ---------------------------------------------------------------------------
// Colour picker
// ---------------------------------------------------------------------------

@Composable
fun ColorPickerScreen(onBack: () -> Unit) {
    var red by remember { mutableStateOf(200f) }
    var green by remember { mutableStateOf(120f) }
    var blue by remember { mutableStateOf(60f) }
    val context = LocalContext.current
    val clipboardManager = remember {
        context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    }

    val color = Color(red = red / 255f, green = green / 255f, blue = blue / 255f)
    val hex = String.format("#%02X%02X%02X", red.toInt(), green.toInt(), blue.toInt())

    ToolScaffold(title = "Colour", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(
                    modifier = Modifier
                        .size(72.dp)
                        .background(color, CircleShape)
                ) {}
                Column {
                    Text(hex, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        "rgb(${red.toInt()}, ${green.toInt()}, ${blue.toInt()})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            ChannelSlider("Red", red) { red = it }
            ChannelSlider("Green", green) { green = it }
            ChannelSlider("Blue", blue) { blue = it }

            Button(onClick = { clipboardManager.setPrimaryClip(ClipData.newPlainText("Markov", hex)) }) { Text("Copy $hex") }
        }
    }
}

@Composable
private fun ChannelSlider(label: String, value: Float, onChange: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            "$label ${value.toInt()}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Slider(value = value, onValueChange = onChange, valueRange = 0f..255f)
    }
}

// ---------------------------------------------------------------------------
// Device information
// ---------------------------------------------------------------------------

private fun collectDeviceInfo(context: Context): List<Pair<String, String>> {
    val items = mutableListOf<Pair<String, String>>()
    items += "Manufacturer" to Build.MANUFACTURER
    items += "Model" to Build.MODEL
    items += "Device" to Build.DEVICE
    items += "Android" to Build.VERSION.RELEASE
    items += "API level" to Build.VERSION.SDK_INT.toString()

    val battery = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    val level = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    items += "Battery" to if (level in 0..100) "$level%" else "Unknown"

    val metrics = context.resources.displayMetrics
    items += "Screen" to "${metrics.widthPixels} × ${metrics.heightPixels} px"
    items += "Density" to "${metrics.densityDpi} dpi"

    val connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val capabilities = connectivity.activeNetwork?.let { connectivity.getNetworkCapabilities(it) }
    val transport = when {
        capabilities == null -> "None"
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> "Bluetooth"
        else -> "Other"
    }
    items += "Network" to transport
    return items
}

@Composable
fun DeviceInfoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val info = remember { collectDeviceInfo(context) }

    ToolScaffold(title = "Device", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            info.forEach { (label, value) ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Torch
// ---------------------------------------------------------------------------

@Composable
fun FlashlightScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val cameraManager = remember {
        context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    }
    val torchId = remember {
        runCatching {
            cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }
    var on by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching { torchId?.let { cameraManager.setTorchMode(it, true) } }
                .onSuccess { on = true }
                .onFailure { error = it.message }
        } else {
            error = "Camera permission is needed for the torch."
        }
    }

    val currentOn = rememberUpdatedState(on)
    DisposableEffect(Unit) {
        onDispose {
            if (currentOn.value) {
                runCatching { torchId?.let { cameraManager.setTorchMode(it, false) } }
            }
        }
    }

    ToolScaffold(title = "Torch", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (torchId == null) {
                Text(
                    text = "This device has no accessible flash.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Button(
                    onClick = {
                        if (on) {
                            runCatching { cameraManager.setTorchMode(torchId, false) }
                                .onSuccess { on = false }
                                .onFailure { error = it.message }
                        } else {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                runCatching { cameraManager.setTorchMode(torchId, true) }
                                    .onSuccess { on = true; error = null }
                                    .onFailure { error = it.message }
                            } else {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }
                    }
                ) {
                    Text(if (on) "Turn off" else "Turn on")
                }
                Text(
                    text = if (on) "Torch is on" else "Torch is off",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// File inspector (Storage Access Framework)
// ---------------------------------------------------------------------------

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val units = listOf("KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var unitIndex = -1
    while (value >= 1024 && unitIndex < units.lastIndex) {
        value /= 1024
        unitIndex++
    }
    return String.format("%.1f %s", value, units[unitIndex])
}

private fun describeFile(context: Context, uri: Uri): List<Pair<String, String>> {
    val resolver = context.contentResolver
    var name = uri.lastPathSegment ?: "Unknown"
    var size = -1L
    runCatching {
        resolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIndex >= 0) name = cursor.getString(nameIndex) ?: name
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) size = cursor.getLong(sizeIndex)
            }
        }
    }
    val mime = resolver.getType(uri) ?: "unknown"
    return listOf(
        "Name" to name,
        "Size" to if (size >= 0) formatBytes(size) else "Unknown",
        "Type" to mime,
        "URI" to uri.toString()
    )
}

@Composable
fun FileToolsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var info by remember { mutableStateOf<List<Pair<String, String>>?>(null) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            info = runCatching { describeFile(context, uri) }
                .getOrElse { listOf("Error" to (it.message ?: "Could not read file")) }
        }
    }

    ToolScaffold(title = "Files", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(onClick = { launcher.launch(arrayOf("*/*")) }) {
                Text("Choose a file")
            }
            info?.forEach { (label, value) ->
                Column {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        value,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}