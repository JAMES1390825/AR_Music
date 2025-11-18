# Rokid AI App 集成指南

## 概述

本项目使用 **Rokid AI App** 进行语音控制，而不是直接集成 Rokid Speech SDK。

## 架构

```
用户语音
  ↓
Rokid AI App (语音识别 + 意图理解)
  ↓ Intent/Broadcast
眼镜端 App (接收语音意图)
  ↓
控制播放
```

## 优势

1. **无需集成 Speech SDK**：利用 Rokid AI App 的语音能力
2. **更好的识别率**：Rokid AI App 经过优化
3. **统一体验**：与其他 Rokid 应用一致的语音交互
4. **减少权限**：不需要 RECORD_AUDIO 权限

## 集成步骤

### 1. 确认 Rokid AI App 已安装

用户需要在眼镜上安装 Rokid AI App（通常预装）。

### 2. 注册语音意图

在 `AndroidManifest.xml` 中注册接收语音命令的 Intent Filter：

```xml
<activity android:name=".ScoreActivity">
    <!-- 接收 Rokid AI App 的语音意图 -->
    <intent-filter>
        <action android:name="com.rokid.ai.action.VOICE_COMMAND" />
        <category android:name="android.intent.category.DEFAULT" />
    </intent-filter>
</activity>
```

**注意**：具体的 Action 名称需要根据 Rokid AI App 的实际文档确定，可能是：
- `com.rokid.ai.action.VOICE_COMMAND`
- `rokid.intent.action.VOICE_COMMAND`
- `com.rokid.glass.action.VOICE_COMMAND`

### 3. 接收语音命令

在 `VoiceController.kt` 中通过 BroadcastReceiver 接收：

```kotlin
class VoiceController(private val context: Context) {
    
    private var voiceReceiver: BroadcastReceiver? = null
    
    fun start() {
        voiceReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val voiceCommand = intent?.getStringExtra("voice_command")
                // 处理语音命令
            }
        }
        
        val filter = IntentFilter("com.rokid.ai.action.VOICE_COMMAND")
        context.registerReceiver(voiceReceiver, filter)
    }
}
```

### 4. 配置语音命令

需要在 Rokid AI App 中配置自定义语音命令（如果支持）：

**支持的命令**：
- "开始" / "播放" → 开始播放
- "暂停" → 暂停播放
- "继续" → 继续播放
- "停止" / "结束" → 停止播放

## 需要确认的信息

### 从 Rokid AI App 文档中确认

1. **Intent Action 名称**
   - 语音命令通过什么 Action 发送？
   - 示例：`com.rokid.ai.action.VOICE_COMMAND`

2. **Intent Extra 键名**
   - 语音文本存储在哪个 Extra 中？
   - 示例：`voice_command`, `command`, `text`

3. **注册方式**
   - 通过 Intent Filter？
   - 通过 Broadcast？
   - 还是需要调用 API 注册？

4. **自定义命令**
   - 是否支持自定义语音命令？
   - 如何配置？

5. **权限要求**
   - 是否需要特殊权限？
   - 是否需要在 Rokid AI App 中授权？

## 调试方法

### 1. 监听所有广播

临时添加一个通用的广播接收器来查看 Rokid AI App 发送的内容：

```kotlin
class DebugReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d("DebugReceiver", "Action: ${intent?.action}")
        intent?.extras?.keySet()?.forEach { key ->
            Log.d("DebugReceiver", "Extra: $key = ${intent.extras?.get(key)}")
        }
    }
}

// 在 AndroidManifest.xml 中注册
<receiver android:name=".DebugReceiver" android:exported="true">
    <intent-filter>
        <action android:name="*" />
    </intent-filter>
</receiver>
```

### 2. 查看 Logcat

```bash
# 过滤 Rokid AI App 的日志
adb logcat | grep -i rokid

# 过滤语音相关日志
adb logcat | grep -i voice

# 过滤我们的日志
adb logcat | grep VoiceController
```

### 3. 测试语音命令

1. 启动眼镜端 App
2. 说出语音命令
3. 查看 Logcat 输出
4. 确认收到的 Intent 内容

## 替代方案

如果 Rokid AI App 集成遇到困难，可以回退到直接使用 Rokid Speech SDK：

1. 恢复 `glasses/build.gradle.kts` 中的 Speech SDK 依赖
2. 恢复 `VoiceController.kt` 中的 Speech SDK 代码
3. 添加 `RECORD_AUDIO` 权限

## 常见问题

### Q: Rokid AI App 没有响应？
**A:**
1. 确认 Rokid AI App 已安装并运行
2. 检查 Intent Filter 的 Action 名称是否正确
3. 查看 Logcat 是否有相关日志

### Q: 语音命令识别不准确？
**A:**
1. 在 Rokid AI App 中配置自定义命令
2. 使用更明确的关键词
3. 调整命令匹配逻辑

### Q: 如何知道 Rokid AI App 的 API？
**A:**
1. 查看 Rokid 开发者文档
2. 联系 Rokid 技术支持
3. 查看 Rokid AI App 的示例代码

## 下一步

1. **获取 Rokid AI App 文档**
   - 确认 Intent Action 和 Extra 键名
   - 了解自定义命令配置方法

2. **测试集成**
   - 在真实设备上测试
   - 验证语音命令识别

3. **优化体验**
   - 添加语音反馈
   - 优化命令匹配逻辑
   - 处理边界情况

---

**重要提示**：当前代码中的 Action 名称和 Extra 键名是推测的，需要根据实际的 Rokid AI App 文档进行调整。
