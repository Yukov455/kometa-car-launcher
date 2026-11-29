package dev.kometa.launcher

import android.app.Application
import dev.kometa.launcher.data.apps.PackageAppsRepository
import dev.kometa.launcher.data.clock.SystemClockRepository
import dev.kometa.launcher.data.icon.DrawableIconLoader
import dev.kometa.launcher.data.media.MediaSessionRepository
import dev.kometa.launcher.data.nav.AndroidAccessGateway
import dev.kometa.launcher.data.nav.AndroidExternalNavigator
import dev.kometa.launcher.data.settings.LauncherBootstrap
import dev.kometa.launcher.data.settings.PlaceRepositoryImpl
import dev.kometa.launcher.data.settings.ThemeRepositoryImpl
import dev.kometa.launcher.data.speed.GpsSpeedRepository
import dev.kometa.launcher.data.status.SystemStatusRepository
import dev.kometa.launcher.data.store.KometaStore
import dev.kometa.launcher.domain.usecase.ObserveDashboardUseCase
import dev.kometa.launcher.presentation.DashboardViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class KometaApplication : Application() {
    lateinit var graph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        graph = AppGraph(this)
        graph.appScope.launch {
            graph.bootstrap.ensureDefaults()
        }
    }
}

class AppGraph(context: Application) {
    private val store = KometaStore(context)
    private val mediaRepository = MediaSessionRepository(context)
    val apps = PackageAppsRepository(context, store)
    val access = AndroidAccessGateway(context)
    private val navigator = AndroidExternalNavigator(context)
    private val theme = ThemeRepositoryImpl(store)
    private val places = PlaceRepositoryImpl(store)
    val bootstrap = LauncherBootstrap(apps, store)
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val dashboard = ObserveDashboardUseCase(
        clock = SystemClockRepository(),
        speed = GpsSpeedRepository(context),
        media = mediaRepository,
        places = places,
        status = SystemStatusRepository(context),
        theme = theme,
    )

    val factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(
                dashboard = dashboard,
                apps = apps,
                icons = DrawableIconLoader(context),
                media = mediaRepository,
                navigator = navigator,
                access = access,
                theme = theme,
                places = places,
            ) as T
        }
    }
}
