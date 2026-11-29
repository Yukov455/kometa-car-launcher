package dev.kometa.launcher.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.kometa.launcher.domain.model.AccessState
import dev.kometa.launcher.domain.model.DashboardSnapshot
import dev.kometa.launcher.domain.policy.DockPolicy
import dev.kometa.launcher.domain.policy.ThemePolicy
import dev.kometa.launcher.domain.policy.TimeFormat
import dev.kometa.launcher.domain.repository.AccessGateway
import dev.kometa.launcher.domain.repository.AppRepository
import dev.kometa.launcher.domain.repository.ExternalNavigator
import dev.kometa.launcher.domain.repository.MediaControls
import dev.kometa.launcher.domain.repository.PlaceRepository
import dev.kometa.launcher.domain.repository.ThemeRepository
import dev.kometa.launcher.domain.usecase.ObserveDashboardUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val dashboard: ObserveDashboardUseCase,
    private val apps: AppRepository,
    private val icons: AppIconLoader,
    private val media: MediaControls,
    private val navigator: ExternalNavigator,
    private val access: AccessGateway,
    private val theme: ThemeRepository,
    private val places: PlaceRepository,
) : ViewModel() {
    private val core = MutableStateFlow(DashboardUiState())
    private val screen = MutableStateFlow(Screen.Dashboard)
    private val query = MutableStateFlow("")
    private val editing = MutableStateFlow<String?>(null)
    private val iconMap = MutableStateFlow(core.value.icons)

    val ui: StateFlow<DashboardUiState> = combine(
        core,
        screen,
        query,
        editing,
        iconMap,
    ) { base, current, text, edit, art ->
        base.copy(screen = current, query = text, editingPlaceId = edit, icons = art)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    init {
        viewModelScope.launch {
            dashboard().collect { snapshot ->
                core.update { it.render(snapshot, access.current()) }
            }
        }
        viewModelScope.launch {
            apps.observe().distinctUntilChanged().collect { list ->
                core.update { it.copy(apps = list, dock = DockPolicy.select(list)) }
                loadIcons(list)
            }
        }
    }

    fun onEvent(event: DashboardEvent) {
        when (event) {
            DashboardEvent.OpenApps -> screen.value = Screen.Apps
            DashboardEvent.OpenDashboard -> screen.value = Screen.Dashboard
            DashboardEvent.OpenPlayer -> screen.value = Screen.Player
            DashboardEvent.OpenSettings -> screen.value = Screen.Settings
            DashboardEvent.Back -> if (screen.value != Screen.Dashboard) screen.value = Screen.Dashboard
            is DashboardEvent.QueryChanged -> query.value = event.value
            is DashboardEvent.OpenApp -> openApp(event.packageName)
            is DashboardEvent.TogglePin -> togglePin(event.packageName)
            is DashboardEvent.SelectPlace -> selectPlace(event.id)
            DashboardEvent.OpenMaps -> openMaps()
            DashboardEvent.OpenDialer -> navigator.openDialer()
            DashboardEvent.TogglePlayback -> media.toggle()
            DashboardEvent.Next -> media.next()
            DashboardEvent.Previous -> media.previous()
            is DashboardEvent.SetTheme -> viewModelScope.launch { theme.set(event.mode) }
            is DashboardEvent.BeginEditPlace -> editing.value = event.id
            is DashboardEvent.SavePlace -> viewModelScope.launch {
                places.save(event.id, event.query)
                editing.value = null
            }
            DashboardEvent.DismissEdit -> editing.value = null
            DashboardEvent.RequestLocation -> access.requestLocation()
            DashboardEvent.RequestMediaAccess -> access.openMediaAccess()
            DashboardEvent.MakeHome -> navigator.openHomeSettings()
            DashboardEvent.RefreshAccess -> {
                apps.refresh()
                core.update {
                    val flags = access.current()
                    it.copy(locationGranted = flags.location, mediaAccessGranted = flags.media)
                }
            }
        }
    }

    private fun openApp(packageName: String) {
        val opened = navigator.openApp(packageName)
        if (!opened) core.update { it.copy(notice = "Не удалось открыть приложение") }
    }

    private fun selectPlace(id: String) {
        val place = core.value.places.firstOrNull { it.id == id } ?: return
        core.update { it.copy(selectedPlaceId = id, notice = null) }
        if (place.query.isBlank()) editing.value = id
    }

    private fun openMaps() {
        val selected = core.value.places.firstOrNull { it.id == core.value.selectedPlaceId }
        if (selected == null || selected.query.isBlank()) {
            editing.value = selected?.id ?: core.value.places.firstOrNull()?.id
        } else {
            navigator.openMaps(selected.query)
        }
    }

    private fun togglePin(packageName: String) {
        val app = core.value.apps.firstOrNull { it.packageName == packageName } ?: return
        viewModelScope.launch {
            val saved = apps.setPinned(app.packageName, pinned = !app.pinned)
            if (!saved) core.update { it.copy(notice = "В доке максимум пять приложений") }
        }
    }

    private fun loadIcons(apps: List<dev.kometa.launcher.domain.model.InstalledApp>) {
        viewModelScope.launch {
            val known = iconMap.value
            val missing = apps.filter { it.packageName !in known }
            if (missing.isEmpty()) return@launch
            val loaded = missing.mapNotNull { app ->
                icons.load(app.packageName)?.let { bitmap -> app.packageName to bitmap }
            }.toMap()
            if (loaded.isNotEmpty()) iconMap.update { current -> current + loaded }
        }
    }

    private fun DashboardUiState.render(snapshot: DashboardSnapshot, flags: AccessState): DashboardUiState {
        val selected = selectedPlaceId?.takeIf { id -> snapshot.places.any { it.id == id } }
            ?: snapshot.places.firstOrNull()?.id
        return copy(
            night = ThemePolicy.isNight(snapshot.themeMode, snapshot.time.hour),
            themeMode = snapshot.themeMode,
            timeLabel = TimeFormat.clock(snapshot.time),
            dateLabel = TimeFormat.date(snapshot.time),
            speedKmh = snapshot.speedKmh,
            media = snapshot.media,
            places = snapshot.places,
            selectedPlaceId = selected,
            wifiOn = snapshot.status.wifiOn,
            bluetoothOn = snapshot.status.bluetoothOn,
            locationGranted = flags.location,
            mediaAccessGranted = flags.media,
        )
    }
}
