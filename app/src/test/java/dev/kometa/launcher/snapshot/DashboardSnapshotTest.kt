package dev.kometa.launcher.snapshot

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.ScreenOrientation
import dev.kometa.launcher.designsystem.KometaTheme
import dev.kometa.launcher.ui.KometaShell
import org.junit.Rule
import org.junit.Test

private fun headUnit(width: Int, height: Int) = DeviceConfig(
    screenWidth = width,
    screenHeight = height,
    xdpi = 160,
    ydpi = 160,
    orientation = ScreenOrientation.LANDSCAPE,
)

class DashboardSnapshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = headUnit(1280, 720),
        showSystemUi = false,
    )

    @Test
    fun dashboardNight() {
        paparazzi.snapshot {
            KometaTheme(night = true) {
                KometaShell(state = DemoStates.night, onEvent = {})
            }
        }
    }

    @Test
    fun dashboardDay() {
        paparazzi.snapshot {
            KometaTheme(night = false) {
                KometaShell(state = DemoStates.day, onEvent = {})
            }
        }
    }

    @Test
    fun apps() {
        paparazzi.snapshot {
            KometaTheme(night = true) {
                KometaShell(state = DemoStates.apps, onEvent = {})
            }
        }
    }

    @Test
    fun player() {
        paparazzi.snapshot {
            KometaTheme(night = true) {
                KometaShell(state = DemoStates.player, onEvent = {})
            }
        }
    }
}

class WideSnapshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = headUnit(1920, 720),
        showSystemUi = false,
    )

    @Test
    fun dashboardWide() {
        paparazzi.snapshot {
            KometaTheme(night = true) {
                KometaShell(state = DemoStates.night, onEvent = {})
            }
        }
    }
}
