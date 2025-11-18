package com.musicxml.ar.mobile

import android.bluetooth.BluetoothDevice
import android.content.Context
import android.util.Log

/**
 * CXR SDK Stub Implementation
 * TODO: Replace with actual CXR-M SDK when available
 */

// Stub namespace for missing SDK classes
object CxrApi {
    private const val TAG = "CxrApiStub"

    fun getInstance(): CxrApiInstance = CxrApiInstance

    object CxrApiInstance {
        var isBluetoothConnected: Boolean = false
            private set

        fun initBluetooth(context: Context, device: BluetoothDevice, callback: BluetoothStatusCallback) {
            Log.w(TAG, "Using stub CXR SDK - initBluetooth called")
            // Simulate connection after a delay
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                callback.onConnectionInfo("stub-uuid", "00:00:00:00:00:00", null, 1)
            }, 500)
        }

        fun connectBluetooth(context: Context, uuid: String, mac: String, callback: BluetoothStatusCallback) {
            Log.w(TAG, "Using stub CXR SDK - connectBluetooth called")
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                isBluetoothConnected = true
                callback.onConnected()
            }, 500)
        }

        fun sendStream(type: ValueUtil.CxrStreamType, data: ByteArray, tag: String, callback: SendStatusCallback): ValueUtil.CxrStatus {
            Log.w(TAG, "Using stub CXR SDK - sendStream called with ${data.size} bytes")
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                callback.onSendSucceed()
            }, 100)
            return ValueUtil.CxrStatus.REQUEST_SUCCEED
        }

        fun deinitBluetooth() {
            Log.w(TAG, "Using stub CXR SDK - deinitBluetooth called")
            isBluetoothConnected = false
        }
    }
}

interface BluetoothStatusCallback {
    fun onConnectionInfo(socketUuid: String?, macAddress: String?, rokidAccount: String?, glassesType: Int)
    fun onConnected()
    fun onDisconnected()
    fun onFailed(errorCode: ValueUtil.CxrBluetoothErrorCode?)
}

interface SendStatusCallback {
    fun onSendSucceed()
    fun onSendFailed(errorCode: ValueUtil.CxrSendErrorCode?)
}

object ValueUtil {
    enum class CxrStreamType {
        WORD_TIPS
    }

    enum class CxrStatus {
        REQUEST_SUCCEED,
        REQUEST_WAITING,
        REQUEST_FAILED
    }

    enum class CxrBluetoothErrorCode {
        UNKNOWN_ERROR
    }

    enum class CxrSendErrorCode {
        UNKNOWN_ERROR
    }
}

