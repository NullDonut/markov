package com.markov.toolbox.tools

import android.content.ClipData
import android.content.ClipData
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.markov.toolbox.ui.ToolScaffold
import org.json.JSONArray

// ---------------------------------------------------------------------------
// Text utilities
// ---------------------------------------------------------------------------

@Composable
fun TextToolsScreen(onBack: () -> Unit) {
    var input by remember { mutableStateOf("") }
    val output = remember { mutableStateOf("") }
    val context = LocalContext.current
    val clipboardManager = remember {
        context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    }

    val chars = input.length
    val words = if (input.isBlank()) 0 else input.trim().split(Regex("\\s+")).size
    val lines = if (input.isEmpty()) 0 else input.lines().size

    ToolScaffold(title = "Text tools", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Text") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )

            Text(
                text = "$chars chars  ·  $words words  ·  $lines lines",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TransformChip("UPPER") { output.value = input.uppercase() }
                TransformChip("lower") { output.value = input.lowercase() }
                TransformChip("Title") { output.value = input.split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } } }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TransformChip("Reverse") { output.value = input.reversed() }
                TransformChip("Trim") { output.value = input.trim() }
                TransformChip("Copy", primary = true) {
                    clipboardManager.setPrimaryClip(ClipData.newPlainText("Markov", output.value))
                }
            }

            OutlinedTextField(
                value = output.value,
                onValueChange = { output.value = it },
                label = { Text("Output") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
        }
    }
}

@Composable
private fun TransformChip(label: String, primary: Boolean = false, onClick: () -> Unit) {
    if (primary) {
        Button(onClick = onClick) { Text(label) }
    } else {
        FilledTonalButton(onClick = onClick) { Text(label) }
    }
}

// ---------------------------------------------------------------------------
// Clipboard
// ---------------------------------------------------------------------------

@Composable
fun ClipboardScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val clipManager = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager }
    var field by remember { mutableStateOf("") }
    var pasted by remember { mutableStateOf("") }

    fun readClipboard() {
        val clip = clipManager.primaryClip
        pasted = if (clip != null && clip.itemCount > 0) clip.getItemAt(0).coerceToText(context).toString() else ""
    }

    LaunchedEffect(Unit) { readClipboard() }

    ToolScaffold(title = "Clipboard", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = field,
                onValueChange = { field = it },
                label = { Text("Write to clipboard") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    clipManager.setPrimaryClip(ClipData.newPlainText("Markov", field))
                }) { Text("Copy") }
                FilledTonalButton(onClick = { readClipboard() }) { Text("Read clipboard") }
            }

            Text("Clipboard now", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = pasted.ifEmpty { "Nothing on the clipboard." },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Notes (persisted in SharedPreferences as a JSON array)
// ---------------------------------------------------------------------------

private fun loadNotes(context: Context): List<String> {
    val raw = context.getSharedPreferences("markov_notes", Context.MODE_PRIVATE)
        .getString("notes", "[]") ?: "[]"
    return try {
        val array = JSONArray(raw)
        (0 until array.length()).map { array.getString(it) }
    } catch (e: Exception) {
        emptyList()
    }
}

private fun saveNotes(context: Context, notes: List<String>) {
    val array = JSONArray()
    notes.forEach { array.put(it) }
    context.getSharedPreferences("markov_notes", Context.MODE_PRIVATE)
        .edit()
        .putString("notes", array.toString())
        .apply()
}

@Composable
fun NotesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var notes by remember { mutableStateOf(loadNotes(context)) }
    var draft by remember { mutableStateOf("") }

    fun update(next: List<String>) {
        notes = next
        saveNotes(context, next)
    }

    ToolScaffold(title = "Notes", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("New note") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            update(notes + draft.trim())
                            draft = ""
                        }
                    }
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add note")
                }
            }

            if (notes.isEmpty()) {
                Text(
                    text = "No notes yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                notes.forEachIndexed { index, note ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(onClick = { update(notes.filterIndexed { i, _ -> i != index }) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete note")
                        }
                    }
                }
            }
        }
    }
}