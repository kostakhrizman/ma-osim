import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    // screen pictures in JVM tests (Robolectric): ./gradlew recordRoborazziDebug -> app/build/outputs/roborazzi
    id("io.github.takahirom.roborazzi")
}

// The same signing key as the web-app APK (../android), so this app installs over it
val keyProps = Properties().apply {
    val f = rootProject.file("../android/keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "io.github.kostakhrizman.maosim"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.kostakhrizman.maosim"
        minSdk = 26
        // the map's native code only for today's phones (64-bit ARM): keeps the APK small
        ndk { abiFilters += listOf("arm64-v8a") }
        targetSdk = 36
        // the web-app APK ended at 3; a published build counts its minutes (-Pbuilt=ms), so each one is newer
        versionCode = (project.findProperty("built") as String?)?.toLong()?.let { (it / 60000).toInt() } ?: 100
        versionName = "4.0"
        buildConfigField("long", "BUILT", "${(project.findProperty("built") as String?) ?: "0"}L")
    }
    signingConfigs {
        create("release") {
            storeFile = rootProject.file("../android/release.keystore")
            storePassword = keyProps.getProperty("storePassword")
            keyAlias = "maosim"
            keyPassword = keyProps.getProperty("keyPassword")
        }
    }
    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("release")
            // the test copy installs beside the current app until it replaces it
            applicationIdSuffix = ".beta"
            manifestPlaceholders["appLabel"] = "What’s Next beta"
        }
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            manifestPlaceholders["appLabel"] = "What’s Next"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    testOptions { unitTests { isIncludeAndroidResources = true } }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.04.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    // the map: MapLibre (open source), drawing OpenFreeMap vector tiles with our own style (no boundaries)
    implementation("org.maplibre.gl:android-sdk:13.8.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.43.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.43.0")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
