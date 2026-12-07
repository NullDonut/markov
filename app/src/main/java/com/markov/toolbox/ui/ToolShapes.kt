@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.markov.toolbox.ui

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape

// One shape per tool, drawn from the M3 Expressive shape library. Kept consistent
// per tool id so the same tool always wears the same seat.
private val toolShapes = listOf(
    MaterialShapes.Cookie9Sided,
    MaterialShapes.Clover4Leaf,
    MaterialShapes.Sunny,
    MaterialShapes.SoftBurst,
    MaterialShapes.Heart,
    MaterialShapes.Gem,
    MaterialShapes.Pill
)

@Composable
fun toolShape(index: Int): Shape {
    val size = toolShapes.size
    val i = ((index % size) + size) % size
    return toolShapes[i].toShape()
}