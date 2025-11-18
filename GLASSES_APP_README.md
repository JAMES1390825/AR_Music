# Rokid 眼镜端 AR 乐谱 APK

## 项目简介

这是一个**纯眼镜端独立运行**的 AR 乐谱显示应用，用户戴上 Rokid 眼镜即可使用，无需手机配合。

### 核心特性

- ✅ **独立运行**：不依赖手机 App，不修改 Rokid 官方 App
- ✅ **云端曲库**：支持从云端下载 MusicXML 文件（可配置）
- ✅ **本地缓存**：内置 5 首练习曲，无需网络即可使用
- ✅ **自动滚动**：根据 BPM 自动滚动显示乐谱
- ✅ **简单交互**：点击屏幕暂停/继续播放

---

## 快速开始

### 1. 环境要求

- **Android Studio**: Hedgehog (2023.1.1) 或更高版本
- **JDK**: 17（已验证）
- **Gradle**: 8.3.2
- **Kotlin**: 1.9.24
- **目标设备**: Rokid 眼镜（Android 9+，minSdk 28）

### 2. 编译项目

```bash
# 克隆项目
cd MusicXML-AR-Glasses

# 编译 APK
./gradlew :glasses:assembleDebug

# 生成的 APK 位置
# glasses/build/outputs/apk/debug/glasses-debug.apk
```

### 3. 安装到眼镜

```bash
# 通过 ADB 安装
adb install glasses/build/outputs/apk/debug/glasses-debug.apk

# 或在 Android Studio 中直接运行
```

### 4. 使用应用

1. 戴上 Rokid 眼镜
2. 启动"AR乐谱"应用
3. 从列表中选择曲目
4. 自动开始播放
5. 点击屏幕暂停/继续

---

## 项目结构

```
MusicXML-AR-Glasses/
├── glasses/                              # 眼镜端模块（主模块）
│   ├── src/main/
│   │   ├── kotlin/com/musicxml/ar/glasses/
│   │   │   ├── MainActivity.kt           # 曲目列表界面
│   │   │   ├── ScoreActivity.kt          # 乐谱播放界面
│   │   │   ├── ScoreView.kt              # 五线谱渲染视图
│   │   │   ├── ScoreConfig.kt            # 数据源配置
│   │   │   └── data/
│   │   │       ├── ScoreInfo.kt          # 曲目信息
│   │   │       ├── ScoreDataSource.kt    # 数据源接口
│   │   │       ├── AssetsDataSource.kt   # 本地 assets 实现
│   │   │       ├── CloudDataSource.kt    # 云端下载实现
│   │   │       └── ScoreRepository.kt    # 统一数据访问
│   │   ├── assets/scores/                # 内置曲目（5 首）
│   │   │   ├── c-major-scale.xml
│   │   │   ├── twinkle.xml
│   │   │   ├── ode-to-joy.xml
│   │   │   ├── mary-lamb.xml
│   │   │   └── happy-birthday.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── shared/                               # 共享数据模型
│   └── src/main/kotlin/com/musicxml/ar/shared/
│       └── ScoreModel.kt                 # 乐谱数据结构
└── build.gradle.kts
```

---

## 内置曲目

| 序号 | 曲名 | 作曲家 | 难度 | 文件名 |
|------|------|--------|------|--------|
| 1 | C大调音阶 | 练习曲 | 入门 | c-major-scale.xml |
| 2 | 小星星 | 法国民谣 | 初级 | twinkle.xml |
| 3 | 欢乐颂 | 贝多芬 | 初级 | ode-to-joy.xml |
| 4 | 玛丽有只小羊羔 | 美国民谣 | 入门 | mary-lamb.xml |
| 5 | 生日快乐 | 传统歌曲 | 初级 | happy-birthday.xml |

---

## 配置云端下载

### 1. 修改配置文件

编辑 `glasses/src/main/kotlin/com/musicxml/ar/glasses/ScoreConfig.kt`：

```kotlin
object ScoreConfig {
    // 启用云端下载
    const val USE_CLOUD = true
    
    // 配置你的云端 URL
    const val CLOUD_BASE_URL = "https://your-bucket.oss-cn-hangzhou.aliyuncs.com/scores"
    
    // 启用智能降级（云端失败时使用本地）
    const val ENABLE_FALLBACK = true
}
```

### 2. 支持的云端方案

#### 阿里云 OSS
```kotlin
const val CLOUD_BASE_URL = "https://your-bucket.oss-cn-hangzhou.aliyuncs.com/scores"
```

#### 腾讯云 COS
```kotlin
const val CLOUD_BASE_URL = "https://your-bucket-1234567890.cos.ap-guangzhou.myqcloud.com/scores"
```

#### GitHub
```kotlin
const val CLOUD_BASE_URL = "https://raw.githubusercontent.com/user/repo/main/scores"
```

#### Gitee
```kotlin
const val CLOUD_BASE_URL = "https://gitee.com/user/repo/raw/master/scores"
```

### 3. 上传曲目文件

将 MusicXML 文件上传到云端，确保文件名与配置一致：
- `c-major-scale.xml`
- `twinkle.xml`
- `ode-to-joy.xml`
- `mary-lamb.xml`
- `happy-birthday.xml`

### 4. 重新编译

```bash
./gradlew :glasses:assembleDebug
```

---

## 技术细节

### 数据源架构

项目采用**策略模式**设计，支持灵活切换数据源：

```
ScoreRepository (统一入口)
    ↓
ScoreDataSource (接口)
    ↓
├── AssetsDataSource (本地 assets)
└── CloudDataSource (云端下载)
```

### 智能降级

当 `ENABLE_FALLBACK = true` 时：
1. 优先尝试云端下载
2. 云端失败自动使用本地 assets
3. 保证应用始终可用

### MusicXML 解析

简化版解析器，提取关键信息：
- 标题、作曲家
- 节拍（BPM）、拍号
- 音符（音高、时值、时间戳）

### 渲染算法

- **五线谱绘制**：标准五线谱布局
- **滚动算法**：基于 BPM 计算滚动速度
- **实时高亮**：当前播放音符红色高亮
- **帧率优化**：60 FPS 流畅渲染

---

## 常见问题

### Q: 如何添加新曲目？

**A:** 两种方式：

1. **本地添加**：
   - 将 MusicXML 文件放入 `glasses/src/main/assets/scores/`
   - 在 `AssetsDataSource.kt` 的 `getScoreList()` 中添加曲目信息
   - 重新编译

2. **云端添加**：
   - 上传 MusicXML 到云端
   - 在 `CloudDataSource.kt` 的 `getScoreList()` 中添加曲目信息
   - 重新编译

### Q: 如何调整滚动速度？

**A:** 修改 `ScoreView.kt`：

```kotlin
private val scrollSpeed = 200f  // 像素/秒，增大=更快
```

### Q: 如何更改显示颜色？

**A:** 修改 `ScoreView.kt` 中的画笔颜色：

```kotlin
// 适配 Rokid 绿色光波导
private val notePaint = Paint().apply {
    color = 0xFF00FF00.toInt()  // 绿色
}
```

### Q: 应用会影响 Rokid AI App 吗？

**A:** 不会。本应用：
- 不使用 CXR-S SDK 的连接功能
- 不监听系统广播
- 完全独立运行
- 与 Rokid AI App 和平共存

---

## 开发计划

### 当前版本 (v1.0)
- ✅ 基础乐谱显示
- ✅ 自动滚动播放
- ✅ 云端下载支持
- ✅ 5 首内置曲目

### 未来版本
- ⏳ 语音控制（"播放小星星"）
- ⏳ 手势控制（滑动快进/快退）
- ⏳ 更多曲目（50+ 首）
- ⏳ 节拍器功能
- ⏳ 播放速度调节
- ⏳ 多声部支持

---

## 许可证

MIT License

---

## 联系方式

如有问题或建议，请提交 Issue。
