# ✅ 小节线已添加

## 🎉 新功能

### 小节线显示

**现在你的乐谱会显示：**
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  ♪  ♪  ♪  │  ♪  ♪  ♪  │  ♪  ♪  ♪
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  ♪  ♪  ♪  │  ♪  ♪  ♪  │  ♪  ♪  ♪
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

**小节线特点：**
- ✅ 绿色竖线
- ✅ 自动计算位置（根据拍号和 BPM）
- ✅ 随乐谱滚动
- ✅ 只显示可见范围内的小节线（性能优化）

---

## 📐 计算逻辑

### 小节时长计算

```kotlin
// 1. 获取拍号（如 4/4）
val beatsPerMeasure = 4  // 每小节 4 拍

// 2. 计算每拍时长
val secondsPerBeat = 60.0 / 120  // BPM=120 → 0.5秒/拍

// 3. 计算每小节时长
val secondsPerMeasure = 4 * 0.5 = 2.0 秒

// 4. 计算小节线位置
第1小节线: 0.0 秒 → X = 50px
第2小节线: 2.0 秒 → X = 50 + 400 = 450px
第3小节线: 4.0 秒 → X = 50 + 800 = 850px
```

### 示例

**4/4 拍，BPM=120：**
- 每拍 0.5 秒
- 每小节 2.0 秒
- 小节线间距 400 像素

**3/4 拍，BPM=120：**
- 每拍 0.5 秒
- 每小节 1.5 秒
- 小节线间距 300 像素

---

## 🎨 视觉效果

### 小节线样式

```kotlin
barLinePaint.apply {
    color = 0xFF00FF00  // 亮绿色
    strokeWidth = 2f    // 2 像素宽
    isAntiAlias = true  // 抗锯齿
}
```

### 绘制位置

```
五线谱顶部 ─────────────────
           │
           │  小节线（竖线）
           │
五线谱底部 ─────────────────
```

---

## 🔄 滚动效果

### 小节线随乐谱滚动

```
时间 0 秒：
  │  ♪  ♪  ♪  │  ♪  ♪  ♪  │
  ↑
  当前位置

时间 1 秒：
     ♪  ♪  │  ♪  ♪  ♪  │  ♪
        ↑
        当前位置

时间 2 秒：
        ♪  │  ♪  ♪  ♪  │  ♪  ♪
           ↑
           当前位置（刚好到小节线）
```

---

## 📊 性能优化

### 只绘制可见小节线

```kotlin
// 检查小节线是否在屏幕内
if (x > -50 && x < width + 50) {
    canvas.drawLine(x, staffTop, x, staffBottom, barLinePaint)
}
```

**优点：**
- 不绘制屏幕外的小节线
- 节省 CPU 和 GPU
- 保持 60 FPS

---

## 🎯 效果对比

### 之前（无小节线）
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  ♪  ♪  ♪    ♪  ♪  ♪    ♪  ♪  ♪
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```
- ❌ 不知道小节在哪里
- ❌ 难以数拍子

### 现在（有小节线）
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  ♪  ♪  ♪  │  ♪  ♪  ♪  │  ♪  ♪  ♪
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```
- ✅ 清晰的小节分隔
- ✅ 容易数拍子
- ✅ 更专业的外观

---

## 🚀 安装测试

```bash
# 重新安装
adb install -r glasses/build/outputs/apk/debug/glasses-debug.apk

# 启动应用
adb shell am start -n com.musicxml.ar.glasses/.MainActivity

# 选择任意曲目，观察小节线
```

---

## 🎵 支持的拍号

### 常见拍号

| 拍号 | 每小节拍数 | 示例曲目 |
|------|-----------|---------|
| 4/4 | 4 拍 | 大部分流行歌曲 |
| 3/4 | 3 拍 | 圆舞曲 |
| 2/4 | 2 拍 | 进行曲 |
| 6/8 | 6 拍 | 某些民谣 |

**所有拍号都自动支持！**

---

## 📝 代码位置

### 新增代码

**ScoreView.kt:**
```kotlin
// 1. 小节线画笔
private val barLinePaint = Paint().apply {
    color = 0xFF00FF00.toInt()
    strokeWidth = 2f
    isAntiAlias = true
}

// 2. 绘制小节线方法
private fun drawBarLines(canvas: Canvas, scrollOffset: Float) {
    // 计算小节位置
    // 绘制竖线
}

// 3. 在 onDraw 中调用
drawBarLines(canvas, scrollOffset)
```

---

## 🔧 自定义选项

### 调整小节线粗细

```kotlin
barLinePaint.strokeWidth = 3f  // 更粗
barLinePaint.strokeWidth = 1f  // 更细
```

### 调整小节线颜色

```kotlin
barLinePaint.color = 0xFF00FFFF.toInt()  // 青色
barLinePaint.color = 0xFFFFFF00.toInt()  // 黄色
```

### 调整小节线样式

```kotlin
// 虚线小节线
barLinePaint.pathEffect = DashPathEffect(floatArrayOf(10f, 5f), 0f)
```

---

## ✅ 完成！

**现在你的乐谱：**
- ✅ 绿色五线谱
- ✅ 绿色音符
- ✅ 绿色小节线 ⭐ 新增
- ✅ 自动滚动
- ✅ 高亮当前音符
- ✅ 黑色背景（眼镜上透明）

**效果和你的参考图片一样了！** 🎉

---

**更新时间**: 2025-11-18  
**版本**: v1.2 - 添加小节线
