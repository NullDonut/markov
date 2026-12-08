package com.markov.toolbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import com.markov.toolbox.home.HomeScreen
import com.markov.toolbox.tools.CalculatorScreen
import com.markov.toolbox.tools.ClipboardScreen
import com.markov.toolbox.tools.ColorPickerScreen
import com.markov.toolbox.tools.ComingSoonScreen
import com.markov.toolbox.tools.CompassScreen
import com.markov.toolbox.tools.DeviceInfoScreen
import com.markov.toolbox.tools.FileToolsScreen
import com.markov.toolbox.tools.FlashlightScreen
import com.markov.toolbox.tools.LevelScreen
import com.markov.toolbox.tools.NotesScreen
import com.markov.toolbox.tools.ProtractorScreen
import com.markov.toolbox.tools.QrGenerateScreen
import com.markov.toolbox.tools.RulerScreen
import com.markov.toolbox.tools.SensorsScreen
import com.markov.toolbox.tools.SoundMeterScreen
import com.markov.toolbox.tools.TextToolsScreen
import com.markov.toolbox.tools.UnitConverterScreen
import com.markov.toolbox.ui.theme.MarkovTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarkovTheme {
                val context = LocalContext.current
                val prefs = remember {
                    context.getSharedPreferences("markov_state", MODE_PRIVATE)
                }
                var lastUsedName by rememberSaveable {
                    mutableStateOf(prefs.getString("last_used", "") ?: "")
                }
                var openName by rememberSaveable { mutableStateOf("") }
                val openTool = if (openName.isEmpty()) {
                    null
                } else {
                    runCatching { ToolId.valueOf(openName) }.getOrNull()
                }

                BackHandler(enabled = openTool != null) { openName = "" }

                val motion = MaterialTheme.motionScheme
                val expressiveMotion = remember { MotionScheme.expressive() }
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AnimatedContent(
                        targetState = openTool,
                        transitionSpec = {
                            val spatial = expressiveMotion.defaultSpatialSpec<IntOffset>()
                            val enter = fadeIn(
                                animationSpec = motion.defaultEffectsSpec<Float>()
                            ) + slideInHorizontally(animationSpec = spatial) { it / 8 }
                            val exit = fadeOut(
                                animationSpec = motion.fastEffectsSpec<Float>()
                            ) + slideOutHorizontally(animationSpec = spatial) { -it / 8 }
                            enter togetherWith exit
                        },
                        label = "screen"
                    ) { tool ->
                        if (tool == null) {
                            HomeScreen(
                                lastUsed = if (lastUsedName.isEmpty()) {
                                    null
                                } else {
                                    runCatching { ToolId.valueOf(lastUsedName) }.getOrNull()
                                },
                                onOpen = { id ->
                                    openName = id.name
                                    lastUsedName = id.name
                                    prefs.edit().putString("last_used", id.name).apply()
                                }
                            )
                        } else {
                            ToolHost(tool, onBack = { openName = "" })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolHost(tool: ToolId, onBack: () -> Unit) {
    when (tool) {
        ToolId.CALCULATOR -> CalculatorScreen(onBack)
        ToolId.UNIT_CONVERTER -> UnitConverterScreen(onBack)
        ToolId.TEXT_TOOLS -> TextToolsScreen(onBack)
        ToolId.CLIPBOARD -> ClipboardScreen(onBack)
        ToolId.NOTES -> NotesScreen(onBack)
        ToolId.QR_GENERATE -> QrGenerateScreen(onBack)
        ToolId.QR_SCAN -> ComingSoonScreen(
            title = "Scan code",
            icon = ToolCatalog.first { it.id == ToolId.QR_SCAN }.icon,
            onBack = onBack
        )
        ToolId.MAGNIFIER -> ComingSoonScreen(
            title = "Magnifier",
            icon = ToolCatalog.first { it.id == ToolId.MAGNIFIER }.icon,
            onBack = onBack
        )
        ToolId.RULER -> RulerScreen(onBack)
        ToolId.PROTRACTOR -> ProtractorScreen(onBack)
        ToolId.LEVEL -> LevelScreen(onBack)
        ToolId.COMPASS -> CompassScreen(onBack)
        ToolId.SENSORS -> SensorsScreen(onBack)
        ToolId.SOUND_METER -> SoundMeterScreen(onBack)
        ToolId.COLOR_PICKER -> ColorPickerScreen(onBack)
        ToolId.DEVICE_INFO -> DeviceInfoScreen(onBack)
        ToolId.FLASHLIGHT -> FlashlightScreen(onBack)
        ToolId.FILE_TOOLS -> FileToolsScreen(onBack)
    }
}