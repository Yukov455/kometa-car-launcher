package dev.kometa.launcher.presentation

import androidx.compose.ui.graphics.ImageBitmap
import dev.kometa.launcher.domain.model.InstalledApp
import dev.kometa.launcher.domain.model.MediaSnapshot
import dev.kometa.launcher.domain.model.SavedPlace
import dev.kometa.launcher.domain.model.ThemeMode

enum class Screen {
    Dashboard,
    Apps,
    Player,
    Settings,
}

data class DashboardUiState(
    val screen: Screen = Screen.Dashboard,
    val night: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.Auto,
    val timeLabel: String = "--:--",
    val dateLabel: String = "",
    val speedKmh: Int? = null,
    val media: MediaSnapshot? = null,
    val places: List<SavedPlace> = emptyList(),
    val selectedPlaceId: String? = null,
    val apps: List<InstalledApp> = emptyList(),
    val dock: List<InstalledApp> = emptyList(),
    val icons: Map<String, ImageBitmap> = emptyMap(),
    val query: String = "",
    val wifiOn: Boolean = false,
    val bluetoothOn: Boolean = false,
    val locationGranted: Boolean = false,
    val mediaAccessGranted: Boolean = false,
    val editingPlaceId: String? = null,
    val notice: String? = null,
)

sealed interface DashboardEvent {
    data object OpenApps : DashboardEvent
    data object OpenDashboard : DashboardEvent
    data object OpenPlayer : DashboardEvent
    data object OpenSettings : DashboardEvent
    data object Back : DashboardEvent
    data class QueryChanged(val value: String) : DashboardEvent
    data class OpenApp(val packageName: String) : DashboardEvent
    data class TogglePin(val packageName: String) : DashboardEvent
    data class SelectPlace(val id: String) : DashboardEvent
    data object OpenMaps : DashboardEvent
    data object OpenDialer : DashboardEvent
    data object TogglePlayback : DashboardEvent
    data object Next : DashboardEvent
    data object Previous : DashboardEvent
    data class SetTheme(val mode: ThemeMode) : DashboardEvent
    data class BeginEditPlace(val id: String) : DashboardEvent
    data class SavePlace(val id: String, val query: String) : DashboardEvent
    data object DismissEdit : DashboardEvent
    data object RequestLocation : DashboardEvent
    data object RequestMediaAccess : DashboardEvent
    data object MakeHome : DashboardEvent
    data object RefreshAccess : DashboardEvent
}

fun interface AppIconLoader {
    suspend fun load(packageName: String): ImageBitmap?
}
