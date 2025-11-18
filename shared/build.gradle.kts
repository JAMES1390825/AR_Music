// 模块：shared 公共库（供 mobile 与 glasses 复用的业务/数据逻辑），统一使用 Java/Kotlin 17
plugins {
    id("java-library")
    id("org.jetbrains.kotlin.jvm")
}

java {
    // Java 源码/目标版本 17
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17

    // 使用 Java Toolchain 锁定编译 JDK 版本为 17，避免本地 JDK 更高导致不一致
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

kotlin {
    // Kotlin 使用 JVM Toolchain 17
    jvmToolchain(17)
}

// 统一 Kotlin 编译任务的 jvmTarget = 17
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    kotlinOptions {
        jvmTarget = "17"
    }
}

// 依赖：Kotlin 标准库 + Gson
dependencies {
    // Use the same Kotlin version as the compiler
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8:1.9.24")
    implementation("com.google.code.gson:gson:2.10.1")
}
