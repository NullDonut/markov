package com.markov.toolbox

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.VerticalAlignCenter
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.ui.graphics.vector.ImageVector

enum class ToolId {
    RULER, LEVEL, COMPASS, PROTRACTOR, MAGNIFIER,
    QR_SCAN, QR_GENERATE, UNIT_CONVERTER, CALCULATOR, COLOR_PICKER,
    NOTES, CLIPBOARD, TEXT_TOOLS, FILE_TOOLS,
    FLASHLIGHT, SOUND_METER, SENSORS, DEVICE_INFO
}

enum class ToolCategory(val label: String) {
    MEASURE("Measure & orient"),
    SCAN("Scan & convert"),
    TEXT("Text & files"),
    DEVICE("Device")
}

data class ToolEntry(
    val id: ToolId,
    val title: String,
    val category: ToolCategory,
    val icon: ImageVector,
    val summary: String,
    val ready: Boolean = true
)

val ToolCatalog: List<ToolEntry> = listOf(
    ToolEntry(ToolId.RULER, "Ruler", ToolCategory.MEASURE, Icons.Outlined.Straighten, "On-screen cm and inch scale"),
    ToolEntry(ToolId.LEVEL, "Level", ToolCategory.MEASURE, Icons.Outlined.VerticalAlignCenter, "Bubble level from the accelerometer"),
    ToolEntry(ToolId.COMPASS, "Compass", ToolCategory.MEASURE, Icons.Outlined.Explore, "Heading from the magnetometer"),
    ToolEntry(ToolId.PROTRACTOR, "Protractor", ToolCategory.MEASURE, Icons.Outlined.Architecture, "Measure an angle on screen"),
    ToolEntry(ToolId.MAGNIFIER, "Magnifier", ToolCategory.MEASURE, Icons.Outlined.ZoomIn, "Camera loupe with zoom", ready = false),

    ToolEntry(ToolId.QR_SCAN, "Scan code", ToolCategory.SCAN, Icons.Outlined.QrCodeScanner, "Read a QR or barcode", ready = false),
    ToolEntry(ToolId.QR_GENERATE, "Make QR", ToolCategory.SCAN, Icons.Outlined.QrCode2, "Turn text into a QR code"),
    ToolEntry(ToolId.UNIT_CONVERTER, "Units", ToolCategory.SCAN, Icons.Outlined.SwapHoriz, "Convert between common units"),
    ToolEntry(ToolId.CALCULATOR, "Calculator", ToolCategory.SCAN, Icons.Outlined.Calculate, "Quick expression calculator"),
    ToolEntry(ToolId.COLOR_PICKER, "Colour", ToolCategory.SCAN, Icons.Outlined.Palette, "Pick and copy a colour"),

    ToolEntry(ToolId.NOTES, "Notes", ToolCategory.TEXT, Icons.Outlined.NoteAlt, "Keep short notes on device"),
    ToolEntry(ToolId.CLIPBOARD, "Clipboard", ToolCategory.TEXT, Icons.Outlined.ContentPaste, "Copy and paste text"),
    ToolEntry(ToolId.TEXT_TOOLS, "Text tools", ToolCategory.TEXT, Icons.Outlined.TextFields, "Count and transform text"),
    ToolEntry(ToolId.FILE_TOOLS, "Files", ToolCategory.TEXT, Icons.Outlined.Folder, "Inspect a chosen file"),

    ToolEntry(ToolId.FLASHLIGHT, "Torch", ToolCategory.DEVICE, Icons.Outlined.FlashlightOn, "Camera flash as a torch"),
    ToolEntry(ToolId.SOUND_METER, "Sound", ToolCategory.DEVICE, Icons.Outlined.GraphicEq, "Rough sound level meter"),
    ToolEntry(ToolId.SENSORS, "Sensors", ToolCategory.DEVICE, Icons.Outlined.Sensors, "Live sensor readouts"),
    ToolEntry(ToolId.DEVICE_INFO, "Device", ToolCategory.DEVICE, Icons.Outlined.Info, "System and hardware info")
)

fun toolsByCategory(): List<Pair<String, List<ToolEntry>>> = listOf(
    ToolCategory.MEASURE.label to ToolCatalog.filter { it.category == ToolCategory.MEASURE },
    ToolCategory.SCAN.label to ToolCatalog.filter { it.category == ToolCategory.SCAN },
    "Text, files & device" to ToolCatalog.filter {
        it.category == ToolCategory.TEXT || it.category == ToolCategory.DEVICE
    }
)

fun ToolEntry.bySearch(query: String): Boolean {
    if (query.isBlank()) return true
    val q = query.trim()
    return title.contains(q, ignoreCase = true) || summary.contains(q, ignoreCase = true)
}