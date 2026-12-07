package com.markov.toolbox.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.markov.toolbox.ui.ToolScaffold
import kotlin.math.abs

/**
 * Small recursive-descent evaluator: + - * / % with parentheses and unary minus.
 * Kept dependency-free so the calculator works offline with no engine.
 */
private class ExprParser(private val s: String) {
    private var i = 0

    fun parse(): Double {
        val v = parseExpression()
        skip()
        if (i < s.length) throw IllegalArgumentException("Unexpected '${s[i]}'")
        return v
    }

    private fun parseExpression(): Double {
        var v = parseTerm()
        while (true) {
            skip()
            when (peek()) {
                '+' -> { i++; v += parseTerm() }
                '-' -> { i++; v -= parseTerm() }
                else -> return v
            }
        }
    }

    private fun parseTerm(): Double {
        var v = parseFactor()
        while (true) {
            skip()
            when (peek()) {
                '*' -> { i++; v *= parseFactor() }
                '/' -> {
                    i++
                    val d = parseFactor()
                    if (d == 0.0) throw ArithmeticException("Divide by zero")
                    v /= d
                }
                '%' -> { i++; v %= parseFactor() }
                else -> return v
            }
        }
    }

    private fun parseFactor(): Double {
        skip()
        return when (peek()) {
            '-' -> { i++; -parseFactor() }
            '+' -> { i++; parseFactor() }
            '(' -> {
                i++
                val v = parseExpression()
                skip()
                if (peek() != ')') throw IllegalArgumentException("Missing )")
                i++
                v
            }
            else -> parseNumber()
        }
    }

    private fun parseNumber(): Double {
        skip()
        val start = i
        while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
        if (start == i) throw IllegalArgumentException("Number expected")
        return s.substring(start, i).toDouble()
    }

    private fun skip() { while (i < s.length && s[i] == ' ') i++ }
    private fun peek(): Char = if (i < s.length) s[i] else '\u0000'
}

private fun formatResult(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "Error"
    val rounded = Math.round(value * 1_000_000.0) / 1_000_000.0
    return if (abs(rounded - rounded.toLong()) < 1e-9) rounded.toLong().toString() else rounded.toString()
}

private fun evaluate(raw: String): String {
    val normalised = raw.replace("÷", "/").replace("×", "*").replace("−", "-")
    return try {
        formatResult(ExprParser(normalised).parse())
    } catch (e: Exception) {
        "Error"
    }
}

@Composable
fun CalculatorScreen(onBack: () -> Unit) {
    var expr by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf("") }

    ToolScaffold(title = "Calculator", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = expr.ifEmpty { "0" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = result,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }

            val rows = listOf(
                listOf("C", "(", ")", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "−"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "⌫", "=")
            )

            rows.forEach { labels ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    labels.forEach { label ->
                        val isOp = label in setOf("÷", "×", "−", "+")
                        val isEq = label == "="
                        CalcKey(
                            label = label,
                            modifier = Modifier.weight(1f),
                            container = when {
                                isEq -> MaterialTheme.colorScheme.primary
                                isOp -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            content = when {
                                isEq -> MaterialTheme.colorScheme.onPrimary
                                isOp -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            onClick = {
                                when (label) {
                                    "C" -> { expr = ""; result = "" }
                                    "⌫" -> if (expr.isNotEmpty()) expr = expr.dropLast(1)
                                    "=" -> if (expr.isNotBlank()) result = evaluate(expr)
                                    else -> expr += label
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    modifier: Modifier = Modifier,
    container: Color,
    content: Color,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.height(58.dp),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = container,
            contentColor = content
        )
    ) {
        Text(
            text = label,
            fontSize = 20.sp,
            textAlign = TextAlign.Center
        )
    }
}