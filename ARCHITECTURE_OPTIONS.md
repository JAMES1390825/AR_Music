# 架构方案对比

## 方案 A：手机端 + 眼镜端（当前实现）

### 架构
```
手机 App (MusicXML 解析) 
  ↓ CXR-M SDK
眼镜 App (五线谱渲染 + 播放)
  ↑ Rokid AI Speech SDK (语音控制)
```

### 优点
- ✅ 手机端处理复杂解析（性能好）
- ✅ 手机端可以管理乐谱库
- ✅ 手机端提供备用控制按钮

### 缺点
- ❌ 需要开发两个 App
- ❌ 需要手机和眼镜配对连接
- ❌ 依赖 CXR SDK 连接稳定性

### 适用场景
- 需要管理大量乐谱
- 需要手机端界面选择文件
- 需要手机端备用控制

---

## 方案 B：纯眼镜端 + Rokid AI App（推荐简化方案）

### 架构
```
Rokid AI App (语音控制)
  ↓ Intent / Broadcast
眼镜独立 App (MusicXML 解析 + 五线谱渲染 + 播放)
  ↑ 本地文件系统
```

### 优点
- ✅ 只需开发一个 App（眼镜端）
- ✅ 无需手机配对
- ✅ 完全独立运行
- ✅ 利用 Rokid AI App 的语音能力

### 缺点
- ❌ 眼镜端需要处理 MusicXML 解析（性能要求）
- ❌ 文件管理在眼镜端（不如手机方便）
- ❌ 依赖 Rokid AI App 的语音意图识别

### 适用场景
- 简单演示和测试
- 固定的几个乐谱文件
- 不需要频繁更换乐谱

---

## 方案 C：纯眼镜端 + 内置语音（完全独立）

### 架构
```
眼镜独立 App
  ├── MusicXML 解析
  ├── 五线谱渲染 + 播放
  └── Rokid Speech SDK (内置语音)
```

### 优点
- ✅ 完全独立，无任何外部依赖
- ✅ 只需一个 App
- ✅ 语音识别在本地

### 缺点
- ❌ 眼镜端性能压力大
- ❌ 文件管理不便
- ❌ 需要集成 Speech SDK

### 适用场景
- 完全离线使用
- 固定乐谱
- 演示场景

---

## 推荐方案

### 如果你有 Rokid AI App → **选择方案 B**

**理由**：
1. 开发量最小（只需眼镜端 App）
2. 利用现有的 Rokid AI App 语音能力
3. 无需手机配对

**实现要点**：
- 眼镜端 App 注册语音意图（通过 Rokid AI App）
- 乐谱文件预先放在眼镜存储中
- 通过语音选择和控制播放

### 如果没有 Rokid AI App → **选择方案 C**

**理由**：
1. 完全独立
2. 直接使用 Speech SDK

---

## 方案 B 详细实现

### 1. 眼镜端 App 结构

```
glasses-standalone/
├── MainActivity.kt          # 文件选择界面
├── ScoreActivity.kt         # 播放界面
├── ScoreView.kt            # 五线谱渲染
├── MusicXMLParser.kt       # 本地解析
└── RokidAIIntegration.kt   # Rokid AI App 集成
```

### 2. 与 Rokid AI App 集成

**注册语音意图**：
```kotlin
// 在 AndroidManifest.xml 中注册
<intent-filter>
    <action android:name="com.rokid.ai.action.VOICE_COMMAND" />
    <category android:name="android.intent.category.DEFAULT" />
</intent-filter>
```

**接收语音命令**：
```kotlin
override fun onNewIntent(intent: Intent?) {
    super.onNewIntent(intent)
    
    val voiceCommand = intent?.getStringExtra("voice_command")
    when (voiceCommand) {
        "开始播放" -> startPlaying()
        "暂停" -> pausePlaying()
        "继续" -> resumePlaying()
        "停止" -> stopPlaying()
    }
}
```

### 3. 文件管理

**预置乐谱**：
```bash
# 将乐谱文件放入眼镜存储
adb push *.xml /sdcard/MusicXML/
```

**文件选择**：
```kotlin
// 简单的文件列表界面
class MainActivity : Activity() {
    private fun loadMusicXMLFiles() {
        val dir = File("/sdcard/MusicXML/")
        val files = dir.listFiles { file -> 
            file.extension == "xml" 
        }
        // 显示文件列表
    }
}
```

### 4. 语音控制流程

```
用户说"打开小星星"
  ↓
Rokid AI App 识别意图
  ↓
发送 Intent 到眼镜 App
  ↓
眼镜 App 加载对应文件
  ↓
显示五线谱（不播放）
  ↓
用户说"开始"
  ↓
开始播放
```

---

## 需要你提供的信息

### 关于 Rokid AI App

1. **你有 Rokid AI App 吗？**
   - 如果有 → 方案 B（推荐）
   - 如果没有 → 方案 C

2. **Rokid AI App 支持自定义意图吗？**
   - 可以注册自定义语音命令吗？
   - 如何与第三方 App 集成？

3. **语音识别方式**
   - 通过 Intent 传递？
   - 通过 Broadcast？
   - 还是其他方式？

### 关于使用场景

1. **乐谱数量**
   - 只有几个固定乐谱 → 方案 B/C
   - 需要经常更换 → 方案 A

2. **文件来源**
   - 预先准备好 → 方案 B/C
   - 需要动态下载 → 方案 A

3. **控制需求**
   - 只需语音控制 → 方案 B/C
   - 需要手机备用控制 → 方案 A

---

## 我的建议

**如果你有 Rokid AI App**，我建议：

1. **简化为纯眼镜端方案**
   - 删除 mobile 模块
   - 眼镜端集成 MusicXML 解析
   - 通过 Rokid AI App 语音控制

2. **开发步骤**
   - 先实现基础播放功能
   - 再集成 Rokid AI App
   - 最后优化语音交互

**你想要哪个方案？** 告诉我：
- 是否有 Rokid AI App？
- 是否需要手机端 App？
- 主要使用场景是什么？

我可以根据你的选择重构代码。
