import java.util.Properties

/*
 Lit le fichier local.properties (qui ne part pas sur GitHub) et range ses paires
 nom=valeur dans localProps, pour récupérer la clé RAWG sans l'écrire dans le code.
 */
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) load(f.inputStream())
}

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}
android {
    namespace = "com.gamevault.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.gamevault.app"; minSdk = 24; targetSdk = 35; versionCode =
        3; versionName = "3.0"

        // Crée la constante BuildConfig.RAWG_API_KEY avec la clé lue dans local.properties
        // ("" si elle est absente). Le code Kotlin l'utilise sans que la clé soit écrite dans le projet.
        buildConfigField("String","RAWG_API_KEY","\"${localProps.getProperty("RAWG_API_KEY","")}\"")
    }

    // buildConfig = true : demande à Gradle de générer la classe BuildConfig
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // API RAWG : Retrofit envoie les requêtes, et le convertisseur Gson transforme le JSON en objets Kotlin
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // Coil : affiche les jaquettes des jeux à partir de leur adresse web
    implementation("io.coil-kt:coil-compose:2.7.0")
}
