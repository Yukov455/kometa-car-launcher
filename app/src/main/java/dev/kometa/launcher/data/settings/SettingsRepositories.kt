package dev.kometa.launcher.data.settings

import dev.kometa.launcher.data.store.KometaStore
import dev.kometa.launcher.domain.model.SavedPlace
import dev.kometa.launcher.domain.model.ThemeMode
import dev.kometa.launcher.domain.repository.AppRepository
import dev.kometa.launcher.domain.repository.PlaceRepository
import dev.kometa.launcher.domain.repository.ThemeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class ThemeRepositoryImpl(private val store: KometaStore) : ThemeRepository {
    override fun observe(): Flow<ThemeMode> = store.settings
        .map { it.themeMode }
        .distinctUntilChanged()

    override suspend fun set(mode: ThemeMode) {
        store.setTheme(mode)
    }
}

class PlaceRepositoryImpl(private val store: KometaStore) : PlaceRepository {
    override fun observe(): Flow<List<SavedPlace>> = store.settings.map { settings ->
        listOf(
            SavedPlace(KometaStore.HOME_ID, "Дом", settings.homeQuery),
            SavedPlace(KometaStore.WORK_ID, "Работа", settings.workQuery),
        )
    }.distinctUntilChanged()

    override suspend fun save(id: String, query: String) {
        store.savePlace(id, query)
    }
}

class LauncherBootstrap(
    private val apps: AppRepository,
    private val store: KometaStore,
) {
    suspend fun ensureDefaults() {
        runCatching {
            val settings = store.settings.first()
            if (settings.pinsReady) return
            store.setPins(apps.suggestPins())
        }
    }
}
