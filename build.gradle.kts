// 根构建脚本：统一管理插件版本与所有子模块的 Java/Kotlin 编译工具链
buildscript {
    repositories {
        // 官方仓库与私有仓库（Rokid）
        google()
        mavenCentral()
        maven { url = uri("https://maven.rokid.com/repository/maven-public/") }
    }
    dependencies {
        // Android Gradle Plugin 版本（与 compileSdk/Java17 兼容）
        classpath("com.android.tools.build:gradle:8.3.2")
        // Kotlin Gradle 插件
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.24")
    }
}

// 清理任务：删除构建目录（使用新版 API）
tasks.register("clean", Delete::class) {
    delete(rootProject.layout.buildDirectory)
}

// 子模块统一配置：强制使用 Java 17 与 Kotlin JVM 17
subprojects {
    // Java 项目（java-library 等）
    plugins.withId("java") {
        extensions.configure<JavaPluginExtension> {
            toolchain {
                languageVersion.set(JavaLanguageVersion.of(17))
            }
        }
        tasks.withType<JavaCompile>().configureEach {
            sourceCompatibility = "17"
            targetCompatibility = "17"
        }
    }

    // Kotlin JVM 项目（非 Android）
    plugins.withId("org.jetbrains.kotlin.jvm") {
        extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension> {
            jvmToolchain(17)
        }
        tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
            kotlinOptions { jvmTarget = "17" }
        }
    }

    // Android Kotlin 项目（application / library）
    plugins.withId("org.jetbrains.kotlin.android") {
        extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension> {
            jvmToolchain(17)
        }
        tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
            kotlinOptions { jvmTarget = "17" }
        }
    }
}
