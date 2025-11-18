# 🚀 快速开始指南

## ✅ 编译成功！

你的 Rokid 眼镜端 AR 乐谱 APK 已经成功编译。

---

## 📦 APK 位置

```
glasses/build/outputs/apk/debug/glasses-debug.apk
```

---

## 📱 安装到 Rokid 眼镜

### 方法1：使用 ADB（推荐）

```bash
# 1. 连接 Rokid 眼镜到电脑（USB 或 WiFi ADB）
adb devices

# 2. 安装 APK
adb install glasses/build/outputs/apk/debug/glasses-debug.apk

# 3. 启动应用
adb shell am start -n com.musicxml.ar.glasses/.MainActivity
```

### 方法2：使用 Android Studio

1. 连接 Rokid 眼镜
2. 在 Android Studio 中点击 Run (▶️)
3. 选择 Rokid 设备
4. 等待安装完成

---

## 🎵 使用应用

### 1. 启动应用

在 Rokid 眼镜上找到"AR乐谱"图标，点击启动。

### 2. 选择曲目

你会看到 5 首内置曲目：
- C大调音阶
- 小星星
- 欢乐颂
- 玛丽有只小羊羔
- 生日快乐

点击任意曲目开始播放。

### 3. 控制播放

- **自动播放**：选择曲目后自动开始
- **暂停/继续**：点击屏幕
- **返回列表**：按返回键

---

## 🔧 配置云端下载（可选）

### 1. 准备云端存储

选择一个云存储方案：

#### 阿里云 OSS（推荐）
```bash
# 1. 创建 Bucket（公共读）
# 2. 上传 5 个 XML 文件到 scores/ 目录
# 3. 获取公开 URL
```

#### GitHub（免费）
```bash
# 1. 创建公开仓库
# 2. 创建 scores/ 目录
# 3. 上传 XML 文件
# 4. 使用 raw.githubusercontent.com URL
```

### 2. 修改配置

编辑 `glasses/src/main/kotlin/com/musicxml/ar/glasses/ScoreConfig.kt`：

```kotlin
object ScoreConfig {
    const val USE_CLOUD = true  // 改为 true
    
    // 改为你的 URL
    const val CLOUD_BASE_URL = "https://your-bucket.oss-cn-hangzhou.aliyuncs.com/scores"
    
    const val ENABLE_FALLBACK = true  // 保持 true
}
```

### 3. 重新编译

```bash
./gradlew :glasses:assembleDebug
```

### 4. 重新安装

```bash
adb install -r glasses/build/outputs/apk/debug/glasses-debug.apk
```

---

## 📝 添加新曲目

### 方法1：添加到本地 assets

1. 将 MusicXML 文件放入：
   ```
   glasses/src/main/assets/scores/your-song.xml
   ```

2. 编辑 `glasses/src/main/kotlin/com/musicxml/ar/glasses/data/AssetsDataSource.kt`：
   ```kotlin
   ScoreInfo(
       id = "6",
       title = "你的曲目",
       composer = "作曲家",
       fileName = "your-song.xml",
       bpm = 120,
       difficulty = "初级",
       description = "描述"
   )
   ```

3. 重新编译

### 方法2：添加到云端

1. 上传 XML 到云端
2. 编辑 `CloudDataSource.kt` 添加曲目信息
3. 重新编译

---

## 🐛 故障排除

### 问题1：编译失败

```bash
# 清理并重新编译
./gradlew clean
./gradlew :glasses:assembleDebug
```

### 问题2：安装失败

```bash
# 卸载旧版本
adb uninstall com.musicxml.ar.glasses

# 重新安装
adb install glasses/build/outputs/apk/debug/glasses-debug.apk
```

### 问题3：应用闪退

```bash
# 查看日志
adb logcat | grep "MainActivity\|ScoreActivity\|ScoreView"
```

### 问题4：云端下载失败

1. 检查网络连接
2. 检查 URL 是否正确
3. 检查文件是否存在
4. 查看日志：`adb logcat | grep CloudDataSource`

---

## 📊 项目状态

### ✅ 已完成

- [x] 纯眼镜端独立运行
- [x] 5 首内置曲目
- [x] MusicXML 解析
- [x] 五线谱渲染
- [x] 自动滚动播放
- [x] 云端下载支持
- [x] 智能降级
- [x] 触摸控制

### ⏳ 未来计划

- [ ] 语音控制
- [ ] 手势控制
- [ ] 更多曲目
- [ ] 节拍器
- [ ] 速度调节
- [ ] 多声部支持

---

## 📚 相关文档

- **详细文档**: `GLASSES_APP_README.md`
- **项目结构**: 查看 `glasses/` 目录
- **配置说明**: `ScoreConfig.kt`
- **数据源**: `glasses/src/main/kotlin/com/musicxml/ar/glasses/data/`

---

## 🎉 恭喜！

你已经成功构建了一个纯眼镜端的 AR 乐谱应用！

**下一步：**
1. 安装到 Rokid 眼镜测试
2. 配置云端下载（可选）
3. 添加更多曲目
4. 根据需求定制功能

**需要帮助？**
- 查看日志：`adb logcat`
- 检查代码：所有源码都有详细注释
- 参考文档：`GLASSES_APP_README.md`

---

**祝你使用愉快！** 🎵🎶
