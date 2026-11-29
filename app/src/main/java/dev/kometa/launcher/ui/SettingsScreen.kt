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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.kometa.launcher.BuildConfig
import dev.kometa.launcher.designsystem.KometaTheme
import dev.kometa.launcher.domain.model.ThemeMode
import dev.kometa.launcher.presentation.DashboardEvent
import dev.kometa.launcher.presentation.DashboardUiState

@Composable
fun SettingsScreen(
    state: DashboardUiState,
    onEvent: (DashboardEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KometaTheme.colors
    val type = KometaTheme.type
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(Copy.SETTINGS, style = type.display, color = colors.ink)
        Text(Copy.THEME, style = type.eyebrow, color = colors.amber)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                val label = when (mode) {
                    ThemeMode.Auto -> Copy.AUTO
                    ThemeMode.Day -> Copy.DAY
                    ThemeMode.Night -> Copy.NIGHT
                }
                ChoiceChip(
                    label = label,
                    selected = state.themeMode == mode,
                    onClick = { onEvent(DashboardEvent.SetTheme(mode)) },
                )
            }
        }
        AccessRow(
            title = Copy.LOCATION,
            granted = state.locationGranted,
            action = Copy.ALLOW,
            onClick = { onEvent(DashboardEvent.RequestLocation) },
        )
        AccessRow(
            title = Copy.MEDIA_ACCESS,
            granted = state.mediaAccessGranted,
            action = Copy.ALLOW_MUSIC,
            onClick = { onEvent(DashboardEvent.RequestMediaAccess) },
        )
        Text(Copy.PLACES, style = type.eyebrow, color = colors.steel)
        state.places.forEach { place ->
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(place.label, style = type.title, color = colors.ink)
                    Text(
                        place.query.ifBlank { Copy.NO_ADDRESS },
                        style = type.body,
                        color = colors.muted,
                    )
                }
                ChoiceChip(
                    label = "Изменить",
                    selected = false,
                    onClick = { onEvent(DashboardEvent.BeginEditPlace(place.id)) },
                )
            }
        }
        ChoiceChip(
            label = Copy.MAKE_HOME,
            selected = true,
            onClick = { onEvent(DashboardEvent.MakeHome) },
        )
        Spacer(Modifier.height(8.dp))
        Text("Комета ${BuildConfig.VERSION_NAME}", style = type.body, color = colors.muted)
    }
}

@Composable
private fun AccessRow(title: String, granted: Boolean, action: String, onClick: () -> Unit) {
    val colors = KometaTheme.colors
    val type = KometaTheme.type
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(title, style = type.eyebrow, color = colors.amber)
            Text(if (granted) Copy.GRANTED else Copy.DENIED, style = type.body, color = colors.ink)
        }
        if (!granted) {
            ChoiceChip(label = action, selected = false, onClick = onClick)
        }
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = KometaTheme.colors
    val type = KometaTheme.type
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(shape)
            .background(if (selected) colors.amber else colors.surface)
            .border(1.dp, if (selected) colors.amber else colors.line, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = type.dock, color = if (selected) colors.onAmber else colors.ink)
    }
}
