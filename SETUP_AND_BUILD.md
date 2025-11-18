# 配置和构建指南

## ✅ 你的环境配置

- **Java 版本**: OpenJDK 17.0.16 (Homebrew)
- **Java 路径**: `/opt/homebrew/Cellar/openjdk@17/17.0.16/`
- **系统**: macOS

项目已经配置为使用 Java 17！

## 🚀 快速构建（推荐使用 Android Studio）

### 方式 1: 使用 Android Studio（推荐）

1. **打开 Android Studio**
   ```
   启动 Android Studio
   File → Open
   选择这个项目目录
   ```

2. **等待 Gradle 同步**
   - 首次打开会自动下载依赖
   - 可能需要 5-10 分钟
   - 确保网络连接正常

3. **构建项目**
   ```
   Build → Make Project
   ```
   
   或分别构建：
   - 选择 `mobile` → Build → Make Module 'mobile'
   - 选择 `glasses` → Build → Make Module 'glasses'

### 方式 2: 使用命令行

如果你想使用命令行构建，需要先安装 Gradle：

```bash
# 使用 Homebrew 安装 Gradle
brew install gradle

# 然后构建
gradle :mobile:assembleDebug
gradle :glasses:assembleDebug
```

## 📱 安装到设备

### 1. 连接设备

```bash
# 查看已连接的设备
adb devices

# 应该看到类似输出：
# List of devices attached
# <phone_id>    device
# <glasses_id>  device
```

### 2. 安装应用

**手机端：**
```bash
adb -s <phone_device_id> install mobile/build/outputs/apk/debug/mobile-debug.apk
```

**眼镜端：**
```bash
adb -s <glasses_device_id> install glasses/build/outputs/apk/debug/glasses-debug.apk
```

### 3. 复制测试文件

```bash
adb -s <phone_device_id> push test-files/simple-scale.xml /sdcard/Download/
```

## 🎯 使用流程

1. **启动眼镜端应用**
   - 在眼镜上找到 "MusicXML AR Player"
   - 启动后服务会在后台运行

2. **启动手机端应用**
   - 在手机上找到 "MusicXML Player"
   - 点击"连接眼镜"
   - 授予权限（蓝牙、位置、存储）
   - 选择 Rokid 眼镜设备

3. **发送乐谱**
   - 点击"选择 MusicXML 文件"
   - 选择 `/sdcard/Download/simple-scale.xml`
   - 点击"发送到眼镜"

4. **控制播放**
   - 说"开始"或点击"开始"按钮 → 开始播放
   - 说"暂停" → 暂停
   - 说"继续" → 继续
   - 说"停止"或点击"停止"按钮 → 停止

## 🐛 调试

### 查看日志

**手机端：**
```bash
adb -s <phone_device_id> logcat -s CXRManager:* MainActivity:* MusicXMLParser:*
```

**眼镜端：**
```bash
adb -s <glasses_device_id> logcat -s CXRService:* ScoreActivity:* ScoreView:* VoiceController:*
```

### 清除日志
```bash
adb logcat -c
```

## ⚠️ 常见问题

### Q: Gradle 同步失败？
**A:** 
1. 检查网络连接
2. 确认可以访问 `https://maven.rokid.com/`
3. 可能需要 VPN
4. 在 Android Studio 中：File → Invalidate Caches → Restart

### Q: 找不到 Java？
**A:**
你的 Java 已经正确安装在：
```
/opt/homebrew/Cellar/openjdk@17/17.0.16/
```

如果 Android Studio 找不到，在 Android Studio 中：
```
File → Project Structure → SDK Location → JDK location
选择: /opt/homebrew/Cellar/openjdk@17/17.0.16/libexec/openjdk.jdk/Contents/Home
```

### Q: 连接失败？
**A:**
1. 确认手机和眼镜已通过蓝牙配对
2. 检查所有权限已授予
3. 查看 Logcat 日志
4. 重启两端应用

### Q: 语音不响应？
**A:**
1. 确认 Rokid AI App 已安装
2. 使用手机按钮作为备用
3. 查看 VoiceController 日志
4. 参考 [ROKID_AI_APP_INTEGRATION.md](ROKID_AI_APP_INTEGRATION.md)

## 📊 项目状态

- ✅ Java 17 配置完成
- ✅ Gradle 配置完成
- ✅ SDK 依赖配置完成
- ✅ 所有代码已完成
- ✅ 文档已完成

## 🎉 准备就绪！

现在可以：
1. 打开 Android Studio
2. 等待 Gradle 同步
3. 构建项目
4. 安装到设备
5. 开始测试

## 📖 更多文档

- [START_HERE.md](START_HERE.md) - 快速开始
- [BUILD_GUIDE.md](BUILD_GUIDE.md) - 详细构建步骤
- [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md) - 开发状态
- [TESTING.md](TESTING.md) - 测试指南

---

**提示**: 首次构建可能需要较长时间下载依赖，请耐心等待。
