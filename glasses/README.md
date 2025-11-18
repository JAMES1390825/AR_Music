# 眼镜端应用（CXR-S）

## 功能

- 接收来自手机端的乐谱数据
- 五线谱完整渲染
- 自动滚动播放
- 语音控制（暂停/继续）

## 核心类

### CXRService
后台服务，接收来自手机端的数据

使用 CXR-S SDK 监听自定义消息，接收到乐谱数据后启动 ScoreActivity

### ScoreActivity
乐谱播放界面

管理 ScoreView 和 VoiceController，处理播放生命周期

### ScoreView
五线谱渲染和播放核心

特性：
- 完整五线谱渲染（五线、符头、符干、升降号）
- 基于 SystemClock 的精确计时
- 自动滚动（水平滚动）
- 实时高亮当前音符
- 支持暂停/继续

渲染细节：
- 五线谱标准间距
- 音符位置基于音高精确计算
- 符干方向根据音高自动调整
- 休止符特殊渲染

### VoiceController
语音控制器

使用 Rokid AI Speech SDK 识别语音命令：
- "暂停" / "停止" → 暂停播放
- "继续" / "播放" / "开始" → 继续播放

## SDK 集成说明

需要集成两个 SDK：

1. **CXR-S SDK**（数据接收）
   - `com.rokid.glass:cxr-glasses:latest.release`
   - 用于接收手机端发送的数据

2. **Rokid AI Speech SDK**（语音识别）
   - `com.rokid.ai:speech:latest.release`
   - 用于本地语音识别

## 播放机制

1. 接收乐谱数据后自动启动 ScoreActivity
2. ScoreView 自动开始播放（play()）
3. 使用 SystemClock.elapsedRealtime() 作为时间基准
4. 每帧（~60 FPS）重绘，更新滚动位置和高亮
5. 语音命令实时控制播放状态

## 性能优化

- 只渲染可见范围内的音符
- 使用硬件加速
- 保持屏幕常亮避免休眠
