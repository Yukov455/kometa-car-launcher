package dev.kometa.launcher

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kometa.launcher.designsystem.KometaTheme
import dev.kometa.launcher.presentation.DashboardEvent
import dev.kometa.launcher.presentation.DashboardViewModel
import dev.kometa.launcher.ui.KometaShell

class MainActivity : ComponentActivity() {
    private val graph by lazy { (application as KometaApplication).graph }
    private val viewModel by lazy {
        ViewModelProvider(this, graph.factory)[DashboardViewModel::class.java]
    }
    private var askedForLocation = false

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.onEvent(DashboardEvent.RefreshAccess)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        graph.access.requestLocationAction = { permissionLauncher.launch(requiredPermissions()) }
        setContent {
            val state by viewModel.ui.collectAsStateWithLifecycle()
            KometaTheme(night = state.night) {
                KometaShell(state = state, onEvent = viewModel::onEvent)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onEvent(DashboardEvent.RefreshAccess)
        if (!askedForLocation && !graph.access.current().location) {
            askedForLocation = true
            graph.access.requestLocation()
        }
    }

    private fun requiredPermissions(): Array<String> {
        val base = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        )
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            base + Manifest.permission.BLUETOOTH_CONNECT
        } else {
            base
        }
    }
}
