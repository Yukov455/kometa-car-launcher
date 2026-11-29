package dev.kometa.launcher.domain.usecase

import dev.kometa.launcher.domain.model.DashboardSnapshot
import dev.kometa.launcher.domain.repository.ClockRepository
import dev.kometa.launcher.domain.repository.DeviceStatusRepository
import dev.kometa.launcher.domain.repository.MediaRepository
import dev.kometa.launcher.domain.repository.PlaceRepository
import dev.kometa.launcher.domain.repository.SpeedRepository
import dev.kometa.launcher.domain.repository.ThemeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveDashboardUseCase(
    private val clock: ClockRepository,
    private val speed: SpeedRepository,
    private val media: MediaRepository,
    private val places: PlaceRepository,
    private val status: DeviceStatusRepository,
    private val theme: ThemeRepository,
) {
    operator fun invoke(): Flow<DashboardSnapshot> {
        val primary = combine(
            clock.observe(),
            speed.observe(),
            media.observe(),
        ) { time, speedKmh, nowPlaying ->
            Triple(time, speedKmh, nowPlaying)
        }
        val secondary = combine(
            places.observe(),
            status.observe(),
            theme.observe(),
        ) { saved, device, mode ->
            Triple(saved, device, mode)
        }
        return combine(primary, secondary) { (time, speedKmh, nowPlaying), (saved, device, mode) ->
            DashboardSnapshot(
                time = time,
                speedKmh = speedKmh,
                media = nowPlaying,
                places = saved,
                themeMode = mode,
                status = device,
            )
        }
    }
}
