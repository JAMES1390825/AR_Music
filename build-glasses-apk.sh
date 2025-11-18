#!/bin/bash

# Rokid 眼镜端 AR 乐谱 APK 构建脚本

echo "========================================="
echo "  Rokid AR 乐谱 APK 构建工具"
echo "========================================="
echo ""

# 检查 Java 版本
echo "检查 Java 环境..."
java_version=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$java_version" -lt 17 ]; then
    echo "❌ 错误: 需要 Java 17 或更高版本"
    echo "   当前版本: $(java -version 2>&1 | head -n 1)"
    exit 1
fi
echo "✅ Java 版本: $(java -version 2>&1 | head -n 1)"
echo ""

# 清理旧的构建
echo "清理旧的构建文件..."
./gradlew clean
echo ""

# 构建 APK
echo "开始构建 APK..."
./gradlew :glasses:assembleDebug

if [ $? -eq 0 ]; then
    echo ""
    echo "========================================="
    echo "✅ 构建成功！"
    echo "========================================="
    echo ""
    echo "APK 位置:"
    echo "  glasses/build/outputs/apk/debug/glasses-debug.apk"
    echo ""
    echo "安装到设备:"
    echo "  adb install glasses/build/outputs/apk/debug/glasses-debug.apk"
    echo ""
    echo "或在 Android Studio 中直接运行"
    echo "========================================="
else
    echo ""
    echo "========================================="
    echo "❌ 构建失败"
    echo "========================================="
    echo ""
    echo "请检查错误信息并修复后重试"
    exit 1
fi
