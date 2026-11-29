package dev.kometa.launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.kometa.launcher.designsystem.KometaTheme
import dev.kometa.launcher.domain.model.InstalledApp
import dev.kometa.launcher.presentation.DashboardEvent
import dev.kometa.launcher.presentation.DashboardUiState

@Composable
fun AppsScreen(
    state: DashboardUiState,
    onEvent: (DashboardEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KometaTheme.colors
    val type = KometaTheme.type
    val shown = state.apps.filter { app ->
        state.query.isBlank() || app.label.contains(state.query, ignoreCase = true)
    }
    Column(modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text(Copy.PIN_HINT, style = type.body, color = colors.muted)
        TextField(
            value = state.query,
            onValueChange = { onEvent(DashboardEvent.QueryChanged(it)) },
            placeholder = { Text(Copy.SEARCH, color = colors.muted) },
            singleLine = true,
            textStyle = type.body.copy(color = colors.ink),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                disabledContainerColor = colors.surface,
                focusedIndicatorColor = colors.amber,
                unfocusedIndicatorColor = colors.line,
                cursorColor = colors.amber,
                focusedTextColor = colors.ink,
                unfocusedTextColor = colors.ink,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 12.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(112.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(shown, key = { it.packageName }) { app ->
                AppTile(
                    app = app,
                    icon = state.icons[app.packageName],
                    onOpen = { onEvent(DashboardEvent.OpenApp(app.packageName)) },
                    onPin = { onEvent(DashboardEvent.TogglePin(app.packageName)) },
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppTile(
    app: InstalledApp,
    icon: androidx.compose.ui.graphics.ImageBitmap?,
    onOpen: () -> Unit,
    onPin: () -> Unit,
) {
    val colors = KometaTheme.colors
    val type = KometaTheme.type
    val shape = RoundedCornerShape(22.dp)
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(shape)
                .background(if (app.pinned) colors.amberSoft else colors.surface)
                .border(1.dp, if (app.pinned) colors.amber else colors.line, shape)
                .combinedClickable(role = Role.Button, onClick = onOpen, onLongClick = onPin),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = app.label,
                    modifier = Modifier.size(44.dp),
                    contentScale = ContentScale.Fit,
                )
            } else {
                Text(monogram(app.label), style = type.title, color = colors.ink)
            }
        }
        Text(
            text = app.label,
            style = type.dock,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 6.dp)
                .height(18.dp)
                .fillMaxWidth(),
        )
    }
}
