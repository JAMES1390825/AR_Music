# 控制流程说明

## 控制方式

本系统支持两种控制方式，**互不冲突**，可以同时使用：

### 1. 语音控制（AI 助手）
在眼镜端通过 Rokid AI Speech SDK 识别语音命令

### 2. 手机端按钮控制
通过手机端界面按钮发送控制命令到眼镜端

## 详细控制流程

### 初始状态

```
手机端发送乐谱 → 眼镜端接收并显示五线谱 → 静止状态（不播放）
```

### 开始播放

**方式 1：语音命令**
```
用户说"开始"或"播放"
  ↓
Rokid Speech SDK 识别
  ↓
VoiceController.onAsrResult()
  ↓
识别为 Command.START
  ↓
ScoreView.play()
  ↓
开始播放
```

**方式 2：手机端按钮**
```
用户点击"开始"按钮
  ↓
MainActivity.sendControlCommand("start")
  ↓
CXRManager.sendControlCommand()
  ↓
通过 CXR-M SDK 发送
  ↓
CXR-S SDK 接收
  ↓
CXRService.handleControlCommand()
  ↓
广播 Intent
  ↓
ScoreActivity.controlReceiver 接收
  ↓
ScoreView.play()
  ↓
开始播放
```

### 暂停播放

**方式 1：语音命令**
```
用户说"暂停"
  ↓
识别为 Command.PAUSE
  ↓
ScoreView.pause()
  ↓
播放暂停（记录暂停时间）
```

### 继续播放

**方式 1：语音命令**
```
用户说"继续"
  ↓
识别为 Command.RESUME
  ↓
ScoreView.play()
  ↓
继续播放（累加暂停时长）
```

### 停止播放

**方式 1：语音命令**
```
用户说"停止"或"结束"
  ↓
识别为 Command.STOP
  ↓
ScoreView.stop()
  ↓
ScoreActivity.finish()
  ↓
关闭播放界面
```

**方式 2：手机端按钮**
```
用户点击"停止"按钮
  ↓
发送 "stop" 命令
  ↓
ScoreView.stop()
  ↓
ScoreActivity.finish()
  ↓
关闭播放界面
```

## 语音命令列表

| 语音命令 | 识别关键词 | 对应 Command | 功能 |
|---------|-----------|-------------|------|
| 开始 | "开始", "播放" | START | 开始播放 |
| 暂停 | "暂停" | PAUSE | 暂停播放 |
| 继续 | "继续" | RESUME | 继续播放 |
| 停止 | "停止", "结束" | STOP | 停止并退出 |

## 手机端按钮

| 按钮 | 发送命令 | 功能 |
|-----|---------|------|
| 开始 | "start" | 开始播放 |
| 停止 | "stop" | 停止并退出 |

**注意**：手机端只有"开始"和"停止"两个按钮，暂停/继续功能通过语音控制。

## 状态转换图

```
[静止] --开始--> [播放中]
  ↑                 ↓
  |              暂停
  |                 ↓
  |             [已暂停]
  |                 ↓
  |              继续
  |                 ↓
  +----停止----  [播放中]
```

## 冲突处理

### 不会冲突的情况

1. **语音和手机端同时发送相同命令**
   - 例如：同时说"开始"并点击"开始"按钮
   - 结果：只会执行一次 play()，因为状态已经是播放中

2. **语音和手机端发送不同命令**
   - 例如：语音说"暂停"，手机端点击"停止"
   - 结果：后到达的命令会覆盖前一个状态

### 设计原则

- **幂等性**：重复执行相同命令不会产生副作用
- **状态检查**：每个命令执行前检查当前状态
- **最后优先**：后到达的命令优先级更高

## 实现细节

### 语音识别（眼镜端本地）

```kotlin
// VoiceController.kt
private fun handleAsrResult(result: String) {
    val normalized = result.trim().lowercase()
    
    val command = when {
        normalized.contains("开始") || normalized.contains("播放") -> Command.START
        normalized.contains("暂停") -> Command.PAUSE
        normalized.contains("继续") -> Command.RESUME
        normalized.contains("停止") || normalized.contains("结束") -> Command.STOP
        else -> null
    }
    
    command?.let {
        commandListener?.invoke(it)
    }
}
```

### 手机端控制

```kotlin
// MainActivity.kt
private fun sendControlCommand(command: String) {
    CoroutineScope(Dispatchers.IO).launch {
        val success = cxrManager.sendControlCommand(command)
        // 处理结果
    }
}

// CXRManager.kt
suspend fun sendControlCommand(command: String): Boolean {
    val controlMsg = ControlMessage("control", command)
    val jsonData = controlMsg.toJson()
    val bytes = jsonData.toByteArray(Charsets.UTF_8)
    return cxrClient?.sendCustomMessage(MESSAGE_TYPE_CONTROL, bytes) ?: false
}
```

### 眼镜端接收

```kotlin
// CXRService.kt
private fun handleControlCommand(data: ByteArray) {
    val json = String(data, Charsets.UTF_8)
    val controlMsg = ControlMessage.fromJson(json)
    
    // 广播给 ScoreActivity
    val intent = Intent("com.musicxml.ar.glasses.CONTROL_COMMAND")
    intent.putExtra("command", controlMsg.cmd)
    sendBroadcast(intent)
}

// ScoreActivity.kt
private val controlReceiver = object : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val command = intent?.getStringExtra("command") ?: return
        
        when (command) {
            "start" -> scoreView.play()
            "stop" -> {
                scoreView.stop()
                finish()
            }
        }
    }
}
```

## 时间同步机制

### 播放时间计算

```kotlin
val currentTimeSec = if (isPlaying && !isPaused) {
    (SystemClock.elapsedRealtime() - startTimeMillis - accumulatedPauseTime) / 1000.0
} else if (isPaused) {
    (pausedTimeMillis - startTimeMillis - accumulatedPauseTime) / 1000.0
} else {
    0.0
}
```

### 暂停/继续处理

```kotlin
fun pause() {
    if (isPlaying && !isPaused) {
        isPaused = true
        pausedTimeMillis = SystemClock.elapsedRealtime()
    }
}

fun play() {
    if (!isPlaying) {
        // 首次播放
        isPlaying = true
        startTimeMillis = SystemClock.elapsedRealtime()
        accumulatedPauseTime = 0L
    } else if (isPaused) {
        // 继续播放
        isPaused = false
        accumulatedPauseTime += SystemClock.elapsedRealtime() - pausedTimeMillis
    }
}
```

## 测试场景

### 场景 1：正常流程
1. 发送乐谱到眼镜 ✓
2. 说"开始" → 开始播放 ✓
3. 说"暂停" → 暂停播放 ✓
4. 说"继续" → 继续播放 ✓
5. 说"停止" → 停止并退出 ✓

### 场景 2：手机端控制
1. 发送乐谱到眼镜 ✓
2. 点击"开始"按钮 → 开始播放 ✓
3. 说"暂停" → 暂停播放 ✓
4. 点击"停止"按钮 → 停止并退出 ✓

### 场景 3：混合控制
1. 发送乐谱到眼镜 ✓
2. 说"开始" → 开始播放 ✓
3. 点击"停止"按钮 → 停止并退出 ✓

### 场景 4：重复命令
1. 发送乐谱到眼镜 ✓
2. 说"开始" → 开始播放 ✓
3. 再说"开始" → 无影响（已在播放中）✓
4. 说"暂停" → 暂停播放 ✓
5. 再说"暂停" → 无影响（已暂停）✓

## 优势

1. **双重控制**：语音和按钮互为备份
2. **低延迟**：语音识别在眼镜端本地执行
3. **无冲突**：状态机保证命令正确执行
4. **易用性**：用户可以选择最方便的控制方式
