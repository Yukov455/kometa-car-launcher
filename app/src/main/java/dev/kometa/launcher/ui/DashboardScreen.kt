package dev.kometa.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.kometa.launcher.designsystem.KometaTheme
import dev.kometa.launcher.domain.model.MediaSnapshot
import dev.kometa.launcher.domain.model.SavedPlace
import dev.kometa.launcher.presentation.DashboardEvent
import dev.kometa.launcher.presentation.DashboardUiState

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onEvent: (DashboardEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SpeedColumn(state, onEvent, Modifier.weight(0.34f).fillMaxHeight())
        PlaceCard(
            places = state.places,
            selectedId = state.selectedPlaceId,
            onEvent = onEvent,
            modifier = Modifier.weight(0.36f).fillMaxHeight(),
        )
        MediaCard(
            media = state.media,
            onEvent = onEvent,
            modifier = Modifier.weight(0.30f).fillMaxHeight(),
        )
    }
}

@Composable
private fun SpeedColumn(
    state: DashboardUiState,
    onEvent: (DashboardEvent) -> Unit,
    modifier: Modifier,
) {
    val colors = KometaTheme.colors
    val type = KometaTheme.type
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(Copy.SPEED, style = type.eyebrow, color = colors.amber)
        SpeedGauge(speedKmh = state.speedKmh, modifier = Modifier.weight(1f).fillMaxWidth())
        val caption = if (state.locationGranted) Copy.GPS else Copy.NO_GPS
        Text(
            text = caption,
            style = type.body,
            color = if (state.locationGranted) colors.muted else colors.amber,
            modifier = Modifier
                .padding(bottom = 8.dp)
                .clickable(enabled = !state.locationGranted, role = Role.Button) {
                    onEvent(DashboardEvent.RequestLocation)
                },
        )
    }
}

@Composable
private fun PlaceCard(
    places: List<SavedPlace>,
    selectedId: String?,
    onEvent: (DashboardEvent) -> Unit,
    modifier: Modifier,
) {
    val colors = KometaTheme.colors
    val type = KometaTheme.type
    val selected = places.firstOrNull { it.id == selectedId } ?: places.firstOrNull()
    Column(modifier.panel().padding(24.dp)) {
        Text(Copy.ROUTE, style = type.eyebrow, color = colors.steel)
        Spacer(Modifier.height(12.dp))
        Text(
            text = selected?.label ?: "Маршрут",
            style = type.display,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = selected?.query?.takeIf { it.isNotBlank() } ?: Copy.NO_ADDRESS,
            style = type.body,
            color = colors.muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            places.forEach { place ->
                PlaceChip(
                    label = place.label,
                    selected = place.id == selected?.id,
                    onClick = { onEvent(DashboardEvent.SelectPlace(place.id)) },
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .backgroundAmber()
                .clickable(role = Role.Button) { onEvent(DashboardEvent.OpenMaps) },
            contentAlignment = Alignment.Center,
        ) {
            Text(Copy.OPEN_MAPS, style = type.title, color = colors.onAmber)
        }
    }
}

@Composable
private fun Modifier.backgroundAmber(): Modifier {
    val colors = KometaTheme.colors
    return this.then(Modifier.background(colors.amber))
}

@Composable
private fun PlaceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = KometaTheme.colors
    val type = KometaTheme.type
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .height(44.dp)
            .clip(shape)
            .background(if (selected) colors.amberSoft else colors.background)
            .border(1.dp, if (selected) colors.amber else colors.line, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = type.dock, color = if (selected) colors.amber else colors.ink)
    }
}

@Composable
private fun MediaCard(
    media: MediaSnapshot?,
    onEvent: (DashboardEvent) -> Unit,
    modifier: Modifier,
) {
    val colors = KometaTheme.colors
    val type = KometaTheme.type
    Column(
        modifier
            .panel()
            .clickable(role = Role.Button) { onEvent(DashboardEvent.OpenPlayer) }
            .padding(20.dp),
    ) {
        Text(Copy.ON_AIR, style = type.eyebrow, color = colors.amber)
        Spacer(Modifier.height(12.dp))
        SleeveMark(Modifier.fillMaxWidth().height(92.dp))
        Spacer(Modifier.height(14.dp))
        Text(
            text = media?.title ?: Copy.NO_MEDIA,
            style = type.title,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = media?.artist ?: Copy.NO_MEDIA_HINT,
            style = type.body,
            color = colors.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
        Spacer(Modifier.weight(1f))
        TransportRow(
            playing = media?.playing == true,
            large = false,
            onPrevious = { onEvent(DashboardEvent.Previous) },
            onToggle = { onEvent(DashboardEvent.TogglePlayback) },
            onNext = { onEvent(DashboardEvent.Next) },
        )
    }
}

@Composable
fun SleeveMark(modifier: Modifier = Modifier) {
    val colors = KometaTheme.colors
    Canvas(modifier.clip(RoundedCornerShape(18.dp))) {
        drawRect(colors.amberSoft)
        repeat(6) { index ->
            val y = size.height * (0.22f + index * 0.11f)
            val end = size.width * (0.42f + (index % 3) * 0.16f)
            drawLine(
                color = if (index % 2 == 0) colors.amber else colors.steel,
                start = Offset(size.width * 0.1f, y),
                end = Offset(end, y),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}
