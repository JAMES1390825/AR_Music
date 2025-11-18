# 手机端应用（CXR-M）

## 功能

- 选择 MusicXML 文件
- 解析 MusicXML 为结构化数据
- 通过 CXR-M SDK 连接眼镜端
- 发送乐谱数据到眼镜端

## 核心类

### MainActivity
主界面，处理文件选择和发送逻辑

### CXRManager
封装 Rokid CXR-M SDK 的连接和数据传输功能

关键方法：
- `connect()`: 连接到眼镜端
- `sendScore()`: 发送乐谱数据
- `disconnect()`: 断开连接

### MusicXMLParser
解析 MusicXML 文件为 ScoreModel

使用 ProxyMusic 库解析标准 MusicXML 格式，提取：
- 音符音高、时值
- 节拍、速度
- 小节信息

## SDK 集成说明

需要在项目中配置 Rokid CXR-M SDK：

1. 在 `build.gradle.kts` 中添加 maven 仓库
2. 添加依赖：`com.rokid.glass:cxr-mobile:latest.release`
3. 在 AndroidManifest.xml 中添加必要权限

## 使用流程

1. 启动应用，自动连接眼镜
2. 点击"选择 MusicXML 文件"
3. 选择本地 MusicXML 文件
4. 等待解析完成
5. 点击"发送到眼镜"
6. 眼镜端自动开始播放
