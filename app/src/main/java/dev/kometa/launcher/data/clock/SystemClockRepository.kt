package dev.kometa.launcher.data.clock

import dev.kometa.launcher.domain.repository.ClockRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.LocalDateTime

class SystemClockRepository : ClockRepository {
    override fun observe(): Flow<LocalDateTime> = flow {
        while (true) {
            emit(LocalDateTime.now())
            delay(1_000)
        }
    }
}
