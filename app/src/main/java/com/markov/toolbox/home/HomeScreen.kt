package com.markov.toolbox.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.markov.toolbox.ToolCategory
import com.markov.toolbox.ToolId
import com.markov.toolbox.bySearch
import com.markov.toolbox.toolsByCategory
import com.markov.toolbox.ui.Pocket
import com.markov.toolbox.ui.toolShape

private data class Seat(val color: Color, val content: Color)

private fun seatFor(title: String, colors: ColorScheme): Seat = when (title) {
    ToolCategory.MEASURE.label -> Seat(colors.primary, colors.onPrimary)
    ToolCategory.SCAN.label -> Seat(colors.secondary, colors.onSecondary)
    else -> Seat(colors.tertiary, colors.onTertiary)
}

@Composable
fun HomeScreen(
    lastUsed: ToolId?,
    onOpen: (ToolId) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme

    val groups = remember(query) {
        toolsByCategory().map { (title, tools) ->
            title to tools.filter { it.bySearch(query) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.background)
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 8.dp)
        ) {
            Text(
                text = "Markov",
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onBackground
            )
            Spacer(Modifier.height(14.dp))
            TextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Find a tool") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                shape = CircleShape,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainerHigh,
                    unfocusedContainerColor = colors.surfaceContainerHigh,
                    disabledContainerColor = colors.surfaceContainerHigh,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            groups.forEach { (title, tools) ->
                if (tools.isNotEmpty()) {
                    val seat = seatFor(title, colors)
                    item(span = { GridItemSpan(maxLineSpan) }, key = "head_$title") {
                        SectionHeader(title)
                    }
                    items(tools, key = { it.id.name }) { tool ->
                        Pocket(
                            label = tool.title,
                            icon = tool.icon,
                            seatShape = toolShape(tool.id.ordinal),
                            seatColor = seat.color,
                            seatContentColor = seat.content,
                            appearIndex = tool.id.ordinal,
                            onClick = { onOpen(tool.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp)
    )
}