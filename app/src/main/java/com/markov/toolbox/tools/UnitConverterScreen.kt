package com.markov.toolbox.tools

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.markov.toolbox.ui.ToolScaffold
import kotlin.math.abs

private data class Unit(val name: String, val factor: Double)

private data class UCategory(
    val name: String,
    val units: List<Unit>,
    val temperature: Boolean = false
)

private val categories = listOf(
    UCategory(
        "Length",
        listOf(
            Unit("mm", 0.001), Unit("cm", 0.01), Unit("m", 1.0), Unit("km", 1000.0),
            Unit("in", 0.0254), Unit("ft", 0.3048), Unit("mi", 1609.344)
        )
    ),
    UCategory(
        "Mass",
        listOf(
            Unit("mg", 0.001), Unit("g", 1.0), Unit("kg", 1000.0),
            Unit("oz", 28.3495), Unit("lb", 453.592)
        )
    ),
    UCategory(
        "Data",
        listOf(
            Unit("B", 1.0), Unit("KB", 1024.0), Unit("MB", 1048576.0),
            Unit("GB", 1073741824.0), Unit("TB", 1099511627776.0)
        )
    ),
    UCategory(
        "Volume",
        listOf(
            Unit("ml", 0.001), Unit("L", 1.0), Unit("cup", 0.236588),
            Unit("pint", 0.473176), Unit("gallon", 3.78541)
        )
    ),
    UCategory(
        "Temp",
        listOf(Unit("°C", 1.0), Unit("°F", 1.0), Unit("K", 1.0)),
        temperature = true
    )
)

private fun convert(category: UCategory, from: String, to: String, value: Double): Double {
    if (category.temperature) {
        val celsius = when (from) {
            "°F" -> (value - 32.0) * 5.0 / 9.0
            "K" -> value - 273.15
            else -> value
        }
        return when (to) {
            "°F" -> celsius * 9.0 / 5.0 + 32.0
            "K" -> celsius + 273.15
            else -> celsius
        }
    }
    val f = category.units.first { it.name == from }.factor
    val t = category.units.first { it.name == to }.factor
    return value * f / t
}

private fun pretty(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "-"
    val rounded = Math.round(value * 1_000_000.0) / 1_000_000.0
    return if (abs(rounded - rounded.toLong()) < 1e-9) rounded.toLong().toString() else rounded.toString()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen(onBack: () -> Unit) {
    var categoryIndex by remember { mutableStateOf(0) }
    val category = categories[categoryIndex]
    var from by remember { mutableStateOf(category.units[0].name) }
    var to by remember { mutableStateOf(category.units.getOrElse(1) { category.units[0] }.name) }
    var input by remember { mutableStateOf("1") }

    ToolScaffold(title = "Units", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEachIndexed { index, cat ->
                    FilterChip(
                        selected = index == categoryIndex,
                        onClick = {
                            categoryIndex = index
                            from = cat.units[0].name
                            to = cat.units.getOrElse(1) { cat.units[0] }.name
                        },
                        label = { Text(cat.name) }
                    )
                }
            }

            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Value") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            UnitMenu(
                label = "From",
                selected = from,
                options = category.units.map { it.name },
                onSelect = { from = it }
            )
            UnitMenu(
                label = "To",
                selected = to,
                options = category.units.map { it.name },
                onSelect = { to = it }
            )

            val value = input.toDoubleOrNull()
            val result = if (value == null) "-" else pretty(convert(category, from, to, value))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Result", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "$result ${to}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun UnitMenu(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(selected)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}