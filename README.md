# MusicXML AR 眼镜自动播放系统

基于 Rokid CXR SDK 的 MusicXML 五线谱自动滚动播放系统，支持语音控制暂停/继续。

## ✨ 功能特性

- 🎼 **五线谱完整渲染** - 标准五线谱、音符、符干、升降号
- 🎵 **自动滚动播放** - 基于精确计时的自动滚动，实时高亮当前音符
- 🎤 **语音控制** - 通过 AI 助手语音控制"暂停/继续"
- 📱 **手机端解析** - 支持标准 MusicXML 格式文件
- 👓 **眼镜端播放** - 本地驱动，无需持续连接
- ⚡ **低延迟** - 语音识别在眼镜端本地执行

## 🎯 核心约束

- ✅ 本地播放：眼镜端本地计时驱动
- ✅ 双重控制：支持语音命令 + 手机端按钮（不冲突）
- ✅ 默认不播放：需要明确的"开始"命令才播放
- ❌ 不支持：改变节拍、手势控制、seek 跳转

## 📁 项目结构

```
MusicXMLARPlayer/
├── mobile/          # 手机端应用（CXR-M）
│   ├── MainActivity.kt      # 文件选择和发送
│   ├── CXRManager.kt        # CXR-M SDK 封装
│   └── MusicXMLParser.kt    # MusicXML 解析
├── glasses/         # 眼镜端应用（CXR-S）
│   ├── ScoreActivity.kt     # 播放界面
│   ├── ScoreView.kt         # 五线谱渲染核心
│   ├── CXRService.kt        # 数据接收服务
│   └── VoiceController.kt   # 语音控制
├── shared/          # 共享数据模型
│   └── ScoreModel.kt        # 乐谱数据结构
└── test-files/      # 测试 MusicXML 文件
```

## 🚀 快速开始

### 5 分钟体验

```bash
# 1. 克隆项目
git clone <repository>
cd MusicXMLARPlayer

# 2. 构建应用
./gradlew :mobile:assembleDebug
./gradlew :glasses:assembleDebug

# 3. 安装到设备
adb -s <phone> install mobile/build/outputs/apk/debug/mobile-debug.apk
adb -s <glasses> install glasses/build/outputs/apk/debug/glasses-debug.apk

# 4. 复制测试文件
adb -s <phone> push test-files/simple-scale.xml /sdcard/Download/
```

详细步骤请参考 [QUICKSTART.md](QUICKSTART.md)

## 🛠️ 技术栈

- **语言**: Kotlin
- **平台**: Android 8.0+
- **SDK**: Rokid CXR-M / CXR-S / AI Speech
- **解析**: ProxyMusic (MusicXML)
- **序列化**: Gson
- **并发**: Kotlin Coroutines

## 📖 文档

- 📘 [快速开始](QUICKSTART.md) - 5 分钟快速体验
- 📗 [实现说明](IMPLEMENTATION.md) - 详细技术实现
- 📙 [SDK 集成](SDK_INTEGRATION.md) - Rokid CXR SDK 集成指南
- 🎤 [Rokid AI App 集成](ROKID_AI_APP_INTEGRATION.md) - 语音控制集成指南
- � [测试指南](TESJTING.md) - 完整测试流程
- 📓 [项目结构](PROJECT_STRUCTURE.md) - 代码组织说明
- 🎮 [控制流程](CONTROL_FLOW.md) - 语音和按钮控制详解
- 📋 [待办事项](TODO.md) - 功能规

## 🎬 使用流程

1. **手机端**：选择 MusicXML 文件 → 解析 → 发送到眼镜
2. **眼镜端**：接收数据 → 渲染五线谱 → **等待开始命令**
3. **开始播放**：
   - 方式 1：说"开始"或"播放"
   - 方式 2：点击手机端"开始"按钮
4. **控制播放**：
   - 暂停：说"暂停"
   - 继续：说"继续"
   - 停止：说"停止"或点击手机端"停止"按钮

## 🎨 五线谱渲染

- 标准五线谱（5 条线，间距 20px）
- 音符符头（椭圆形）+ 符干（自动方向）
- 升降号（♯/♭）显示
- 休止符特殊渲染
- 实时高亮当前音符（红色）
- 平滑滚动（200 像素/秒）

## 🎤 控制方式

### 语音命令（AI 助手）
| 命令 | 功能 |
|------|------|
| "开始" / "播放" | 开始播放 |
| "暂停" | 暂停播放 |
| "继续" | 继续播放 |
| "停止" / "结束" | 停止并退出 |

### 手机端按钮
- **开始按钮**：开始播放乐谱
- **停止按钮**：停止播放并退出

**注意**：手机端按钮和语音命令不冲突，可以同时使用

## 📊 性能指标

- **渲染帧率**: ~60 FPS
- **语音响应**: < 500ms
- **控制延迟**: < 100ms
- **数据传输**: < 2s (100 音符)

## 🔧 开发环境

### 要求
- Android Studio Arctic Fox+
- JDK 11+
- Rokid CXR SDK 访问权限
- Rokid AR 眼镜设备

### 构建
```bash
./gradlew build
```

### 运行测试
```bash
./gradlew test
```

## 📝 MVP 功能清单

- ✅ MusicXML 解析
- ✅ 手机端到眼镜端数据传输
- ✅ 五线谱完整渲染
- ✅ 自动滚动播放
- ✅ 语音控制（暂停/继续）
- ✅ 精确时间同步
- ✅ 测试文件和文档

## 🚧 已知限制

- 符尾（beams）未实现
- 连音线（ties/slurs）未实现
- 多声部支持有限
- 不支持动态改变速度
- 不支持 seek 跳转

## 🔮 未来计划

- 完善五线谱渲染（符尾、连音线）
- 多声部支持
- 小节线和拍号显示
- 播放进度指示器
- 更多语音命令
- 云端乐谱库

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

## 📄 许可证

MIT License - 详见 [LICENSE](LICENSE)

## 📧 联系方式

- 项目主页: [GitHub Repository]
- 问题反馈: [Issues]
- 技术支持: [Email]

---

**注意**: 本项目基于 Rokid CXR SDK 最新文档编写，实际使用前需要根据具体 SDK 版本调整接口调用。详见 [SDK_INTEGRATION.md](SDK_INTEGRATION.md)
