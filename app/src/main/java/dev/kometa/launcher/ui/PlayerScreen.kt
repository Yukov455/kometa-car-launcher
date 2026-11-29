package dev.kometa.launcher.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.kometa.launcher.designsystem.KometaTheme
import dev.kometa.launcher.presentation.DashboardEvent
import dev.kometa.launcher.presentation.DashboardUiState

@Composable
fun PlayerScreen(
    state: DashboardUiState,
    onEvent: (DashboardEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KometaTheme.colors
    val type = KometaTheme.type
    val media = state.media
    Column(modifier.padding(horizontal = 28.dp, vertical = 8.dp)) {
        Text(
            text = Copy.BACK,
            style = type.title,
            color = colors.amber,
            modifier = Modifier.clickable(role = Role.Button) { onEvent(DashboardEvent.OpenDashboard) },
        )
        Row(
            Modifier
                .fillMaxSize()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SleeveMark(Modifier.width(280.dp).height(280.dp))
            Spacer(Modifier.width(36.dp))
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.Center) {
                Text(Copy.ON_AIR, style = type.eyebrow, color = colors.amber)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = media?.title ?: Copy.NO_MEDIA,
                    style = type.display,
                    color = colors.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = media?.artist ?: Copy.NO_MEDIA_HINT,
                    style = type.title,
                    color = colors.steel,
                    modifier = Modifier.padding(top = 8.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(22.dp))
                ProgressTrack(
                    fraction = mediaFraction(media?.positionMs ?: 0L, media?.durationMs ?: 0L),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(mediaClock(media?.positionMs ?: 0L), style = type.dock, color = colors.muted)
                    Text(mediaClock(media?.durationMs ?: 0L), style = type.dock, color = colors.muted)
                }
                Spacer(Modifier.height(22.dp))
                TransportRow(
                    playing = media?.playing == true,
                    large = true,
                    onPrevious = { onEvent(DashboardEvent.Previous) },
                    onToggle = { onEvent(DashboardEvent.TogglePlayback) },
                    onNext = { onEvent(DashboardEvent.Next) },
                )
                if (!state.mediaAccessGranted && media == null) {
                    Text(
                        text = Copy.ALLOW_MUSIC,
                        style = type.body,
                        color = colors.amber,
                        modifier = Modifier
                            .padding(top = 18.dp)
                            .clickable(role = Role.Button) { onEvent(DashboardEvent.RequestMediaAccess) },
                    )
                }
            }
        }
    }
}
