plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.gms.oss.licenses)
    alias(libs.plugins.hilt)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ksp.gradle.plugin)
    alias(libs.plugins.ktlint.plugin)
    alias(libs.plugins.screenshot)
}

@Suppress("UnstableApiUsage")
android {
    namespace = "com.vitantonio.nagauzzi.unusedappfinder"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    buildFeatures {
        compose = true
    }
    buildTypes {
        named("release") {
            isMinifyEnabled = false
            setProguardFiles(listOf(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"))
        }
    }
    compileOptions {
        sourceCompatibility(JavaVersion.VERSION_17)
        targetCompatibility(JavaVersion.VERSION_17)
    }
    defaultConfig {
        applicationId = "com.vitantonio.nagauzzi.unusedappfinder"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
    experimentalProperties["android.experimental.enableScreenshotTest"] = true
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.useJUnitPlatform()
            }
        }
    }
}

dependencies {
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.accompanist.drawablepainter)
    implementation(libs.androidx.activity.compose)
    implementation(libs.bundles.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewModel)
    implementation(libs.gms.play.services.oss.licenses)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    screenshotTestImplementation(libs.androidx.compose.ui.tooling)
    screenshotTestImplementation(libs.screenshot.validation.api)
    screenshotTestRuntimeOnly(libs.androidx.compose.animation.core)
    testImplementation(libs.androidx.compose.ui.test)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.robolectric.junit.platform)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<Test> {
    if (name.contains("ScreenshotTest")) {
        failOnNoDiscoveredTests = false
    }
}
