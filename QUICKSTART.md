# 快速开始

## 5 分钟快速体验

### 前提条件
- ✅ Android 手机（Android 8.0+）
- ✅ Rokid AR 眼镜
- ✅ 手机和眼镜已配对
- ✅ Android Studio 已安装

### 步骤 1: 克隆项目
```bash
git clone <repository>
cd MusicXMLARPlayer
```

### 步骤 2: 配置 SDK
1. 打开 `SDK_INTEGRATION.md`
2. 按照说明配置 Rokid SDK Maven 仓库
3. 确认依赖版本

### 步骤 3: 构建应用
```bash
# 构建手机端
./gradlew :mobile:assembleDebug

# 构建眼镜端
./gradlew :glasses:assembleDebug
```

### 步骤 4: 安装应用
```bash
# 查看设备列表
adb devices

# 安装到手机
adb -s <phone_device_id> install mobile/build/outputs/apk/debug/mobile-debug.apk

# 安装到眼镜
adb -s <glasses_device_id> install glasses/build/outputs/apk/debug/glasses-debug.apk
```

### 步骤 5: 准备测试文件
```bash
# 将测试文件复制到手机
adb -s <phone_device_id> push test-files/simple-scale.xml /sdcard/Download/
```

### 步骤 6: 运行测试

1. **启动眼镜端应用**
   - 在眼镜上找到并启动 "MusicXML AR Player"
   - 服务会在后台运行

2. **启动手机端应用**
   - 在手机上启动 "MusicXML Player"
   - 等待显示"眼镜已连接"

3. **选择文件**
   - 点击"选择 MusicXML 文件"
   - 选择 `/sdcard/Download/simple-scale.xml`
   - 等待解析完成

4. **发送到眼镜**
   - 点击"发送到眼镜"
   - 眼镜端显示五线谱，**但不会自动播放**

5. **开始播放**
   - 方式 1：说"开始"或"播放"
   - 方式 2：点击手机端"开始"按钮

6. **控制播放**
   - 暂停：说"暂停"
   - 继续：说"继续"
   - 停止：说"停止"或点击手机端"停止"按钮

## 预期效果

### 手机端
- 显示连接状态
- 显示解析结果
- 显示发送状态
- 发送成功后"开始"和"停止"按钮可用

### 眼镜端
- 显示完整五线谱（5 条线）
- 显示 8 个音符（C-D-E-F-G-A-B-C）
- **初始静止，等待开始命令**
- 开始后从右向左滚动
- 当前音符红色高亮
- 语音控制和手机按钮都响应

## 常见问题

### Q: 连接失败？
**A:** 
1. 检查蓝牙是否开启
2. 确认设备已配对
3. 重启两端应用
4. 查看 Logcat 日志

### Q: 解析失败？
**A:**
1. 确认文件格式正确（MusicXML 3.x）
2. 检查文件路径
3. 查看解析错误信息

### Q: 语音不响应？
**A:**
1. 检查麦克风权限
2. 确认 Speech SDK 已初始化
3. 尝试大声清晰地说"开始"、"暂停"、"继续"、"停止"
4. 查看 VoiceController 日志
5. 如果语音不行，可以用手机端按钮控制

### Q: 渲染不正确？
**A:**
1. 检查眼镜分辨率设置
2. 调整 ScoreView 参数
3. 查看渲染日志

## 下一步

- 📖 阅读 [IMPLEMENTATION.md](IMPLEMENTATION.md) 了解实现细节
- 🧪 运行完整测试套件（参考 [TESTING.md](TESTING.md)）
- 🔧 根据实际 SDK 调整代码（参考 [SDK_INTEGRATION.md](SDK_INTEGRATION.md)）
- ✨ 添加自己的功能（参考 [TODO.md](TODO.md)）

## 获取帮助

- 查看项目文档
- 搜索 Issues
- 提交 Bug 报告
- 联系开发者

## 视频教程

（待添加）

## 示例截图

（待添加）
