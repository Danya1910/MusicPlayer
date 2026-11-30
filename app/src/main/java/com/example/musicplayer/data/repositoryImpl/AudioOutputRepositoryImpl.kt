package com.example.musicplayer.data.repositoryImpl

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.example.musicplayer.domain.repository.AudioOutputRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class AudioOutputRepositoryImpl @Inject constructor(
    private val context: Context,
) : AudioOutputRepository {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    override fun isBluetoothHeadsetConnect(): Boolean {
        val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        return devices.any { it.isBluetoothDevice() }
    }

    override fun observeBluetoothHeadsetConnection(): Flow<Boolean> = callbackFlow {
        trySend(isBluetoothHeadsetConnect())

        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo?>?) {
                if (addedDevices?.any { it?.isBluetoothDevice() ?: false } == true) {
                    trySend(true)
                }
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
                // Перепроверяем общий список, так как могли отключить одну из двух гарнитур
                trySend(isBluetoothHeadsetConnect())
            }
        }
        audioManager.registerAudioDeviceCallback(callback, Handler(Looper.getMainLooper()))

        // Отписываемся, когда корутина/экран уничтожается
        awaitClose {
            audioManager.unregisterAudioDeviceCallback(callback)
        }
    }.distinctUntilChanged()

    private fun AudioDeviceInfo.isBluetoothDevice(): Boolean {
        return type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        type == AudioDeviceInfo.TYPE_BLE_HEADSET)
    }


}