package dev.kometa.launcher.domain.policy

import dev.kometa.launcher.domain.model.InstalledApp
import dev.kometa.launcher.domain.model.ThemeMode
import java.time.LocalDateTime

object ThemePolicy {
    fun isNight(mode: ThemeMode, hour: Int): Boolean = when (mode) {
        ThemeMode.Day -> false
        ThemeMode.Night -> true
        ThemeMode.Auto -> hour >= 19 || hour < 7
    }
}

object DockPolicy {
    const val MAX = 5

    fun select(apps: List<InstalledApp>): List<InstalledApp> =
        apps.filter { it.pinned }.take(MAX)
}

object TimeFormat {
    private val months = listOf(
        "января", "февраля", "марта", "апреля", "мая", "июня",
        "июля", "августа", "сентября", "октября", "ноября", "декабря",
    )
    private val days = listOf(
        "понедельник", "вторник", "среда", "четверг", "пятница", "суббота", "воскресенье",
    )

    fun clock(time: LocalDateTime): String = "%02d:%02d".format(time.hour, time.minute)

    fun date(time: LocalDateTime): String {
        val day = days[time.dayOfWeek.value - 1]
        val month = months[time.monthValue - 1]
        return "$day, ${time.dayOfMonth} $month"
    }
}

object MediaTime {
    fun label(ms: Long): String {
        if (ms <= 0L) return "0:00"
        val totalSeconds = (ms / 1_000L).toInt()
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "%d:%02d".format(minutes, seconds)
    }
}
