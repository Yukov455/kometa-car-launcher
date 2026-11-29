package dev.kometa.launcher.presentation

import dev.kometa.launcher.MainDispatcherRule
import dev.kometa.launcher.domain.model.AccessState
import dev.kometa.launcher.domain.model.DeviceStatus
import dev.kometa.launcher.domain.model.InstalledApp
import dev.kometa.launcher.domain.model.MediaSnapshot
import dev.kometa.launcher.domain.model.SavedPlace
import dev.kometa.launcher.domain.model.ThemeMode
import dev.kometa.launcher.domain.repository.AccessGateway
import dev.kometa.launcher.domain.repository.AppRepository
import dev.kometa.launcher.domain.repository.ClockRepository
import dev.kometa.launcher.domain.repository.DeviceStatusRepository
import dev.kometa.launcher.domain.repository.ExternalNavigator
import dev.kometa.launcher.domain.repository.MediaControls
import dev.kometa.launcher.domain.repository.MediaRepository
import dev.kometa.launcher.domain.repository.PlaceRepository
import dev.kometa.launcher.domain.repository.SpeedRepository
import dev.kometa.launcher.domain.repository.ThemeRepository
import dev.kometa.launcher.domain.usecase.ObserveDashboardUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime

class DashboardViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun eveningSnapshotBecomesANightDashboard() = runTest {
        val apps = MutableStateFlow(
            listOf(
                InstalledApp("maps", "Карты", pinned = true),
                InstalledApp("notes", "Заметки", pinned = false),
            ),
        )
        val viewModel = DashboardViewModel(
            dashboard = ObserveDashboardUseCase(
                clock = ClockRepository { flowOf(LocalDateTime.of(2026, 11, 29, 21, 42)) },
                speed = SpeedRepository { flowOf(84) },
                media = MediaRepository {
                    flowOf(MediaSnapshot("Северное сияние", "Полярная", true, 1_000, 10_000))
                },
                places = object : PlaceRepository {
                    override fun observe(): Flow<List<SavedPlace>> =
                        flowOf(listOf(SavedPlace("home", "Дом", "Ленинский проспект, 24")))
                    override suspend fun save(id: String, query: String) = Unit
                },
                status = DeviceStatusRepository { flowOf(DeviceStatus(wifiOn = true, bluetoothOn = false)) },
                theme = object : ThemeRepository {
                    override fun observe(): Flow<ThemeMode> = flowOf(ThemeMode.Auto)
                    override suspend fun set(mode: ThemeMode) = Unit
                },
            ),
            apps = object : AppRepository {
                override fun observe() = apps
                override suspend fun setPinned(packageName: String, pinned: Boolean) = true
                override fun refresh() = Unit
                override suspend fun suggestPins(): Set<String> = emptySet()
            },
            icons = AppIconLoader { null },
            media = object : MediaControls {
                override fun toggle() = Unit
                override fun next() = Unit
                override fun previous() = Unit
            },
            navigator = object : ExternalNavigator {
                override fun openApp(packageName: String) = true
                override fun openMaps(query: String?) = Unit
                override fun openDialer() = Unit
                override fun openHomeSettings() = Unit
            },
            access = object : AccessGateway {
                override fun current() = AccessState(location = true, media = true)
                override fun requestLocation() = Unit
                override fun openMediaAccess() = Unit
            },
            theme = object : ThemeRepository {
                override fun observe() = flowOf(ThemeMode.Auto)
                override suspend fun set(mode: ThemeMode) = Unit
            },
            places = object : PlaceRepository {
                override fun observe() = flowOf(emptyList<SavedPlace>())
                override suspend fun save(id: String, query: String) = Unit
            },
        )

        val state = viewModel.ui.first { it.speedKmh == 84 }
        assertEquals("21:42", state.timeLabel)
        assertEquals("воскресенье, 29 ноября", state.dateLabel)
        assertTrue(state.night)
        assertEquals("Северное сияние", state.media?.title)
        assertEquals(listOf("maps"), state.dock.map { it.packageName })
    }
}
