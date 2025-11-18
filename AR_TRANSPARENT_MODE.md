# 🎵 AR 透明模式 - 绿色五线谱

## ✅ 已更新为 AR 透明显示

### 🎨 视觉效果

**像 AR 导航一样，叠加在现实视野上：**

- ✅ **透明背景**：不遮挡现实视野
- ✅ **绿色五线谱**：亮绿色线条和音符
- ✅ **青色高亮**：当前播放音符用青色标记
- ✅ **清晰可读**：加粗线条，加大字体

---

## 🎯 设计理念

### 像纸质乐谱一样简单

**只显示必要的信息：**
- 五线谱线条
- 音符符头和符干
- 升降号标记
- 当前音符高亮

**不显示多余内容：**
- 无背景色
- 无边框
- 无装饰

### 适配 Rokid 眼镜

**绿色光波导优化：**
- 亮绿色 (#00FF00)：五线谱、音符、文字
- 青色 (#00FFFF)：当前播放音符高亮
- 透明背景：不遮挡视野

---

## 🎨 颜色方案

### 主色调
```kotlin
// 五线谱线条
staffPaint.color = 0xFF00FF00  // 亮绿色

// 普通音符
notePaint.color = 0xFF00FF00  // 亮绿色

// 当前播放音符
highlightPaint.color = 0xFF00FFFF  // 青色（更醒目）

// 文字（标题、升降号）
textPaint.color = 0xFF00FF00  // 亮绿色
```

### 背景
```kotlin
// 完全透明
setBackgroundColor(Color.TRANSPARENT)
window.setBackgroundDrawableResource(android.R.color.transparent)
```

---

## 📐 显示优化

### 线条加粗
```kotlin
staffPaint.strokeWidth = 3f  // 从 2f 增加到 3f
```

### 字体加大
```kotlin
textPaint.textSize = 36f  // 从 32f 增加到 36f
```

### 音符清晰
- 符头：椭圆形，清晰可辨
- 符干：加粗线条
- 升降号：大号字体

---

## 🎬 使用效果

### 曲目列表
```
透明背景
  ├── 绿色标题（24sp）
  └── 绿色副标题（16sp）
```

### 播放界面
```
透明背景
  ├── 绿色五线谱（5 条线）
  ├── 绿色音符（符头 + 符干）
  ├── 青色高亮（当前音符）
  └── 绿色升降号
```

---

## 🔄 对比

### 之前（白色背景）
```
❌ 白色背景遮挡视野
❌ 黑色五线谱不够醒目
❌ 红色高亮在绿色眼镜上不明显
```

### 现在（透明背景）
```
✅ 透明背景不遮挡视野
✅ 绿色五线谱清晰醒目
✅ 青色高亮更加明显
✅ 像 AR 导航一样自然
```

---

## 📱 安装测试

### 1. 重新安装

```bash
# 卸载旧版本
adb uninstall com.musicxml.ar.glasses

# 安装新版本（透明模式）
adb install glasses/build/outputs/apk/debug/glasses-debug.apk
```

### 2. 启动应用

```bash
adb shell am start -n com.musicxml.ar.glasses/.MainActivity
```

### 3. 观察效果

- **曲目列表**：绿色文字，透明背景
- **播放界面**：绿色五线谱，透明背景
- **现实视野**：完全可见，不被遮挡

---

## 🎯 预期效果

### 像 AR 导航一样

**参考你提供的图片：**
- 绿色信息叠加在现实视野上
- 不遮挡道路和环境
- 清晰可读，醒目但不刺眼

**你的乐谱应用：**
- 绿色五线谱叠加在现实视野上
- 不遮挡周围环境
- 清晰可读，专注练习

---

## 🔧 如果需要调整

### 调整颜色亮度

**更亮（更醒目）：**
```kotlin
color = 0xFFFFFFFF.toInt()  // 白色
```

**更暗（更柔和）：**
```kotlin
color = 0xFF00AA00.toInt()  // 深绿色
```

### 调整线条粗细

**更粗（更清晰）：**
```kotlin
strokeWidth = 4f
```

**更细（更精致）：**
```kotlin
strokeWidth = 2f
```

### 调整字体大小

**更大（更清晰）：**
```kotlin
textSize = 40f
```

**更小（更紧凑）：**
```kotlin
textSize = 32f
```

---

## 📊 技术实现

### 透明窗口

```kotlin
// AndroidManifest.xml
android:theme="@android:style/Theme.Translucent.NoTitleBar.Fullscreen"

// Activity
window.setBackgroundDrawableResource(android.R.color.transparent)

// View
setBackgroundColor(Color.TRANSPARENT)
```

### 绿色渲染

```kotlin
// 所有画笔使用绿色
Paint().apply {
    color = 0xFF00FF00.toInt()  // 亮绿色
    isAntiAlias = true  // 抗锯齿，更平滑
}
```

---

## ✅ 更新内容

### 修改的文件

1. **ScoreView.kt**
   - 背景：白色 → 透明
   - 五线谱：黑色 → 绿色
   - 音符：黑色 → 绿色
   - 高亮：红色 → 青色
   - 线条：2f → 3f
   - 字体：32f → 36f

2. **ScoreActivity.kt**
   - 背景：黑色 → 透明
   - 窗口：不透明 → 透明

3. **MainActivity.kt**
   - 背景：黑色 → 透明
   - 窗口：不透明 → 透明
   - 字体：20f/14f → 24f/16f

4. **AndroidManifest.xml**
   - 主题：不透明 → 透明

---

## 🎉 完成！

**现在你的应用：**
- ✅ 透明背景，不遮挡视野
- ✅ 绿色五线谱，清晰醒目
- ✅ 像 AR 导航一样自然
- ✅ 适合 Rokid 眼镜使用

**就像纸质乐谱一样简单，但是是 AR 的！** 🎵

---

**更新时间**: 2025-11-18  
**版本**: v1.1 - AR 透明模式
