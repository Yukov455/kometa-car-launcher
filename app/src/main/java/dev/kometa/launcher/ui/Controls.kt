package dev.kometa.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.kometa.launcher.designsystem.KometaTheme
import dev.kometa.launcher.domain.policy.MediaTime

@Composable
fun Modifier.panel(): Modifier {
    val colors = KometaTheme.colors
    val shape = RoundedCornerShape(28.dp)
    return this
        .clip(shape)
        .background(colors.surface)
        .border(1.dp, colors.line, shape)
}

@Composable
fun RoundAction(
    icon: ImageVector,
    label: String,
    size: Dp,
    filled: Boolean,
    onClick: () -> Unit,
) {
    val colors = KometaTheme.colors
    val shape = CircleShape
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(if (filled) colors.amber else Color.Transparent)
            .border(1.5.dp, if (filled) colors.amber else colors.line, shape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (filled) colors.onAmber else colors.ink,
            modifier = Modifier.size(size * 0.42f),
        )
    }
}

@Composable
fun TransportRow(
    playing: Boolean,
    large: Boolean,
    onPrevious: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
) {
    val size = if (large) 76.dp else 56.dp
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        RoundAction(Icons.Filled.SkipPrevious, "Предыдущий", size, filled = false, onClick = onPrevious)
        RoundAction(
            icon = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            label = if (playing) "Пауза" else "Слушать",
            size = size,
            filled = true,
            onClick = onToggle,
        )
        RoundAction(Icons.Filled.SkipNext, "Следующий", size, filled = false, onClick = onNext)
    }
}

@Composable
fun ProgressTrack(fraction: Float, modifier: Modifier = Modifier) {
    val colors = KometaTheme.colors
    Box(
        modifier
            .height(4.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(colors.line),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .background(colors.amber),
        )
    }
}

fun mediaFraction(positionMs: Long, durationMs: Long): Float {
    if (durationMs <= 0L) return 0f
    return (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
}

fun mediaClock(ms: Long): String = MediaTime.label(ms)

fun monogram(label: String): String {
    val parts = label.split(" ").filter { it.isNotBlank() }
    val raw = when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}"
        else -> parts.firstOrNull()?.take(1) ?: "•"
    }
    return raw.uppercase()
}
