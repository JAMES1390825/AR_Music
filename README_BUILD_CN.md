# 项目构建使用说明（中文）

## 环境要求
- JDK 17（推荐使用 Homebrew 安装的 OpenJDK 或 Temurin）
- Gradle Wrapper 已内置（无需单独安装 Gradle）
- Android Studio 推荐版本：Giraffe 以上（支持 AGP 8.x）

## 快速开始
```bash
# 克隆后进入项目目录
cd Music\ AR
# 设置 JDK 17（示例路径根据本地情况调整）
export JAVA_HOME="/opt/homebrew/Cellar/openjdk@17/17.0.16/libexec/openjdk.jdk/Contents/Home"

# 查看 Gradle / Java 版本
./gradlew --version
```

## 模块说明
| 模块 | 类型 | 作用 |
|------|------|------|
| shared  | Kotlin/JVM library | 业务/数据模型、工具方法复用 |
| mobile  | Android Application | 手机端应用，集成 CXR-M SDK |
| glasses | Android Application | 眼镜端应用，集成 CXR-S SDK |

## 构建命令
```bash
# 清理
./gradlew clean

# 构建 shared 库
./gradlew :shared:assemble

# 构建 mobile Debug APK
./gradlew :mobile:assembleDebug

# 构建 glasses Debug APK
./gradlew :glasses:assembleDebug

# 全部模块 Debug 构建
./gradlew assembleDebug
```

## 一键构建脚本
```bash
bash scripts/build_all.sh
```

## APK 产物位置
- mobile: `mobile/build/outputs/apk/debug/mobile-debug.apk`
- glasses: `glasses/build/outputs/apk/debug/glasses-debug.apk`

## 常见问题
1. Unsupported class file major version 65
   - 原因：使用了 JDK 21+ 而当前 Gradle/AGP 版本不支持。
   - 解决：确保 `JAVA_HOME` 指向 JDK 17 或 19；本项目已强制使用 JDK 17。
2. SDK processing XML version 4 报错
   - 原因：AGP 版本过低。已升级到 8.3.2。
3. compileJava(11) vs compileKotlin(17)
   - 原因：部分模块未统一 JVM 版本。
   - 解决：根脚本与各模块已统一至 17。
4. 下载依赖失败
   - 检查网络或私服地址：`https://maven.rokid.com/repository/maven-public/`
5. 构建慢 / 卡住
   - 可开启 Gradle 缓存与并行（已在 gradle.properties 设置）。

## 调试建议
```bash
# 输出更详细信息
./gradlew :mobile:assembleDebug --info --stacktrace

# 查看依赖树
./gradlew :mobile:dependencies --configuration releaseRuntimeClasspath | grep -i rokid
```

## 设备连接与调试
### 1. 启用开发者模式与 USB 调试（手机 / 眼镜端）
1. 打开设备 设置 → 关于手机 → 连续点击版本号 7 次进入开发者模式。
2. 设置 → 系统 → 开发者选项 → 打开 USB 调试。
3. 如果是无线调试（Android 11+）：开发者选项中启用无线调试，使用 `adb pair`。

### 2. 使用 ADB 检测设备
```bash
adb devices   # 显示已连接设备列表
adb kill-server && adb start-server
adb devices
```
若出现 unauthorized：查看设备弹窗并允许调试授权。

### 3. 安装 APK 并验证启动
```bash
# 安装手机端
adb install -r mobile/build/outputs/apk/debug/mobile-debug.apk
# 安装眼镜端
adb install -r glasses/build/outputs/apk/debug/glasses-debug.apk

# 启动主 Activity（手机）
adb shell am start -n com.musicxml.ar.mobile/.MainActivity
# 启动主 Activity（眼镜）
adb shell am start -n com.musicxml.ar.glasses/.ScoreActivity
```

### 4. 运行时权限授予（Android 6+）
如需相机 / 麦克风 / 存储访问：
```bash
adb shell pm grant com.musicxml.ar.mobile android.permission.CAMERA
adb shell pm grant com.musicxml.ar.mobile android.permission.RECORD_AUDIO
adb shell pm grant com.musicxml.ar.mobile android.permission.READ_EXTERNAL_STORAGE
adb shell pm grant com.musicxml.ar.mobile android.permission.WRITE_EXTERNAL_STORAGE || true
```
蓝牙相关（Android 12+ 已在 Manifest 中声明）：
- 运行时一般不需手动授权（系统弹窗或自动授予），如出现问题可在 设置 → 应用 中检查。

### 5. 日志调试
```bash
# 过滤本应用日志
adb logcat | grep -i "MusicXMLAR" || true
# 过滤 Rokid 相关日志
adb logcat | grep -i "rokid" || true
# 仅查看崩溃
adb logcat *:E
```

### 6. 蓝牙 & 网络状态快速检查
```bash
adb shell dumpsys bluetooth_manager | grep -i enabled || true
adb shell ifconfig || adb shell ip addr show
```

### 7. 常见问题
| 问题 | 现象 | 处理 |
|------|------|------|
| 设备不在 adb devices | 列表为空或 unauthorized | 换线/重插、确认授权弹窗、`adb kill-server` 重启服务 |
| 安装失败 INSTALL_FAILED_VERSION_DOWNGRADE | 设备已有更高版本 | 卸载旧版本：`adb uninstall 包名` 后再装 |
| 蓝牙扫描无结果 | 权限或适配层问题 | 确认已声明 BLUETOOTH_SCAN/CONNECT，重启蓝牙或设备 |
| Activity 启动黑屏 | 资源或 SDK 初始化失败 | 查看 logcat 中的异常栈，确认依赖已下载完整 |
| 服务未随开机启动 | BOOT_COMPLETED 未触发 | 确认 Manifest 中 exported=true 且声明 RECEIVE_BOOT_COMPLETED |

### 8. 一键安装与授权（可用脚本）
执行：`bash scripts/install_all.sh` 安装并授予常用权限。

---
如需英文版或更多自动化脚本，请提出需求。
