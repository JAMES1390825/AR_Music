#!/usr/bin/env bash
# 安装 mobile / glasses 模块并授予常用运行时权限的脚本
# 用法：bash scripts/install_all.sh
set -euo pipefail

APP_MOBILE="com.musicxml.ar.mobile"
APP_GLASSES="com.musicxml.ar.glasses"

echo "[INFO] 检查设备连接..."
adb devices | sed -n '2,$p'

echo "[INFO] 安装 APK（如果构建未执行，请先运行 build_all.sh）"
if [ -f mobile/build/outputs/apk/debug/mobile-debug.apk ]; then
  adb install -r mobile/build/outputs/apk/debug/mobile-debug.apk || echo "[WARN] mobile 安装可能失败"
else
  echo "[ERROR] 未找到 mobile-debug.apk，请先构建 :mobile:assembleDebug"
fi
if [ -f glasses/build/outputs/apk/debug/glasses-debug.apk ]; then
  adb install -r glasses/build/outputs/apk/debug/glasses-debug.apk || echo "[WARN] glasses 安装可能失败"
else
  echo "[ERROR] 未找到 glasses-debug.apk，请先构建 :glasses:assembleDebug"
fi

echo "[INFO] 授予常用权限 (mobile)"
adb shell pm grant $APP_MOBILE android.permission.INTERNET || true
adb shell pm grant $APP_MOBILE android.permission.ACCESS_FINE_LOCATION || true
adb shell pm grant $APP_MOBILE android.permission.ACCESS_COARSE_LOCATION || true
adb shell pm grant $APP_MOBILE android.permission.BLUETOOTH_CONNECT || true
adb shell pm grant $APP_MOBILE android.permission.BLUETOOTH_SCAN || true
adb shell pm grant $APP_MOBILE android.permission.CAMERA || true
adb shell pm grant $APP_MOBILE android.permission.RECORD_AUDIO || true
adb shell pm grant $APP_MOBILE android.permission.READ_EXTERNAL_STORAGE || true
adb shell pm grant $APP_MOBILE android.permission.WRITE_EXTERNAL_STORAGE || true

echo "[INFO] 启动应用主界面 (mobile)"
adb shell am start -n $APP_MOBILE/.MainActivity || echo "[WARN] 启动 mobile 失败"

echo "[INFO] 启动应用主界面 (glasses)"
adb shell am start -n $APP_GLASSES/.ScoreActivity || echo "[WARN] 启动 glasses 失败"

echo "[INFO] 输出最近 40 行相关日志 (过滤应用包名)"
adb logcat -d | grep -i "musicxml" | tail -n 40 || true

echo "[DONE] 安装与权限处理完成"

