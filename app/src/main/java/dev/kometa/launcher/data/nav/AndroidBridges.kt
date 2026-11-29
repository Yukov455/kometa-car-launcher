package dev.kometa.launcher.data.nav

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.ContextCompat
import dev.kometa.launcher.data.media.KometaNotificationListener
import dev.kometa.launcher.domain.model.AccessState
import dev.kometa.launcher.domain.repository.AccessGateway
import dev.kometa.launcher.domain.repository.ExternalNavigator

class AndroidExternalNavigator(context: Context) : ExternalNavigator {
    private val appContext = context.applicationContext

    override fun openApp(packageName: String): Boolean {
        val intent = appContext.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            appContext.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    override fun openMaps(query: String?) {
        val intent = if (query.isNullOrBlank()) {
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MAPS)
        } else {
            Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(query)}"))
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        launch(intent, "На магнитоле нет приложения карт")
    }

    override fun openDialer() {
        launch(
            Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            "На магнитоле нет приложения телефона",
        )
    }

    override fun openHomeSettings() {
        launch(
            Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            "Откройте настройки системы и выберите Комету",
        )
    }

    private fun launch(intent: Intent, failure: String) {
        try {
            appContext.startActivity(intent)
        } catch (error: ActivityNotFoundException) {
            Toast.makeText(appContext, failure, Toast.LENGTH_SHORT).show()
        }
    }
}

class AndroidAccessGateway(private val context: Context) : AccessGateway {
    var requestLocationAction: (() -> Unit)? = null

    override fun current(): AccessState {
        val location = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners",
        ).orEmpty()
        val component = ComponentName(context, KometaNotificationListener::class.java).flattenToString()
        return AccessState(location = location, media = enabled.contains(component))
    }

    override fun requestLocation() {
        requestLocationAction?.invoke()
    }

    override fun openMediaAccess() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }
}
