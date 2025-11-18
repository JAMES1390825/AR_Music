# 构建指南

## 环境准备

### 必需软件
1. **Android Studio** (Arctic Fox 或更高版本)
   - 下载地址: https://developer.android.com/studio
   
2. **JDK 11+**
   - Android Studio 自带，或单独安装

3. **Rokid 眼镜设备**
   - 已通过蓝牙与手机配对

## 构建步骤

### 1. 打开项目

1. 启动 Android Studio
2. 选择 "Open" 或 "Open an Existing Project"
3. 选择项目根目录（包含 `build.gradle.kts` 的目录）
4. 等待 Gradle 同步完成

### 2. 配置 SDK

项目已配置好 Rokid CXR SDK：
- Maven 仓库: `https://maven.rokid.com/repository/maven-public/`
- CXR-M SDK: `com.rokid.cxr:client-m:1.0.1-20250812.080117-2`
- CXR-S SDK: `com.rokid.cxr:cxr-service-bridge:1.0-20250519.061355-45`

### 3. 构建手机端应用

**方式 1: 使用 Android Studio**
1. 在 Android Studio 顶部选择 `mobile` 模块
2. 点击 "Build" → "Make Module 'mobile'"
3. 或点击绿色运行按钮直接运行

**方式 2: 使用命令行**
```bash
# 在项目根目录执行
./gradlew :mobile:assembleDebug
```

生成的 APK 位置：
```
mobile/build/outputs/apk/debug/mobile-debug.apk
```

### 4. 构建眼镜端应用

**方式 1: 使用 Android Studio**
1. 在 Android Studio 顶部选择 `glasses` 模块
2. 点击 "Build" → "Make Module 'glasses'"
3. 或点击绿色运行按钮直接运行

**方式 2: 使用命令行**
```bash
./gradlew :glasses:assembleDebug
```

生成的 APK 位置：
```
glasses/build/outputs/apk/debug/glasses-debug.apk
```

## 安装到设备

### 准备工作

1. **启用开发者模式**
   - 手机：设置 → 关于手机 → 连续点击版本号 7 次
   - 眼镜：参考 Rokid 文档

2. **启用 USB 调试**
   - 手机：设置 → 开发者选项 → USB 调试
   - 眼镜：参考 Rokid 文档

3. **连接设备**
   ```bash
   # 查看已连接设备
   adb devices
   ```

### 安装手机端

```bash
# 如果只有一个设备
adb install mobile/build/outputs/apk/debug/mobile-debug.apk

# 如果有多个设备，指定设备 ID
adb -s <phone_device_id> install mobile/build/outputs/apk/debug/mobile-debug.apk
```

### 安装眼镜端

```bash
# 如果只有一个设备
adb install glasses/build/outputs/apk/debug/glasses-debug.apk

# 如果有多个设备，指定设备 ID
adb -s <glasses_device_id> install glasses/build/outputs/apk/debug/glasses-debug.apk
```

## 运行测试

### 1. 启动眼镜端服务

眼镜端应用会在开机时自动启动服务。如果需要手动启动：

```bash
adb -s <glasses_device_id> shell am startservice com.musicxml.ar.glasses/.CXRService
```

### 2. 启动手机端应用

在手机上找到并启动 "MusicXML Player" 应用

### 3. 连接眼镜

1. 点击"连接眼镜"按钮
2. 授予必要权限（蓝牙、位置等）
3. 选择 Rokid 眼镜设备
4. 等待连接成功

### 4. 发送测试文件

1. 将测试文件复制到手机：
   ```bash
   adb -s <phone_device_id> push test-files/simple-scale.xml /sdcard/Download/
   ```

2. 在手机 App 中：
   - 点击"选择 MusicXML 文件"
   - 选择 `/sdcard/Download/simple-scale.xml`
   - 等待解析完成
   - 点击"发送到眼镜"

3. 眼镜端应该显示五线谱

### 5. 控制播放

**方式 1: 语音控制**
- 说"开始"或"播放" → 开始播放
- 说"暂停" → 暂停
- 说"继续" → 继续
- 说"停止" → 停止并退出

**方式 2: 手机按钮**
- 点击"开始"按钮 → 开始播放
- 点击"停止"按钮 → 停止并退出

## 调试

### 查看日志

**手机端日志：**
```bash
adb -s <phone_device_id> logcat -s CXRManager:* MainActivity:* MusicXMLParser:*
```

**眼镜端日志：**
```bash
adb -s <glasses_device_id> logcat -s CXRService:* ScoreActivity:* ScoreView:* VoiceController:*
```

**查看所有日志：**
```bash
# 手机端
adb -s <phone_device_id> logcat

# 眼镜端
adb -s <glasses_device_id> logcat
```

### 常见问题

**Q: Gradle 同步失败？**
A: 
1. 检查网络连接
2. 确认可以访问 `https://maven.rokid.com/`
3. 尝试使用 VPN
4. 清除 Gradle 缓存：`./gradlew clean`

**Q: 找不到 Rokid SDK？**
A:
1. 确认 Maven 仓库配置正确
2. 检查 SDK 版本号是否正确
3. 查看 Gradle 同步日志

**Q: 连接失败？**
A:
1. 确认手机和眼镜已通过蓝牙配对
2. 检查权限是否全部授予
3. 查看 Logcat 错误信息
4. 重启两端应用

**Q: 语音不响应？**
A:
1. 确认 Rokid AI App 已安装
2. 检查语音意图配置
3. 查看 VoiceController 日志
4. 使用手机按钮作为备用

## 下一步

- 阅读 [TESTING.md](TESTING.md) 了解完整测试流程
- 阅读 [ROKID_AI_APP_INTEGRATION.md](ROKID_AI_APP_INTEGRATION.md) 配置语音控制
- 查看 [CONTROL_FLOW.md](CONTROL_FLOW.md) 了解控制逻辑

## 获取帮助

如遇到问题：
1. 查看项目文档
2. 检查 Logcat 日志
3. 参考 Rokid 官方文档
4. 提交 Issue
