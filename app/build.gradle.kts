plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.nbsoftware.learningplan"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.nbsoftware.learningplan"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true // 已启用
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // https://mvnrepository.com/artifact/androidx.compose.material/material-icons-extended
    implementation(libs.androidx.compose.material.icons.extended)

    /**
     * coreLibraryDesugaring 依赖配置：
     *
     * 作用：启用并引入 Java 核心库 Desugaring（解糖）机制。
     *
     * 1. 【兼容性】: 允许在应用的 [minSdk] (例如 24) 等较低版本的 Android 设备上，
     *    安全地使用 Java 8 及更高版本（如 Java 11）中引入的现代核心 API。
     *
     * 2. 【API 支持】: 主要用于支持如 [java.time] (新的日期和时间 API) 和 Stream API
     *    等在旧版 Android Runtime 中缺失的类。
     *
     * 3. 【机制】: 构建工具会将这些现代 API 的调用转换（Desugar）成旧版 Android 可识别的字节码，
     *    并打包 [desugar_jdk_libs] 库中相应的实现代码，从而实现向后兼容。
     *
     * 依赖库: com.android.tools:desugar_jdk_libs:2.1.5
     */
    coreLibraryDesugaring(libs.desugar.jdk.libs) // 已取消注释

    /** Room 数据库依赖配置：
     *
     * 作用：为应用提供一个强大的 SQLite 抽象层，用于本地数据存储、查询和管理。
     *
     * 1. Room 运行时依赖 (implementation(libs.androidx.room.runtime))
     *    - 【功能】: 包含 Room 数据库在应用运行时所需的核心代码，例如 RoomDatabase 抽象类。
     *
     * 2. Room 编译器 (ksp(libs.androidx.room.compiler))
     *    - 【功能】: 作为注解处理器，在编译时读取 Room 注解（如 @Entity, @Dao）并生成所有必要的数据库、DAO 实现代码。
     *
     * 3. Room Kotlin 扩展 (implementation(libs.androidx.room.ktx))
     *    - 【功能】: 提供 Kotlin 协程 (Coroutines) 支持、Flow 集成以及其他 Kotlin 扩展函数，使数据库操作更简洁、支持异步操作。
     */
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)

    /**
     * Dagger Hilt 依赖包配置：
     *
     * 作用：为 Android 应用引入完整的依赖注入框架，支持运行时注解、编译时代码生成和 Compose 集成。
     *
     * 1. Hilt 核心运行时依赖 (implementation(libs.hilt.android))
     *    - 【功能】: 提供 @HiltAndroidApp, @AndroidEntryPoint 等运行时注解，是 Hilt 框架的骨干。
     *
     * 2. Hilt 编译器 (ksp(libs.hilt.compiler))
     *    - 【功能】: 作为注解处理器，在编译阶段读取 Hilt 注解并生成所有必要的依赖注入代码和工厂类。
     *
     * 3. Hilt Compose Navigation 集成 (implementation(libs.androidx.hilt.navigation.compose))
     *    - 【功能】: 允许在 Jetpack Compose 的 Navigation 架构中，安全且方便地通过 Hilt 注入 ViewModel。
     */
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
}