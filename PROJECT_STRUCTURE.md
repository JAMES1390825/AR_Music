# 项目结构说明

## 目录树

```
MusicXMLARPlayer/
├── mobile/                          # 手机端应用（CXR-M）
│   ├── src/main/
│   │   ├── kotlin/com/musicxml/ar/mobile/
│   │   │   ├── MainActivity.kt      # 主界面
│   │   │   ├── CXRManager.kt        # CXR-M SDK 封装
│   │   │   └── MusicXMLParser.kt    # MusicXML 解析器
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   └── activity_main.xml
│   │   │   └── values/
│   │   │       └── strings.xml
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── README.md
│
├── glasses/                         # 眼镜端应用（CXR-S）
│   ├── src/main/
│   │   ├── kotlin/com/musicxml/ar/glasses/
│   │   │   ├── ScoreActivity.kt     # 乐谱播放界面
│   │   │   ├── ScoreView.kt         # 五线谱渲染视图
│   │   │   ├── CXRService.kt        # CXR-S 数据接收服务
│   │   │   └── VoiceController.kt   # 语音控制器
│   │   ├── res/
│   │   │   └── values/
│   │   │       └── strings.xml
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── README.md
│
├── shared/                          # 共享模块
│   ├── src/main/kotlin/com/musicxml/ar/shared/
│   │   └── ScoreModel.kt            # 数据模型
│   └── build.gradle.kts
│
├── test-files/                      # 测试文件
│   └── simple-scale.xml             # C 大调音阶测试文件
│
├── build.gradle.kts                 # 根项目构建配置
├── settings.gradle.kts              # 项目设置
├── gradle.properties                # Gradle 属性
├── .gitignore
│
├── README.md                        # 项目概述
├── QUICKSTART.md                    # 快速开始指南
├── IMPLEMENTATION.md                # 实现说明
├── SDK_INTEGRATION.md               # SDK 集成指南
├── TESTING.md                       # 测试指南
├── TODO.md                          # 待办事项
└── PROJECT_STRUCTURE.md             # 本文件
```

## 模块说明

### mobile（手机端）

**职责：**
- 提供用户界面选择 MusicXML 文件
- 解析 MusicXML 为结构化数据
- 通过 CXR-M SDK 连接眼镜端
- 发送乐谱数据到眼镜端

**关键类：**
- `MainActivity`: 主界面，处理文件选择和发送
- `CXRManager`: 封装 CXR-M SDK，管理连接和数据传输
- `MusicXMLParser`: 使用 ProxyMusic 解析 MusicXML

**依赖：**
- Rokid CXR-M SDK
- ProxyMusic (MusicXML 解析)
- Gson (JSON 序列化)
- Kotlin Coroutines

### glasses（眼镜端）

**职责：**
- 接收来自手机端的乐谱数据
- 渲染完整五线谱
- 自动滚动播放
- 语音控制播放状态

**关键类：**
- `CXRService`: 后台服务，接收数据并启动播放界面
- `ScoreActivity`: 播放界面，管理 ScoreView 和 VoiceController
- `ScoreView`: 核心渲染类，实现五线谱绘制和自动播放
- `VoiceController`: 语音识别和命令处理

**依赖：**
- Rokid CXR-S SDK
- Rokid AI Speech SDK
- Gson (JSON 反序列化)
- Kotlin Coroutines

### shared（共享模块）

**职责：**
- 定义手机端和眼镜端共享的数据模型
- 提供 JSON 序列化/反序列化

**关键类：**
- `ScoreModel`: 乐谱数据模型
- `NoteModel`: 音符数据模型
- `TimeSignature`: 拍号模型
- `ControlMessage`: 控制消息模型

## 数据流

### 1. 文件选择和解析
```
用户选择文件
  → MainActivity.onActivityResult()
  → MusicXMLParser.parse()
  → ScoreModel
```

### 2. 数据传输
```
ScoreModel
  → ScoreModel.toJson()
  → CXRManager.sendScore()
  → CXR-M SDK
  → 网络传输
  → CXR-S SDK
  → CXRService.onCustomMessage()
  → ScoreModel.fromJson()
```

### 3. 播放渲染
```
ScoreModel
  → ScoreActivity
  → ScoreView
  → onDraw() 循环
  → 五线谱渲染 + 自动滚动
```

### 4. 语音控制
```
语音输入
  → Rokid AI Speech SDK
  → VoiceController.onAsrResult()
  → 命令识别
  → ScoreView.pause()/play()
```

## 关键技术点

### 五线谱渲染算法
- 音高到 Y 坐标映射
- 符干方向自动判断
- 升降号位置计算
- 可见范围裁剪

### 时间同步机制
- 使用 SystemClock.elapsedRealtime()
- 暂停时长累加
- 精确到毫秒级

### 语音识别
- 本地 ASR（低延迟）
- 关键词匹配
- 容错处理

### 性能优化
- 只渲染可见音符
- 硬件加速
- 60 FPS 刷新

## 配置文件

### build.gradle.kts
- 项目级：配置仓库和插件
- 模块级：配置依赖和编译选项

### AndroidManifest.xml
- 声明组件（Activity、Service）
- 配置权限
- 设置主题和启动模式

### proguard-rules.pro
- 保护 SDK 类不被混淆
- 保护数据模型
- 优化发布包大小

## 文档文件

- `README.md`: 项目概述和功能介绍
- `QUICKSTART.md`: 5 分钟快速开始指南
- `IMPLEMENTATION.md`: 详细实现说明
- `SDK_INTEGRATION.md`: SDK 集成步骤
- `TESTING.md`: 完整测试指南
- `TODO.md`: 待办事项和未来计划
- `PROJECT_STRUCTURE.md`: 本文件

## 开发工作流

1. **环境搭建**
   - 安装 Android Studio
   - 配置 Rokid SDK
   - 准备测试设备

2. **开发调试**
   - 修改代码
   - 本地构建
   - 安装到设备
   - 查看日志

3. **测试验证**
   - 运行测试用例
   - 性能分析
   - 问题修复

4. **发布准备**
   - 代码审查
   - 文档更新
   - 打包发布

## 扩展指南

### 添加新功能
1. 在对应模块创建新类
2. 更新数据模型（如需要）
3. 添加测试用例
4. 更新文档

### 优化渲染
1. 修改 `ScoreView.kt`
2. 调整渲染参数
3. 性能测试
4. 视觉验证

### 增强语音控制
1. 修改 `VoiceController.kt`
2. 添加新命令识别
3. 更新命令枚举
4. 测试识别率
