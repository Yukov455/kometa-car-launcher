package dev.kometa.launcher.data.status

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.net.wifi.WifiManager
import dev.kometa.launcher.domain.model.DeviceStatus
import dev.kometa.launcher.domain.repository.DeviceStatusRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SystemStatusRepository(context: Context) : DeviceStatusRepository {
    private val appContext = context.applicationContext

    override fun observe(): Flow<DeviceStatus> = flow {
        while (true) {
            emit(read())
            delay(5_000)
        }
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private fun read(): DeviceStatus {
        val wifi = runCatching {
            val manager = appContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            manager.isWifiEnabled
        }.getOrDefault(false)
        val bluetooth = runCatching {
            BluetoothAdapter.getDefaultAdapter()?.isEnabled == true
        }.getOrDefault(false)
        return DeviceStatus(wifiOn = wifi, bluetoothOn = bluetooth)
    }
}
