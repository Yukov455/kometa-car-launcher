package dev.kometa.launcher.data.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import dev.kometa.launcher.data.store.KometaStore
import dev.kometa.launcher.domain.model.InstalledApp
import dev.kometa.launcher.domain.policy.DockPolicy
import dev.kometa.launcher.domain.repository.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext

class PackageAppsRepository(
    context: Context,
    private val store: KometaStore,
) : AppRepository {
    private val appContext = context.applicationContext
    private val refreshSignal = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    override fun refresh() {
        refreshSignal.tryEmit(Unit)
    }

    override fun observe(): Flow<List<InstalledApp>> =
        combine(store.settings, refreshSignal.onStart { emit(Unit) }) { settings, _ -> settings.pins }
            .map { pins -> query(pins) }
            .flowOn(Dispatchers.IO)

    override suspend fun setPinned(packageName: String, pinned: Boolean): Boolean {
        val current = store.settings.first().pins
        val next = when {
            pinned && packageName in current -> current
            pinned && current.size >= DockPolicy.MAX -> return false
            pinned -> current + packageName
            else -> current - packageName
        }
        store.setPins(next)
        return true
    }

    override suspend fun suggestPins(): Set<String> = withContext(Dispatchers.IO) {
        listOf(
            Intent.CATEGORY_APP_MAPS,
            Intent.CATEGORY_APP_MUSIC,
            Intent.CATEGORY_APP_BROWSER,
        ).mapNotNull { category ->
            val intent = Intent(Intent.ACTION_MAIN).addCategory(category)
            appContext.packageManager
                .resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
                ?.activityInfo
                ?.packageName
        }.filter { it != appContext.packageName }
            .take(DockPolicy.MAX)
            .toSet()
    }

    private fun query(pins: Set<String>): List<InstalledApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val manager = appContext.packageManager
        val resolved = runCatching { manager.queryIntentActivities(intent, PackageManager.MATCH_ALL) }
            .getOrElse { runCatching { manager.queryIntentActivities(intent, 0) }.getOrDefault(emptyList()) }
        return resolved.mapNotNull { info ->
            val packageName = info.activityInfo?.packageName ?: return@mapNotNull null
            if (packageName == appContext.packageName) return@mapNotNull null
            val label = runCatching { info.loadLabel(manager).toString() }.getOrDefault(packageName)
            InstalledApp(
                packageName = packageName,
                label = label,
                pinned = packageName in pins,
            )
        }.distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }
}
