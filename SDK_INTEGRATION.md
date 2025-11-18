# Rokid CXR SDK 集成指南

本文档说明如何将实际的 Rokid CXR SDK 集成到项目中。

## 前提条件

1. 获取 Rokid 开发者账号
2. 下载 CXR SDK（CXR-M 和 CXR-S）
3. 获取 SDK 访问凭证（如需要）

## SDK 版本

当前代码基于 Rokid CXR SDK 最新文档编写，使用以下依赖：

```kotlin
// 手机端
implementation("com.rokid.glass:cxr-mobile:latest.release")

// 眼镜端
implementation("com.rokid.glass:cxr-glasses:latest.release")
implementation("com.rokid.ai:speech:latest.release")
```

## 需要确认的 SDK 接口

### 1. CXR-M (手机端)

**CXRClient 初始化：**
```kotlin
val config = CXRClientConfig.Builder()
    .setContext(context)
    .build()

val cxrClient = CXRClient.create(config)
```

**连接监听：**
```kotlin
cxrClient.setListener(object : CXRClientListener {
    override fun onConnectionStateChanged(state: CXRConnectionState)
    override fun onError(errorCode: Int, errorMsg: String)
})
```

**发送自定义消息：**
```kotlin
cxrClient.sendCustomMessage(type: String, data: ByteArray): Boolean
```

### 2. CXR-S (眼镜端)

**CXRGlassesClient 初始化：**
```kotlin
val config = CXRGlassesClientConfig.Builder()
    .setContext(context)
    .build()

val cxrClient = CXRGlassesClient.create(config)
```

**接收自定义消息：**
```kotlin
cxrClient.setListener(object : CXRGlassesClientListener {
    override fun onCustomMessage(type: String, data: ByteArray)
    override fun onConnectionStateChanged(state: CXRConnectionState)
    override fun onError(errorCode: Int, errorMsg: String)
})
```

### 3. Rokid AI Speech SDK (眼镜端)

**Speech 初始化：**
```kotlin
val config = SpeechConfig.Builder()
    .setContext(context)
    .setEnableVAD(true)
    .build()

val speech = Speech.create(config)
```

**语音识别回调：**
```kotlin
speech.setCallback(object : SpeechCallback {
    override fun onAsrResult(result: String)
    override fun onNlpResult(nlp: String)
    override fun onError(errorCode: Int, errorMsg: String)
})
```

## 可能需要调整的地方

如果实际 SDK 接口与代码中使用的不同，需要修改以下文件：

### 手机端
- `mobile/src/main/kotlin/com/musicxml/ar/mobile/CXRManager.kt`
  - CXRClient 初始化方式
  - 连接监听器接口
  - 发送消息的方法名

### 眼镜端
- `glasses/src/main/kotlin/com/musicxml/ar/glasses/CXRService.kt`
  - CXRGlassesClient 初始化方式
  - 消息接收回调接口

- `glasses/src/main/kotlin/com/musicxml/ar/glasses/VoiceController.kt`
  - Speech SDK 初始化方式
  - ASR 回调接口

## 配置步骤

1. **添加 Maven 仓库**
   
   在 `build.gradle.kts` 中确认 Rokid Maven 仓库地址：
   ```kotlin
   maven { url = uri("https://nexus.rokid.com/repository/maven-public/") }
   ```

2. **添加 SDK 依赖**
   
   在各模块的 `build.gradle.kts` 中添加对应依赖

3. **配置权限**
   
   确保 AndroidManifest.xml 中包含所有必要权限

4. **初始化 SDK**
   
   根据 SDK 文档要求，可能需要在 Application 类中初始化

5. **测试连接**
   
   先运行简单的连接测试，确保手机和眼镜能够通信

## 调试建议

1. 启用 SDK 日志输出
2. 使用 Logcat 过滤 "CXR" 和 "Speech" 标签
3. 先测试基础连接，再测试数据传输
4. 使用简单的测试消息验证通信

## 常见问题

**Q: SDK 找不到或无法下载？**
A: 确认 Maven 仓库地址正确，可能需要 VPN 或特殊网络配置

**Q: 连接失败？**
A: 检查蓝牙权限、设备配对状态、SDK 初始化顺序

**Q: 语音识别不工作？**
A: 确认麦克风权限、检查 Speech SDK 是否正确初始化、查看错误回调

## 联系支持

如遇到 SDK 集成问题，请参考：
- Rokid 开发者文档
- Rokid 开发者社区
- 技术支持邮箱
