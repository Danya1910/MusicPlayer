package com.example.musicplayer.domain.repository

import kotlinx.coroutines.flow.Flow

interface AudioOutputRepository {

    fun isBluetoothHeadsetConnect() : Boolean

    fun observeBluetoothHeadsetConnection() : Flow<Boolean>

}