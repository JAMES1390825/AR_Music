# 测试指南

## 测试环境准备

### 硬件要求
- Android 手机（Android 8.0+）
- Rokid AR 眼镜（支持 CXR-S SDK）
- 确保手机和眼镜已配对

### 软件要求
- Android Studio Arctic Fox+
- JDK 11+
- Rokid CXR SDK 已配置

## 构建步骤

1. **克隆项目**
   ```bash
   git clone <repository>
   cd MusicXMLARPlayer
   ```

2. **配置 SDK**
   - 参考 `SDK_INTEGRATION.md` 配置 Rokid SDK
   - 确认 Maven 仓库可访问

3. **构建应用**
   ```bash
   # 构建手机端
   ./gradlew :mobile:assembleDebug
   
   # 构建眼镜端
   ./gradlew :glasses:assembleDebug
   ```

4. **安装应用**
   ```bash
   # 安装到手机
   adb -s <phone_device_id> install mobile/build/outputs/apk/debug/mobile-debug.apk
   
   # 安装到眼镜
   adb -s <glasses_device_id> install glasses/build/outputs/apk/debug/glasses-debug.apk
   ```

## 测试用例

### 测试 1: 基础连接测试

**目的：** 验证手机和眼镜能够建立连接

**步骤：**
1. 启动眼镜端应用（CXRService 自动启动）
2. 启动手机端应用
3. 观察手机端状态文本

**预期结果：**
- 手机端显示"眼镜已连接"
- Logcat 显示连接成功日志

**失败排查：**
- 检查蓝牙是否开启
- 检查设备是否配对
- 查看 Logcat 错误信息

### 测试 2: MusicXML 解析测试

**目的：** 验证 MusicXML 文件能够正确解析

**步骤：**
1. 将 `test-files/simple-scale.xml` 复制到手机存储
2. 点击"选择 MusicXML 文件"
3. 选择测试文件

**预期结果：**
- 状态显示"解析成功: Simple C Major Scale (8 个音符)"
- "发送到眼镜"按钮变为可用

**失败排查：**
- 检查文件格式是否正确
- 查看 Logcat 中的解析错误
- 确认 ProxyMusic 库已正确依赖

### 测试 3: 数据传输测试

**目的：** 验证乐谱数据能够传输到眼镜端

**步骤：**
1. 完成测试 2
2. 点击"发送到眼镜"按钮
3. 观察眼镜端

**预期结果：**
- 手机端显示"发送成功"
- 眼镜端自动启动 ScoreActivity
- 眼镜端显示五线谱

**失败排查：**
- 检查连接状态
- 查看两端 Logcat 日志
- 确认消息类型匹配

### 测试 4: 五线谱渲染测试

**目的：** 验证五线谱正确渲染

**步骤：**
1. 完成测试 3
2. 观察眼镜端显示

**检查项：**
- [ ] 五条线清晰可见
- [ ] 音符位置正确（C-D-E-F-G-A-B-C）
- [ ] 音符符头和符干正确
- [ ] 标题显示正确

### 测试 5: 自动播放测试

**目的：** 验证自动滚动播放功能

**步骤：**
1. 完成测试 3
2. 观察播放过程

**检查项：**
- [ ] 乐谱自动从右向左滚动
- [ ] 当前音符高亮显示（红色）
- [ ] 滚动速度平滑
- [ ] 播放完成后停止

**性能检查：**
- 帧率应保持在 ~60 FPS
- 无明显卡顿
- 无内存泄漏

### 测试 6: 语音控制测试

**目的：** 验证语音暂停/继续功能

**步骤：**
1. 完成测试 3，等待播放开始
2. 说"暂停"
3. 观察播放状态
4. 说"继续"
5. 观察播放状态

**预期结果：**
- 说"暂停"后滚动停止，高亮保持
- 说"继续"后从暂停位置继续播放
- 时间连续，无跳跃

**失败排查：**
- 检查麦克风权限
- 确认 Speech SDK 已初始化
- 查看 VoiceController 日志
- 尝试不同说法（"停止"、"播放"、"开始"）

### 测试 7: 噪声环境测试

**目的：** 验证语音识别在噪声环境下的鲁棒性

**步骤：**
1. 在有背景音的环境中重复测试 6
2. 尝试不同音量和语速

**检查项：**
- [ ] 正常音量能识别
- [ ] 较小音量能识别
- [ ] 背景音不会误触发

### 测试 8: 边界情况测试

**测试用例：**

1. **空文件**
   - 选择空的或损坏的 MusicXML 文件
   - 预期：显示错误提示

2. **超长乐谱**
   - 使用包含 100+ 音符的文件
   - 预期：正常播放，性能稳定

3. **断开连接**
   - 播放过程中关闭手机端应用
   - 预期：眼镜端继续播放（本地驱动）

4. **重复发送**
   - 连续发送多次相同乐谱
   - 预期：每次都能正常播放

## 性能基准

### 延迟指标
- 语音识别响应：< 500ms
- 暂停/继续响应：< 100ms
- 数据传输时间：< 2s（100 音符）

### 资源使用
- 眼镜端 CPU：< 30%
- 眼镜端内存：< 100MB
- 电池消耗：正常播放模式

## 日志收集

### 关键日志标签
```bash
# 手机端
adb -s <phone> logcat -s CXRManager:* MainActivity:* MusicXMLParser:*

# 眼镜端
adb -s <glasses> logcat -s CXRService:* ScoreActivity:* ScoreView:* VoiceController:*
```

### 完整日志
```bash
# 手机端
adb -s <phone> logcat > mobile.log

# 眼镜端
adb -s <glasses> logcat > glasses.log
```

## 问题报告

发现问题时请提供：
1. 测试用例编号
2. 复现步骤
3. 预期结果 vs 实际结果
4. 日志文件
5. 设备信息（型号、系统版本）
6. SDK 版本

## 自动化测试（未来）

计划添加：
- 单元测试（MusicXMLParser、ScoreModel）
- UI 测试（Espresso）
- 性能测试（帧率、内存）
- 集成测试（端到端）
