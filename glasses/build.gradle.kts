// 模块：glasses 应用（眼镜端 CXR-S 集成），统一使用 Java/Kotlin 17 构建
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Kotlin 使用 JVM 工具链 17（与 Java 保持一致）
kotlin {
    jvmToolchain(17)
}

android {
    namespace = "com.musicxml.ar.glasses"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.musicxml.ar.glasses"
        minSdk = 28  // CXR-S SDK 要求 minSdk >= 28
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // 使用默认优化规则 + 自定义规则
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    
    compileOptions {
        // Java 源码/目标版本均为 17
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    // Kotlin JVM 编译目标
    kotlinOptions {
        jvmTarget = "17"
    }
    
    buildFeatures {
        // 启用 ViewBinding
        viewBinding = true
    }

    // 统一排除重复 META-INF 资源，防止依赖冲突（与 mobile 保持一致）
    packaging {
        resources {
            excludes += listOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE",
                "META-INF/LICENSE.txt",
                "META-INF/LICENSE.md",
                "META-INF/NOTICE",
                "META-INF/NOTICE.txt",
                "META-INF/NOTICE.md",
                "META-INF/*.kotlin_module"
            )
        }
    }
}

// 统一该模块内 KotlinCompile 任务的 jvmTarget = 17（兜底）
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    kotlinOptions {
        jvmTarget = "17"
    }
}

// 依赖：引用公共模块 shared + 常用库
dependencies {
    implementation(project(":shared"))
    
    // 基础 AndroidX 组件
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    
    // Kotlin 协程（用于异步加载）
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    
    // Gson JSON 解析
    implementation("com.google.code.gson:gson:2.10.1")
    
    // Rokid CXR-S SDK（可选，当前版本不需要）
    // implementation("com.rokid.cxr:cxr-service-bridge:1.0-20250519.061355-45")
}
