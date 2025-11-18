# 🚀 从这里开始

## 项目已准备就绪！

所有代码已根据实际的 Rokid CXR SDK API 完成，现在可以开始构建和测试了。

## 快速开始（3 步）

### 1️⃣ 打开项目

```
1. 启动 Android Studio
2. File → Open
3. 选择这个项目目录
4. 等待 Gradle 同步完成（首次可能需要几分钟）
```

### 2️⃣ 构建应用

**在 Android Studio 中：**
- 选择 `mobile` 模块 → Build → Make Module 'mobile'
- 选择 `glasses` 模块 → Build → Make Module 'glasses'

**或使用命令行（如果有 Gradle）：**
```bash
./gradlew :mobile:assembleDebug
./gradlew :glasses:assembleDebug
```

### 3️⃣ 安装和测试

```bash
# 安装到手机
adb -s <phone_device_id> install mobile/build/outputs/apk/debug/mobile-debug.apk

# 安装到眼镜
adb -s <glasses_device_id> install glasses/build/outputs/apk/debug/glasses-debug.apk

# 复制测试文件到手机
adb -s <phone_device_id> push test-files/simple-scale.xml /sdcard/Download/
```

## 使用流程

1. **启动眼镜端应用**（服务会自动运行）
2. **启动手机端应用**
3. **点击"连接眼镜"** → 选择 Rokid 设备
4. **点击"选择文件"** → 选择 MusicXML 文件
5. **点击"发送到眼镜"**
6. **眼镜显示五线谱**（静止状态）
7. **说"开始"或点击"开始"按钮** → 开始播放

## 📚 详细文档

| 文档 | 用途 |
|------|------|
| [BUILD_GUIDE.md](BUILD_GUIDE.md) | 详细构建步骤 |
| [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md) | 当前开发状态 |
| [CONTROL_FLOW.md](CONTROL_FLOW.md) | 控制流程说明 |
| [TESTING.md](TESTING.md) | 测试指南 |

## ✅ 已完成的工作

- ✅ 基于实际 Rokid CXR SDK API 的完整实现
- ✅ 手机端：蓝牙连接、文件解析、数据发送
- ✅ 眼镜端：数据接收、五线谱渲染、自动播放
- ✅ 双重控制：语音 + 手机按钮
- ✅ 完整文档

## 🔍 关键代码位置

### 手机端
- `mobile/src/main/kotlin/com/musicxml/ar/mobile/CXRManager.kt` - CXR-M SDK 封装
- `mobile/src/main/kotlin/com/musicxml/ar/mobile/MainActivity.kt` - 主界面

### 眼镜端
- `glasses/src/main/kotlin/com/musicxml/ar/glasses/CXRService.kt` - CXR-S SDK 封装
- `glasses/src/main/kotlin/com/musicxml/ar/glasses/ScoreView.kt` - 五线谱渲染

## ⚠️ 注意事项

### 1. 语音控制
`VoiceController.kt` 中的语音意图需要根据实际 Rokid AI App 配置调整：
- Action 名称（第 20 行）
- Extra 键名（第 44 行）

### 2. 权限
首次运行时需要授予：
- 蓝牙权限
- 位置权限
- 存储权限

### 3. 设备连接
确保手机和眼镜已通过蓝牙配对

## 🐛 调试

查看日志：
```bash
# 手机端
adb -s <phone> logcat -s CXRManager:* MainActivity:*

# 眼镜端
adb -s <glasses> logcat -s CXRService:* ScoreView:*
```

## 💡 提示

- 如果 Gradle 同步失败，检查网络连接
- 如果连接失败，查看 Logcat 日志
- 如果语音不响应，使用手机按钮作为备用

## 🎉 开始吧！

打开 Android Studio，构建项目，然后开始测试！

有问题请查看详细文档或 Logcat 日志。
