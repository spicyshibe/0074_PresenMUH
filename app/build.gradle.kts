import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use(::load)
    }
}

fun configProp(key: String): String =
    localProps.getProperty(key)?.takeIf { it.isNotBlank() }
        ?: providers.gradleProperty(key).orNull?.takeIf { it.isNotBlank() }
        ?: error("Missing required property '$key' in local.properties or gradle.properties")

android {
    namespace = "com.example.presenmuh"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.presenmuh"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "BASE_URL", "\"${configProp("PRESENMUH_BASE_URL")}\"")
        buildConfigField("String", "EMULATOR_BASE_URL", "\"${configProp("PRESENMUH_EMULATOR_URL")}\"")
        buildConfigField("String", "USB_BASE_URL", "\"${configProp("PRESENMUH_USB_URL")}\"")
        buildConfigField("long", "HTTP_CONNECT_TIMEOUT_SECONDS", configProp("PRESENMUH_HTTP_CONNECT_TIMEOUT_SECONDS"))
        buildConfigField("long", "HTTP_READ_TIMEOUT_SECONDS", configProp("PRESENMUH_HTTP_READ_TIMEOUT_SECONDS"))
        buildConfigField("long", "HTTP_WRITE_TIMEOUT_SECONDS", configProp("PRESENMUH_HTTP_WRITE_TIMEOUT_SECONDS"))
        buildConfigField("long", "DEFAULT_TARIF_INSTRUKTUR", configProp("PRESENMUH_DEFAULT_TARIF_INSTRUKTUR"))
        buildConfigField("long", "DEFAULT_TARIF_ASISTEN", configProp("PRESENMUH_DEFAULT_TARIF_ASISTEN"))
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.compose.icons)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.androidx.security.crypto)
    implementation(libs.coil.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}