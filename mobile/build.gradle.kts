// 模块：mobile 应用（手机端 CXR-M 集成），统一使用 Java/Kotlin 17 构建
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Kotlin 使用 JVM 工具链 17（确保与 Java 编译保持一致）
kotlin {
    jvmToolchain(17)
}

android {
    namespace = "com.musicxml.ar.mobile"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.musicxml.ar.mobile"
        minSdk = 28  // CXR-M SDK 要求 minSdk >= 28
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // 使用默认的优化规则 + 项目自定义规则
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    
    compileOptions {
        // Java 源码/目标版本均为 17
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    // Kotlin 编译目标 JVM 版本（冗余但明确）
    kotlinOptions {
        jvmTarget = "17"
    }
    
    buildFeatures {
        // 启用 ViewBinding
        viewBinding = true
    }

    // 打包选项：排除重复的 META-INF 文件，解决 Jakarta/JavaEE 依赖冲突（新 API）
    packaging {
        resources {
            excludes += listOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE",
                "META-INF/LICENSE.txt",
                "META-INF/LICENSE.md", // added to avoid duplicate merge errors from JAXB/Jakarta jars
                "META-INF/NOTICE",
                "META-INF/NOTICE.txt",
                "META-INF/NOTICE.md",
                "META-INF/*.kotlin_module"
            )
        }
    }
}

// 统一该模块内所有 KotlinCompile 任务的 jvmTarget = 17（保险兜底）
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    kotlinOptions {
        jvmTarget = "17"
    }
}

// 依赖声明：应用依赖公共模块 shared 及第三方库
dependencies {
    implementation(project(":shared"))
    
    // 基础 AndroidX/Material 组件
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    
    // Rokid CXR-M SDK (TODO: Uncomment when SDK is properly configured)
    // implementation("com.rokid.cxr:client-m:1.0.1-20250812.080117-2")

    // 网络 & 序列化相关依赖
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.9.3")
    implementation("com.squareup.okio:okio:2.8.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.9.1")
    
    // MusicXML 解析（排除冲突的传递依赖）
    implementation("org.audiveris:proxymusic:4.0.1") {
        exclude(group = "javax.xml.bind", module = "jaxb-api")
        exclude(group = "javax.activation", module = "javax.activation-api")
        exclude(group = "com.sun.activation", module = "jakarta.activation")
        exclude(group = "jakarta.xml.bind", module = "jakarta.xml.bind-api")
    }

    // Kotlin 协程
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    
    // Gson JSON 解析
    implementation("com.google.code.gson:gson:2.10.1")

    // JAXB runtime（2.3.3 与 Jakarta API 2.3.3 对齐，避免与 javax.xml.bind:jaxb-api 冲突）
    // 说明：不要同时引入 javax.xml.bind:jaxb-api 与 jakarta.xml.bind-api（由 runtime 传递提供），否则会出现重复类
    implementation("org.glassfish.jaxb:jaxb-runtime:2.3.3")

    // Activation：保留一个实现，统一使用老的 activation 1.1.1，排除其它变体
    implementation("javax.activation:activation:1.1.1")
}

// 全局排除冲突的 JAXB/Activation 变体，以避免重复类（不要放在 resolutionStrategy 内）
configurations.all {
    // JAXB API（避免与 jaxb-runtime 传递的 jakarta.xml.bind-api 同时存在）
    exclude(group = "javax.xml.bind", module = "jaxb-api")

    // Activation 相关的所有现代/变体坐标（只保留 javax.activation:activation:1.1.1）
    exclude(group = "javax.activation", module = "javax.activation-api")
    exclude(group = "jakarta.activation", module = "jakarta.activation-api")
    exclude(group = "com.sun.activation", module = "jakarta.activation")

    resolutionStrategy {
        // 如有需要强制统一版本
        force("org.glassfish.jaxb:jaxb-runtime:2.3.3")
        force("javax.activation:activation:1.1.1")
    }
}
