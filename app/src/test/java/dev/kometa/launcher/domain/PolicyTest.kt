package dev.kometa.launcher.domain

import dev.kometa.launcher.domain.model.InstalledApp
import dev.kometa.launcher.domain.model.ThemeMode
import dev.kometa.launcher.domain.policy.DockPolicy
import dev.kometa.launcher.domain.policy.MediaTime
import dev.kometa.launcher.domain.policy.ThemePolicy
import dev.kometa.launcher.domain.policy.TimeFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class PolicyTest {
    @Test
    fun nightFollowsTheEveningHours() {
        assertTrue(ThemePolicy.isNight(ThemeMode.Auto, 21))
        assertTrue(ThemePolicy.isNight(ThemeMode.Auto, 6))
        assertFalse(ThemePolicy.isNight(ThemeMode.Auto, 12))
        assertFalse(ThemePolicy.isNight(ThemeMode.Day, 23))
        assertTrue(ThemePolicy.isNight(ThemeMode.Night, 12))
    }

    @Test
    fun dockKeepsOnlyPinnedAppsAndCapsTheRow() {
        val apps = (1..8).map { index ->
            InstalledApp("pkg$index", "Приложение $index", pinned = index <= 6)
        }
        val dock = DockPolicy.select(apps)
        assertEquals(DockPolicy.MAX, dock.size)
        assertTrue(dock.all { it.pinned })
    }

    @Test
    fun clockAndDateStayInRussianWithoutLocaleData() {
        val time = LocalDateTime.of(2026, 11, 29, 21, 42)
        assertEquals("21:42", TimeFormat.clock(time))
        assertEquals("воскресенье, 29 ноября", TimeFormat.date(time))
    }

    @Test
    fun mediaClockFormatsMinutes() {
        assertEquals("1:23", MediaTime.label(83_000))
        assertEquals("0:00", MediaTime.label(0))
    }
}
