import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

// Load the RAWG API key from local.properties.
val localProps = Properties().apply {
    val file = rootProject.file("local.properties")

    if (file.exists()) {
        file.inputStream().use {
            load(it)
        }
    }
}

android {
    namespace = "com.gamevault.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.gamevault.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "3.0"

        // Generate the RAWG API key constant in BuildConfig.
        buildConfigField(
            "String",
            "RAWG_API_KEY",
            "\"${localProps.getProperty("RAWG_API_KEY", "")}\""
        )
    }

    // Enable Jetpack Compose and BuildConfig generation.
    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Android Core.
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.0")

    // Jetpack Compose.
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Lifecycle and ViewModel.
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    // Navigation.
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Room database.
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Compose debugging tools.
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Retrofit for API requests and Gson for JSON conversion.
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // Coil for loading remote game cover images.
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Google Code Scanner : barcode scanning without camera permission
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
}