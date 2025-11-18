package com.musicxml.ar.mobile

import android.content.Context
import android.util.Log
import com.musicxml.ar.shared.ControlMessage
import com.musicxml.ar.shared.ScoreModel
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * CXR-M SDK 管理器
 * 负责与眼镜端建立连接并发送数据
 */
class CXRManager(private val context: Context) {
    
    private var isConnected = false
    private var socketUuid: String? = null
    private var macAddress: String? = null
    
    companion object {
        private const val TAG = "CXRManager"
        private const val MESSAGE_TYPE_SCORE = "score_data"
        private const val MESSAGE_TYPE_CONTROL = "control_cmd"
    }
    
    /**
     * 初始化并连接到眼镜端
     */
    fun initBluetooth(
        device: android.bluetooth.BluetoothDevice,
        onConnected: () -> Unit,
        onDisconnected: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            Log.d(TAG, "Initializing bluetooth with device: ${device.name}")
            
            // TODO: Replace with actual SDK when available
            /*CxrApi.getInstance().initBluetooth(context, device, object : BluetoothStatusCallback {
                override fun onConnectionInfo(
                    socketUuid: String?,
                    macAddress: String?,
                    rokidAccount: String?,
                    glassesType: Int
                ) {
                    Log.d(TAG, "Connection info received - UUID: $socketUuid, MAC: $macAddress, Type: $glassesType")
                    
                    socketUuid?.let { uuid ->
                        macAddress?.let { address ->
                            this@CXRManager.socketUuid = uuid
                            this@CXRManager.macAddress = address
                            // 收到连接信息后，进行实际连接
                            connectBluetooth(uuid, address, onConnected, onDisconnected, onError)
                        } ?: run {
                            Log.e(TAG, "MAC address is null")
                            onError("MAC address is null")
                        }
                    } ?: run {
                        Log.e(TAG, "Socket UUID is null")
                        onError("Socket UUID is null")
                    }
                }
                
                override fun onConnected() {
                    Log.d(TAG, "Bluetooth connected (init callback)")
                }
                
                override fun onDisconnected() {
                    Log.d(TAG, "Bluetooth disconnected (init callback)")
                    isConnected = false
                    onDisconnected()
                }
                
                override fun onFailed(errorCode: ValueUtil.CxrBluetoothErrorCode?) {
                    Log.e(TAG, "Bluetooth init failed: $errorCode")
                    isConnected = false
                    onError("Init failed: $errorCode")
                }
            })*/

        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize bluetooth", e)
            onError(e.message ?: "Unknown error")
        }
    }
    
    /**
     * 连接蓝牙
     */
    private fun connectBluetooth(
        socketUuid: String,
        macAddress: String,
        onConnected: () -> Unit,
        onDisconnected: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            Log.d(TAG, "Connecting bluetooth - UUID: $socketUuid, MAC: $macAddress")
            
            // TODO: Replace with actual SDK when available
            /*CxrApi.getInstance().connectBluetooth(context, socketUuid, macAddress, object : BluetoothStatusCallback {
                override fun onConnectionInfo(
                    socketUuid: String?,
                    macAddress: String?,
                    rokidAccount: String?,
                    glassesType: Int
                ) {
                    Log.d(TAG, "Connection info updated")
                }
                
                override fun onConnected() {
                    Log.d(TAG, "Bluetooth connected successfully")
                    isConnected = true
                    onConnected()
                }
                
                override fun onDisconnected() {
                    Log.d(TAG, "Bluetooth disconnected")
                    isConnected = false
                    onDisconnected()
                }
                
                override fun onFailed(errorCode: ValueUtil.CxrBluetoothErrorCode?) {
                    Log.e(TAG, "Bluetooth connection failed: $errorCode")
                    isConnected = false
                    onError("Connection failed: $errorCode")
                }
            })*/

        } catch (e: Exception) {
            Log.e(TAG, "Failed to connect bluetooth", e)
            onError(e.message ?: "Unknown error")
        }
    }
    
    /**
     * 发送乐谱数据到眼镜端
     */
    suspend fun sendScore(score: ScoreModel): Boolean = suspendCancellableCoroutine { continuation ->
        if (!isConnected) {
            Log.e(TAG, "Not connected to glasses")
            continuation.resume(false)
            return@suspendCancellableCoroutine
        }
        
        try {
            val jsonData = score.toJson()
            val bytes = jsonData.toByteArray(Charsets.UTF_8)
            
            Log.d(TAG, "Sending score data: ${bytes.size} bytes")
            
            // TODO: Replace with actual SDK when available
            /*// 使用 CXR SDK 的 sendStream 方法发送数据
            val status = CxrApi.getInstance().sendStream(
                ValueUtil.CxrStreamType.WORD_TIPS,  // 使用提词器类型作为通道
                bytes,
                MESSAGE_TYPE_SCORE,
                object : SendStatusCallback {
                    override fun onSendSucceed() {
                        Log.d(TAG, "Score sent successfully")
                        continuation.resume(true)
                    }
                    
                    override fun onSendFailed(errorCode: ValueUtil.CxrSendErrorCode?) {
                        Log.e(TAG, "Failed to send score: $errorCode")
                        continuation.resume(false)
                    }
                }
            )
            
            when (status) {
                ValueUtil.CxrStatus.REQUEST_SUCCEED -> {
                    Log.d(TAG, "Send request accepted")
                }
                ValueUtil.CxrStatus.REQUEST_WAITING -> {
                    Log.w(TAG, "Send request waiting, do not request again")
                    continuation.resume(false)
                }
                ValueUtil.CxrStatus.REQUEST_FAILED -> {
                    Log.e(TAG, "Send request failed")
                    continuation.resume(false)
                }
                else -> {
                    Log.e(TAG, "Unknown send status: $status")
                    continuation.resume(false)
                }
            }*/

        } catch (e: Exception) {
            Log.e(TAG, "Error sending score", e)
            continuation.resume(false)
        }
    }
    
    /**
     * 发送控制命令到眼镜端
     */
    suspend fun sendControlCommand(command: String): Boolean = suspendCancellableCoroutine { continuation ->
        if (!isConnected) {
            Log.e(TAG, "Not connected to glasses")
            continuation.resume(false)
            return@suspendCancellableCoroutine
        }
        
        try {
            val controlMsg = ControlMessage("control", command)
            val jsonData = controlMsg.toJson()
            val bytes = jsonData.toByteArray(Charsets.UTF_8)
            
            Log.d(TAG, "Sending control command: $command")
            
            // TODO: Replace with actual SDK when available
            /*val status = CxrApi.getInstance().sendStream(
                ValueUtil.CxrStreamType.WORD_TIPS,
                bytes,
                MESSAGE_TYPE_CONTROL,
                object : SendStatusCallback {
                    override fun onSendSucceed() {
                        Log.d(TAG, "Control command sent successfully")
                        continuation.resume(true)
                    }
                    
                    override fun onSendFailed(errorCode: ValueUtil.CxrSendErrorCode?) {
                        Log.e(TAG, "Failed to send control command: $errorCode")
                        continuation.resume(false)
                    }
                }
            )
            
            when (status) {
                ValueUtil.CxrStatus.REQUEST_SUCCEED -> {
                    Log.d(TAG, "Control command request accepted")
                }
                else -> {
                    Log.e(TAG, "Control command request failed: $status")
                    continuation.resume(false)
                }
            }*/

        } catch (e: Exception) {
            Log.e(TAG, "Error sending control command", e)
            continuation.resume(false)
        }
    }
    
    /**
     * 获取连接状态
     */
    fun isConnected(): Boolean {
        return false // TODO: Replace with actual connection status
    }
    
    /**
     * 断开连接
     */
    fun disconnect() {
        try {
            // TODO: Replace with actual SDK when available
            /*CxrApi.getInstance().deinitBluetooth()*/
            isConnected = false
            socketUuid = null
            macAddress = null
            Log.d(TAG, "Bluetooth deinitialized")
        } catch (e: Exception) {
            Log.e(TAG, "Error disconnecting", e)
        }
    }
}
