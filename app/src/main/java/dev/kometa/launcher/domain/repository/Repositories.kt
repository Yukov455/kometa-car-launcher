package dev.kometa.launcher.domain.repository

import dev.kometa.launcher.domain.model.AccessState
import dev.kometa.launcher.domain.model.DeviceStatus
import dev.kometa.launcher.domain.model.InstalledApp
import dev.kometa.launcher.domain.model.MediaSnapshot
import dev.kometa.launcher.domain.model.SavedPlace
import dev.kometa.launcher.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

fun interface ClockRepository {
    fun observe(): Flow<LocalDateTime>
}

fun interface SpeedRepository {
    fun observe(): Flow<Int?>
}

fun interface MediaRepository {
    fun observe(): Flow<MediaSnapshot?>
}

interface MediaControls {
    fun toggle()
    fun next()
    fun previous()
}

interface PlaceRepository {
    fun observe(): Flow<List<SavedPlace>>
    suspend fun save(id: String, query: String)
}

interface ThemeRepository {
    fun observe(): Flow<ThemeMode>
    suspend fun set(mode: ThemeMode)
}

fun interface DeviceStatusRepository {
    fun observe(): Flow<DeviceStatus>
}

interface AppRepository {
    fun observe(): Flow<List<InstalledApp>>
    suspend fun setPinned(packageName: String, pinned: Boolean): Boolean
    fun refresh()
    suspend fun suggestPins(): Set<String>
}

interface ExternalNavigator {
    fun openApp(packageName: String): Boolean
    fun openMaps(query: String?)
    fun openDialer()
    fun openHomeSettings()
}

interface AccessGateway {
    fun current(): AccessState
    fun requestLocation()
    fun openMediaAccess()
}
