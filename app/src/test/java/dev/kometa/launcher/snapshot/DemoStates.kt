package dev.kometa.launcher.snapshot

import dev.kometa.launcher.domain.model.InstalledApp
import dev.kometa.launcher.domain.model.MediaSnapshot
import dev.kometa.launcher.domain.model.SavedPlace
import dev.kometa.launcher.domain.model.ThemeMode
import dev.kometa.launcher.presentation.DashboardUiState
import dev.kometa.launcher.presentation.Screen

object DemoStates {
    private val places = listOf(
        SavedPlace("home", "Дом", "Ленинский проспект, 24"),
        SavedPlace("work", "Работа", "Нагатинская, 5"),
    )
    private val playing = MediaSnapshot(
        title = "Северное сияние",
        artist = "Полярная",
        playing = true,
        positionMs = 83_000,
        durationMs = 214_000,
    )
    private val dock = listOf(
        InstalledApp("maps", "Карты", pinned = true),
        InstalledApp("radio", "Радио", pinned = true),
        InstalledApp("music", "Музыка", pinned = true),
    )

    val night = DashboardUiState(
        screen = Screen.Dashboard,
        night = true,
        themeMode = ThemeMode.Night,
        timeLabel = "21:42",
        dateLabel = "воскресенье, 29 ноября",
        speedKmh = 84,
        media = playing,
        places = places,
        selectedPlaceId = "home",
        dock = dock,
        wifiOn = true,
        bluetoothOn = true,
        locationGranted = true,
        mediaAccessGranted = true,
    )

    val day = night.copy(
        night = false,
        themeMode = ThemeMode.Day,
        timeLabel = "08:16",
        dateLabel = "понедельник, 30 ноября",
        speedKmh = 46,
        media = playing.copy(playing = false, title = "Утренний проспект", artist = "Город"),
        wifiOn = true,
        bluetoothOn = false,
    )

    val apps = night.copy(
        screen = Screen.Apps,
        apps = listOf(
            InstalledApp("maps", "Карты", true),
            InstalledApp("radio", "Радио", true),
            InstalledApp("music", "Музыка", true),
            InstalledApp("phone", "Телефон", false),
            InstalledApp("browser", "Браузер", false),
            InstalledApp("camera", "Камера", false),
            InstalledApp("weather", "Погода", false),
            InstalledApp("podcasts", "Подкасты", false),
            InstalledApp("gallery", "Галерея", false),
            InstalledApp("messages", "Сообщения", false),
            InstalledApp("notes", "Заметки", false),
            InstalledApp("nav", "Навигатор", false),
        ),
    )

    val player = night.copy(screen = Screen.Player)
}
