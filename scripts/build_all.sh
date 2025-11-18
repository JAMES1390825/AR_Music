#!/usr/bin/env bash
# 一键构建脚本：清理并构建 shared / mobile / glasses 模块（Debug）
# 使用方式：在项目根目录执行
#   bash scripts/build_all.sh
# 或赋予执行权限：chmod +x scripts/build_all.sh && ./scripts/build_all.sh

set -euo pipefail

echo "[INFO] 使用 Gradle Wrapper 构建 (Java: $JAVA_HOME)"

# 可选：检查 JAVA_HOME
if [ -z "${JAVA_HOME:-}" ]; then
  echo "[WARN] 未设置 JAVA_HOME，建议 export JAVA_HOME=... 指向 JDK17"
fi

# 清理
./gradlew --stop || true
./gradlew clean

# 构建 shared 库
./gradlew :shared:assemble --info

# 构建 mobile Debug APK
./gradlew :mobile:assembleDebug --info

# 构建 glasses Debug APK
./gradlew :glasses:assembleDebug --info

# 输出产物路径提示
echo "\n[OUTPUT] APK 位置："
echo "  mobile → mobile/build/outputs/apk/debug/mobile-debug.apk"
echo "  glasses → glasses/build/outputs/apk/debug/glasses-debug.apk"

echo "[DONE] 所有模块构建完成"

