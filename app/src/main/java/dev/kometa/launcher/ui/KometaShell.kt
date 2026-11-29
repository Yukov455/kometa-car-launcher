package dev.kometa.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.kometa.launcher.designsystem.KometaTheme
import dev.kometa.launcher.domain.model.SavedPlace
import dev.kometa.launcher.presentation.DashboardEvent
import dev.kometa.launcher.presentation.DashboardUiState
import dev.kometa.launcher.presentation.Screen

@Composable
fun KometaShell(state: DashboardUiState, onEvent: (DashboardEvent) -> Unit) {
    val colors = KometaTheme.colors
    Box(Modifier.fillMaxSize().background(colors.background)) {
        Column(Modifier.fillMaxSize()) {
            StatusBar(state)
            HorizonLine()
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (state.screen) {
                    Screen.Dashboard -> DashboardScreen(state, onEvent, Modifier.fillMaxSize())
                    Screen.Apps -> AppsScreen(state, onEvent, Modifier.fillMaxSize())
                    Screen.Player -> PlayerScreen(state, onEvent, Modifier.fillMaxSize())
                    Screen.Settings -> SettingsScreen(state, onEvent, Modifier.fillMaxSize())
                }
            }
            state.notice?.let { notice ->
                Text(
                    text = notice,
                    style = KometaTheme.type.body,
                    color = colors.amber,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 2.dp),
                )
            }
            if (state.screen != Screen.Player) {
                DockBar(state, onEvent)
            }
        }
        val editing = state.places.firstOrNull { it.id == state.editingPlaceId }
        if (editing != null) {
            PlaceEditorDialog(place = editing, onEvent = onEvent)
        }
    }
}

@Composable
private fun StatusBar(state: DashboardUiState) {
    val colors = KometaTheme.colors
    val type = KometaTheme.type
    Row(
        Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(state.timeLabel, style = type.title, color = colors.ink)
        Text(
            text = state.dateLabel,
            style = type.body,
            color = colors.muted,
            modifier = Modifier.padding(start = 16.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.weight(1f))
        Text(Copy.BRAND, style = type.eyebrow, color = colors.amber)
        Spacer(Modifier.weight(1f))
        Signal(label = "Wi-Fi", on = state.wifiOn)
        Spacer(Modifier.width(16.dp))
        Signal(label = "BT", on = state.bluetoothOn)
    }
}

@Composable
private fun Signal(label: String, on: Boolean) {
    val colors = KometaTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(8.dp)
                .background(if (on) colors.amber else colors.line, CircleShape),
        )
        Text(
            text = label,
            style = KometaTheme.type.dock,
            color = if (on) colors.ink else colors.muted,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

@Composable
private fun HorizonLine() {
    val amber = KometaTheme.colors.amber
    Box(
        Modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(Color.Transparent, amber, amber.copy(alpha = 0.15f), Color.Transparent),
                ),
            ),
    )
}

@Composable
private fun DockBar(state: DashboardUiState, onEvent: (DashboardEvent) -> Unit) {
    val colors = KometaTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .height(96.dp)
            .border(width = 1.dp, color = colors.line)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        DockAction(
            label = Copy.HOME,
            icon = Icons.Filled.Home,
            selected = state.screen == Screen.Dashboard,
            onClick = { onEvent(DashboardEvent.OpenDashboard) },
        )
        DockAction(
            label = Copy.PHONE,
            icon = Icons.Filled.Phone,
            selected = false,
            onClick = { onEvent(DashboardEvent.OpenDialer) },
        )
        state.dock.forEach { app ->
            DockApp(
                label = app.label,
                onClick = { onEvent(DashboardEvent.OpenApp(app.packageName)) },
            )
        }
        DockAction(
            label = Copy.ALL,
            icon = Icons.Filled.Apps,
            selected = state.screen == Screen.Apps,
            onClick = { onEvent(DashboardEvent.OpenApps) },
        )
        DockAction(
            label = Copy.SETTINGS,
            icon = Icons.Filled.Settings,
            selected = state.screen == Screen.Settings,
            onClick = { onEvent(DashboardEvent.OpenSettings) },
        )
    }
}

@Composable
private fun DockAction(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val colors = KometaTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(84.dp)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) colors.amber else colors.ink,
            modifier = Modifier.size(28.dp),
        )
        Text(
            text = label,
            style = KometaTheme.type.dock,
            color = if (selected) colors.amber else colors.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun DockApp(label: String, onClick: () -> Unit) {
    val colors = KometaTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(84.dp)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(
            Modifier
                .size(36.dp)
                .background(colors.amberSoft, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(monogram(label), style = KometaTheme.type.dock, color = colors.ink)
        }
        Text(
            text = label,
            style = KometaTheme.type.dock,
            color = colors.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun PlaceEditorDialog(place: SavedPlace, onEvent: (DashboardEvent) -> Unit) {
    val colors = KometaTheme.colors
    var draft by remember(place.id) { mutableStateOf(place.query) }
    AlertDialog(
        onDismissRequest = { onEvent(DashboardEvent.DismissEdit) },
        containerColor = colors.surface,
        titleContentColor = colors.ink,
        textContentColor = colors.ink,
        title = { Text("${Copy.ADDRESS}: ${place.label}") },
        text = {
            TextField(
                value = draft,
                onValueChange = { draft = it },
                singleLine = true,
                placeholder = { Text("Улица и дом") },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colors.background,
                    unfocusedContainerColor = colors.background,
                    focusedIndicatorColor = colors.amber,
                    unfocusedIndicatorColor = colors.line,
                    cursorColor = colors.amber,
                    focusedTextColor = colors.ink,
                    unfocusedTextColor = colors.ink,
                ),
            )
        },
        confirmButton = {
            TextButton(onClick = { onEvent(DashboardEvent.SavePlace(place.id, draft)) }) {
                Text(Copy.SAVE, color = colors.amber)
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(DashboardEvent.DismissEdit) }) {
                Text(Copy.CANCEL, color = colors.muted)
            }
        },
    )
}
