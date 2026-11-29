package dev.kometa.launcher.domain.model

import java.time.LocalDateTime

enum class ThemeMode(val id: String) {
    Auto("auto"),
    Day("day"),
    Night("night");

    companion object {
        fun fromId(id: String?): ThemeMode = entries.firstOrNull { it.id == id } ?: Auto
    }
}

data class SavedPlace(
    val id: String,
    val label: String,
    val query: String,
)

data class MediaSnapshot(
    val title: String,
    val artist: String,
    val playing: Boolean,
    val positionMs: Long,
    val durationMs: Long,
)

data class InstalledApp(
    val packageName: String,
    val label: String,
    val pinned: Boolean,
)

data class DeviceStatus(
    val wifiOn: Boolean,
    val bluetoothOn: Boolean,
)

data class AccessState(
    val location: Boolean,
    val media: Boolean,
)

data class DashboardSnapshot(
    val time: LocalDateTime,
    val speedKmh: Int?,
    val media: MediaSnapshot?,
    val places: List<SavedPlace>,
    val themeMode: ThemeMode,
    val status: DeviceStatus,
)
