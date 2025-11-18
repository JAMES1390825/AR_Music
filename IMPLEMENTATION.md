# MusicXML AR 眼镜播放系统 - 实现说明

## 项目概述

基于 Rokid CXR SDK 的 MusicXML 五线谱自动播放系统，实现手机端解析乐谱并传输到眼镜端，眼镜端完整渲染五线谱并自动滚动播放，支持语音控制暂停/继续。

## 架构设计

### 数据流

```
MusicXML 文件 
  → 手机端解析 (MusicXMLParser)
  → ScoreModel JSON
  → CXR-M SDK 传输
  → CXR-S SDK 接收
  → 眼镜端渲染播放 (ScoreView)
```

### 控制流

```
语音输入 ("暂停"/"继续")
  → Rokid AI Speech SDK
  → VoiceController
  → ScoreView.pause()/play()
```

## 核心实现

### 1. 五线谱渲染 (ScoreView)

**完整五线谱元素：**
- 五条标准线（间距 20px）
- 音符符头（椭圆形）
- 音符符干（根据音高自动调整方向）
- 升降号（♯/♭）
- 休止符（Z 形）

**音高计算：**
- 以 B4 为中心线
- 每个半音对应 10px（staffLineSpacing / 2）
- 使用 MIDI 音高值计算垂直位置

**自动滚动：**
- 基于 SystemClock.elapsedRealtime() 精确计时
- 滚动速度：200 像素/秒
- 实时高亮当前播放音符（红色）
- 只渲染可见范围内的音符（性能优化）

### 2. 播放控制

**时间管理：**
```kotlin
currentTimeSec = (SystemClock.elapsedRealtime() - startTimeMillis - accumulatedPauseTime) / 1000.0
```

**暂停/继续：**
- 暂停时记录 pausedTimeMillis
- 继续时累加暂停时长到 accumulatedPauseTime
- 保证时间连续性

### 3. 语音识别 (VoiceController)

**使用 Rokid AI Speech SDK：**
- 启用 VAD（语音活动检测）
- 监听 ASR 结果
- 关键词匹配：
  - "暂停" / "停止" → PAUSE
  - "继续" / "播放" / "开始" → RESUME

### 4. 数据传输 (CXR SDK)

**手机端 (CXR-M)：**
```kotlin
cxrClient.sendCustomMessage(MESSAGE_TYPE_SCORE, jsonBytes)
```

**眼镜端 (CXR-S)：**
```kotlin
override fun onCustomMessage(type: String, data: ByteArray) {
    if (type == MESSAGE_TYPE_SCORE) {
        handleScoreData(data)
    }
}
```

## SDK 依赖

### 手机端
- `com.rokid.glass:cxr-mobile:latest.release`
- `org.audiveris:proxymusic:4.0.1` (MusicXML 解析)

### 眼镜端
- `com.rokid.glass:cxr-glasses:latest.release`
- `com.rokid.ai:speech:latest.release` (语音识别)

## 关键配置

### Maven 仓库
```kotlin
maven { url = uri("https://nexus.rokid.com/repository/maven-public/") }
```

### 权限
**手机端：**
- INTERNET
- READ_EXTERNAL_STORAGE
- BLUETOOTH / BLUETOOTH_CONNECT
- ACCESS_FINE_LOCATION

**眼镜端：**
- INTERNET
- RECORD_AUDIO
- BLUETOOTH

## 测试文件

`test-files/simple-scale.xml` - C 大调音阶，用于基础测试

## 性能优化

1. **渲染优化**
   - 只绘制可见范围内的音符
   - 使用硬件加速
   - 60 FPS 刷新率

2. **内存优化**
   - 一次性传输完整乐谱数据
   - 无需持续连接
   - 本地计时驱动播放

3. **延迟优化**
   - 语音识别在眼镜端本地执行
   - 避免网络往返延迟

## 已知限制

1. 当前版本不支持：
   - 动态改变节拍/速度
   - Seek 到指定位置
   - 手势控制
   - 多声部复杂和弦（会线性化）

2. 五线谱渲染简化：
   - 符尾（beams）未实现
   - 连音线（ties/slurs）未实现
   - 装饰音未实现

## 下一步扩展

1. 完善五线谱渲染（符尾、连音线）
2. 支持多声部显示
3. 添加小节线和拍号显示
4. 优化复杂乐谱的布局算法
5. 添加播放进度指示器
