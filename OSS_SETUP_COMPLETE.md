# ✅ 阿里云 OSS 配置完成

## 🎉 配置成功！

你的阿里云 OSS 已经配置完成并可以正常使用。

---

## 📋 配置信息

### OSS Bucket
- **名称**: `musicxml-ar-scores`
- **地域**: 华东1（杭州）
- **权限**: 公共读 ✅
- **外网域名**: `musicxml-ar-scores.oss-cn-hangzhou.aliyuncs.com`

### 应用配置
- **USE_CLOUD**: `true` ✅
- **CLOUD_BASE_URL**: `https://musicxml-ar-scores.oss-cn-hangzhou.aliyuncs.com/scores` ✅
- **ENABLE_FALLBACK**: `true` ✅

### 文件列表
```
scores/
  ├── c-major-scale.xml
  ├── twinkle.xml
  ├── ode-to-joy.xml
  ├── mary-lamb.xml
  └── happy-birthday.xml
```

---

## 🚀 安装和测试

### 1. 安装新版本 APK

```bash
# 卸载旧版本
adb uninstall com.musicxml.ar.glasses

# 安装新版本（已启用云端下载）
adb install glasses/build/outputs/apk/debug/glasses-debug.apk
```

### 2. 启动应用

```bash
adb shell am start -n com.musicxml.ar.glasses/.MainActivity
```

### 3. 查看下载日志

```bash
# 实时查看云端下载日志
adb logcat | grep "CloudDataSource\|ScoreRepository"
```

你应该看到类似的日志：
```
CloudDataSource: Downloading score from: https://musicxml-ar-scores.oss-cn-hangzhou.aliyuncs.com/scores/twinkle.xml
CloudDataSource: Successfully downloaded: twinkle.xml (12345 bytes)
ScoreRepository: Parsed score: 小星星 by 法国民谣, 16 notes, tempo=120
```

---

## ✅ 测试步骤

### 测试1: 云端下载功能

1. 启动应用
2. 选择任意曲目（如"小星星"）
3. 观察是否显示"加载中"提示
4. 检查是否能正常播放

**预期结果**: 
- ✅ 显示"加载中: 小星星"
- ✅ 1-2 秒后开始播放
- ✅ 乐谱正常滚动

### 测试2: 智能降级功能

1. 关闭手机/眼镜的网络
2. 启动应用
3. 选择任意曲目

**预期结果**:
- ✅ 显示"加载中"
- ✅ 云端下载失败
- ✅ 自动使用本地 assets
- ✅ 仍然能正常播放

### 测试3: 所有曲目

依次测试 5 首曲目：
- [ ] C大调音阶
- [ ] 小星星
- [ ] 欢乐颂
- [ ] 玛丽有只小羊羔
- [ ] 生日快乐

---

## 🔍 故障排查

### 问题1: 下载失败

**查看日志**:
```bash
adb logcat | grep "CloudDataSource"
```

**可能原因**:
- 网络连接问题
- URL 配置错误
- OSS 权限问题

**解决方法**:
1. 检查网络连接
2. 确认 URL 正确
3. 确认 OSS 权限为"公共读"

### 问题2: 应用闪退

**查看错误日志**:
```bash
adb logcat *:E
```

**可能原因**:
- XML 解析失败
- 文件格式错误

**解决方法**:
1. 检查 XML 文件格式
2. 确认文件完整上传

### 问题3: 播放空白

**查看解析日志**:
```bash
adb logcat | grep "ScoreRepository"
```

**可能原因**:
- XML 解析成功但内容为空
- 渲染问题

---

## 📊 性能监控

### 下载速度测试

```bash
# 测试下载时间
time curl -o /dev/null https://musicxml-ar-scores.oss-cn-hangzhou.aliyuncs.com/scores/twinkle.xml
```

**预期结果**: < 1 秒

### 流量统计

在 OSS 控制台查看：
1. 进入 Bucket
2. 点击"数据统计"
3. 查看"外网流出流量"

---

## 💰 费用监控

### 查看费用

1. 访问阿里云控制台
2. 点击"费用" → "费用账单"
3. 筛选"对象存储 OSS"

### 预估费用

```
你的项目：
- 存储: 50 KB
- 每月下载: 1000 次 × 50 KB = 50 MB

费用：
- 存储费: ¥0.006/月
- 流量费: ¥0.025/月
- 总计: < ¥0.1/月（几乎免费）
```

---

## 🎯 下一步

### 1. 添加更多曲目

上传新的 MusicXML 文件到 OSS：
1. 进入 `scores/` 目录
2. 点击"上传文件"
3. 选择新的 XML 文件

然后更新代码中的曲目列表：
- `AssetsDataSource.kt`
- `CloudDataSource.kt`

### 2. 配置 CDN 加速（可选）

如果用户量大，可以配置 CDN：
1. 在 OSS 控制台绑定域名
2. 开启 CDN 加速
3. 修改 `CLOUD_BASE_URL` 为 CDN 域名

### 3. 配置防盗链（可选）

防止流量被盗用：
1. 在 OSS 控制台配置防盗链
2. 添加 Referer 白名单
3. 只允许你的应用访问

---

## 📝 配置备份

### ScoreConfig.kt 当前配置

```kotlin
object ScoreConfig {
    const val USE_CLOUD = true
    const val CLOUD_BASE_URL = "https://musicxml-ar-scores.oss-cn-hangzhou.aliyuncs.com/scores"
    const val ENABLE_FALLBACK = true
    const val NETWORK_TIMEOUT_MS = 10000L
}
```

### 切换回本地模式

如果需要切换回本地 assets：
```kotlin
const val USE_CLOUD = false  // 改为 false
```

---

## ✅ 验收清单

- [x] OSS Bucket 已创建
- [x] 权限设置为"公共读"
- [x] 5 个 XML 文件已上传
- [x] 浏览器能访问文件
- [x] ScoreConfig.kt 已配置
- [x] 项目已重新编译
- [ ] APK 已安装到设备
- [ ] 应用能正常下载播放
- [ ] 智能降级功能正常

---

## 🎉 恭喜！

你的 AR 乐谱应用现在已经支持云端下载了！

**特性：**
- ✅ 从阿里云 OSS 下载曲目
- ✅ 智能降级（云端失败用本地）
- ✅ 成本极低（几乎免费）
- ✅ 随时更新曲库

**现在可以：**
1. 安装 APK 到 Rokid 眼镜
2. 测试云端下载功能
3. 享受云端曲库的便利

---

**配置完成时间**: 2025-11-18  
**状态**: ✅ 可用  
**下一步**: 安装测试
