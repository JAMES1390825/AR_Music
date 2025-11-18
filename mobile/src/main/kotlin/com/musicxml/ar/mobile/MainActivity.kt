package com.musicxml.ar.mobile

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.musicxml.ar.shared.ScoreModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream

class MainActivity : AppCompatActivity() {
    
    private lateinit var statusText: TextView
    private lateinit var connectButton: Button
    private lateinit var selectFileButton: Button
    private lateinit var sendButton: Button
    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    
    private var currentScore: ScoreModel? = null
    private var isScoreSent = false
    private lateinit var cxrManager: CXRManager
    private var selectedDevice: BluetoothDevice? = null
    
    companion object {
        private const val TAG = "MainActivity"
        private const val REQUEST_CODE_PICK_FILE = 1001
        private const val REQUEST_CODE_PERMISSIONS = 100
        
        private val REQUIRED_PERMISSIONS = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADMIN,
        ).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_SCAN)
                add(Manifest.permission.BLUETOOTH_CONNECT)
            }
        }.toTypedArray()
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        statusText = findViewById(R.id.statusText)
        connectButton = findViewById(R.id.connectButton)
        selectFileButton = findViewById(R.id.selectFileButton)
        sendButton = findViewById(R.id.sendButton)
        startButton = findViewById(R.id.startButton)
        stopButton = findViewById(R.id.stopButton)
        
        cxrManager = CXRManager(this)
        
        connectButton.setOnClickListener {
            checkPermissionsAndConnect()
        }
        
        selectFileButton.setOnClickListener {
            pickMusicXMLFile()
        }
        
        sendButton.setOnClickListener {
            sendScoreToGlasses()
        }
        
        startButton.setOnClickListener {
            sendControlCommand("start")
        }
        
        stopButton.setOnClickListener {
            sendControlCommand("stop")
        }
        
        // 初始状态
        selectFileButton.isEnabled = false
        sendButton.isEnabled = false
        startButton.isEnabled = false
        stopButton.isEnabled = false
        
        updateStatus("请先连接眼镜")
    }
    
    private fun checkPermissionsAndConnect() {
        if (allPermissionsGranted()) {
            showDeviceSelectionDialog()
        } else {
            requestPermissions(REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS)
        }
    }
    
    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                showDeviceSelectionDialog()
            } else {
                Toast.makeText(this, "需要权限才能连接眼镜", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun showDeviceSelectionDialog() {
        try {
            val bluetoothManager = getSystemService(BLUETOOTH_SERVICE) as BluetoothManager
            val bluetoothAdapter = bluetoothManager.adapter
            
            if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
                Toast.makeText(this, "请先打开蓝牙", Toast.LENGTH_SHORT).show()
                return
            }
            
            // 获取已配对的设备
            val pairedDevices = bluetoothAdapter.bondedDevices
            val glassesDevices = pairedDevices.filter { 
                it.name?.contains("Glasses", ignoreCase = true) == true ||
                it.name?.contains("Rokid", ignoreCase = true) == true
            }
            
            if (glassesDevices.isEmpty()) {
                Toast.makeText(this, "未找到已配对的 Rokid 眼镜设备", Toast.LENGTH_LONG).show()
                return
            }
            
            val deviceNames = glassesDevices.map { it.name ?: it.address }.toTypedArray()
            
            AlertDialog.Builder(this)
                .setTitle("选择眼镜设备")
                .setItems(deviceNames) { _, which ->
                    selectedDevice = glassesDevices.toList()[which]
                    connectToDevice(selectedDevice!!)
                }
                .setNegativeButton("取消", null)
                .show()
                
        } catch (e: SecurityException) {
            Toast.makeText(this, "缺少蓝牙权限", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "获取设备列表失败: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun connectToDevice(device: BluetoothDevice) {
        updateStatus("正在连接到 ${device.name}...")
        connectButton.isEnabled = false
        
        cxrManager.initBluetooth(
            device,
            onConnected = {
                runOnUiThread {
                    updateStatus("已连接到 ${device.name}")
                    selectFileButton.isEnabled = true
                    connectButton.text = "已连接"
                    Toast.makeText(this, "连接成功", Toast.LENGTH_SHORT).show()
                }
            },
            onDisconnected = {
                runOnUiThread {
                    updateStatus("连接已断开")
                    selectFileButton.isEnabled = false
                    sendButton.isEnabled = false
                    startButton.isEnabled = false
                    stopButton.isEnabled = false
                    connectButton.isEnabled = true
                    connectButton.text = "连接眼镜"
                }
            },
            onError = { error ->
                runOnUiThread {
                    updateStatus("连接失败: $error")
                    connectButton.isEnabled = true
                    Toast.makeText(this, "连接失败: $error", Toast.LENGTH_LONG).show()
                }
            }
        )
    }
    
    private fun pickMusicXMLFile() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(intent, REQUEST_CODE_PICK_FILE)
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (requestCode == REQUEST_CODE_PICK_FILE && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                updateStatus("正在解析 MusicXML...")
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val inputStream = contentResolver.openInputStream(uri)
                        val score = parseMusicXML(inputStream)
                        
                        withContext(Dispatchers.Main) {
                            currentScore = score
                            updateStatus("解析成功: ${score.title} (${score.notes.size} 个音符)")
                            sendButton.isEnabled = true
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            updateStatus("解析失败: ${e.message}")
                            Toast.makeText(this@MainActivity, "解析失败", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }
    
    private fun parseMusicXML(inputStream: InputStream?): ScoreModel {
        return MusicXMLParser.parse(inputStream)
    }
    
    private fun sendScoreToGlasses() {
        val score = currentScore ?: return
        
        updateStatus("正在发送到眼镜...")
        sendButton.isEnabled = false
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val success = cxrManager.sendScore(score)
                
                withContext(Dispatchers.Main) {
                    if (success) {
                        isScoreSent = true
                        updateStatus("发送成功！可以通过语音或按钮控制播放")
                        Toast.makeText(this@MainActivity, "发送成功", Toast.LENGTH_SHORT).show()
                        // 启用控制按钮
                        startButton.isEnabled = true
                        stopButton.isEnabled = true
                    } else {
                        updateStatus("发送失败")
                        Toast.makeText(this@MainActivity, "发送失败", Toast.LENGTH_SHORT).show()
                    }
                    sendButton.isEnabled = true
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    updateStatus("发送错误: ${e.message}")
                    sendButton.isEnabled = true
                }
            }
        }
    }
    
    private fun sendControlCommand(command: String) {
        if (!isScoreSent) {
            Toast.makeText(this, "请先发送乐谱到眼镜", Toast.LENGTH_SHORT).show()
            return
        }
        
        updateStatus("发送控制命令: $command")
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val success = cxrManager.sendControlCommand(command)
                
                withContext(Dispatchers.Main) {
                    if (success) {
                        val msg = when (command) {
                            "start" -> "已发送开始命令"
                            "stop" -> "已发送停止命令"
                            else -> "命令已发送"
                        }
                        updateStatus(msg)
                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                    } else {
                        updateStatus("命令发送失败")
                        Toast.makeText(this@MainActivity, "命令发送失败", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    updateStatus("命令发送错误: ${e.message}")
                }
            }
        }
    }
    
    private fun updateStatus(message: String) {
        statusText.text = message
    }
    
    override fun onDestroy() {
        super.onDestroy()
        cxrManager.disconnect()
    }
}
