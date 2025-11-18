#!/bin/bash

echo "========================================="
echo "MusicXML AR Player - 环境检查"
echo "========================================="
echo ""

# 检查 ADB
echo "1. 检查 ADB..."
if command -v adb &> /dev/null; then
    echo "   ✅ ADB 已安装: $(adb version | head -n 1)"
else
    echo "   ❌ ADB 未安装"
    exit 1
fi
echo ""

# 检查连接的设备
echo "2. 检查连接的设备..."
devices=$(adb devices | grep -v "List" | grep "device$" | wc -l)
echo "   已连接设备数: $devices"
adb devices -l
echo ""

if [ $devices -lt 2 ]; then
    echo "   ⚠️  需要至少 2 个设备（手机 + 眼镜）"
fi

# 检查 Java
echo "3. 检查 Java..."
if command -v java &> /dev/null; then
    echo "   ✅ Java 已安装: $(java -version 2>&1 | head -n 1)"
else
    echo "   ❌ Java 未安装"
fi
echo ""

# 检查 Gradle
echo "4. 检查 Gradle..."
if [ -f "./gradlew" ]; then
    echo "   ✅ Gradle Wrapper 存在"
    ./gradlew --version | head -n 5
else
    echo "   ❌ Gradle Wrapper 不存在"
fi
echo ""

# 检查 Android SDK
echo "5. 检查 Android SDK..."
if [ -n "$ANDROID_HOME" ]; then
    echo "   ✅ ANDROID_HOME: $ANDROID_HOME"
else
    echo "   ⚠️  ANDROID_HOME 未设置"
fi
echo ""

# 检查设备详细信息
echo "6. 设备详细信息..."
echo ""
device_count=0
for device in $(adb devices | grep -v "List" | grep "device$" | awk '{print $1}'); do
    device_count=$((device_count + 1))
    echo "   设备 $device_count: $device"
    echo "   - 型号: $(adb -s $device shell getprop ro.product.model)"
    echo "   - 制造商: $(adb -s $device shell getprop ro.product.manufacturer)"
    echo "   - Android 版本: $(adb -s $device shell getprop ro.build.version.release)"
    echo "   - API 级别: $(adb -s $device shell getprop ro.build.version.sdk)"
    echo ""
done

echo "========================================="
echo "环境检查完成"
echo "========================================="
