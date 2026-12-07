package com.markov.toolbox

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.VerticalAlignCenter
import androidx.compose.material.icons.filled.ZoomIn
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
    ToolEntry(ToolId.RULER, "Ruler", ToolCategory.MEASURE, Icons.Filled.Straighten, "On-screen cm and inch scale"),
    ToolEntry(ToolId.LEVEL, "Level", ToolCategory.MEASURE, Icons.Filled.VerticalAlignCenter, "Bubble level from the accelerometer"),
    ToolEntry(ToolId.COMPASS, "Compass", ToolCategory.MEASURE, Icons.Filled.Explore, "Heading from the magnetometer"),
    ToolEntry(ToolId.PROTRACTOR, "Protractor", ToolCategory.MEASURE, Icons.Filled.Architecture, "Measure an angle on screen"),
    ToolEntry(ToolId.MAGNIFIER, "Magnifier", ToolCategory.MEASURE, Icons.Filled.ZoomIn, "Camera loupe with zoom", ready = false),

    ToolEntry(ToolId.QR_SCAN, "Scan code", ToolCategory.SCAN, Icons.Filled.QrCodeScanner, "Read a QR or barcode", ready = false),
    ToolEntry(ToolId.QR_GENERATE, "Make QR", ToolCategory.SCAN, Icons.Filled.QrCode2, "Turn text into a QR code"),
    ToolEntry(ToolId.UNIT_CONVERTER, "Units", ToolCategory.SCAN, Icons.Filled.SwapHoriz, "Convert between common units"),
    ToolEntry(ToolId.CALCULATOR, "Calculator", ToolCategory.SCAN, Icons.Filled.Calculate, "Quick expression calculator"),
    ToolEntry(ToolId.COLOR_PICKER, "Colour", ToolCategory.SCAN, Icons.Filled.Palette, "Pick and copy a colour"),

    ToolEntry(ToolId.NOTES, "Notes", ToolCategory.TEXT, Icons.Filled.NoteAlt, "Keep short notes on device"),
    ToolEntry(ToolId.CLIPBOARD, "Clipboard", ToolCategory.TEXT, Icons.Filled.ContentPaste, "Copy and paste text"),
    ToolEntry(ToolId.TEXT_TOOLS, "Text tools", ToolCategory.TEXT, Icons.Filled.TextFields, "Count and transform text"),
    ToolEntry(ToolId.FILE_TOOLS, "Files", ToolCategory.TEXT, Icons.Filled.Folder, "Inspect a chosen file"),

    ToolEntry(ToolId.FLASHLIGHT, "Torch", ToolCategory.DEVICE, Icons.Filled.FlashlightOn, "Camera flash as a torch"),
    ToolEntry(ToolId.SOUND_METER, "Sound", ToolCategory.DEVICE, Icons.Filled.GraphicEq, "Rough sound level meter"),
    ToolEntry(ToolId.SENSORS, "Sensors", ToolCategory.DEVICE, Icons.Filled.Sensors, "Live sensor readouts"),
    ToolEntry(ToolId.DEVICE_INFO, "Device", ToolCategory.DEVICE, Icons.Filled.Info, "System and hardware info")
)

fun toolsByCategory(): List<Pair<ToolCategory, List<ToolEntry>>> =
    ToolCategory.values().map { category ->
        category to ToolCatalog.filter { it.category == category }
    }

fun ToolEntry.bySearch(query: String): Boolean {
    if (query.isBlank()) return true
    val q = query.trim()
    return title.contains(q, ignoreCase = true) || summary.contains(q, ignoreCase = true)
}