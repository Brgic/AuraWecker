plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "ch.luka.aurawecker"
    compileSdk = 34

    defaultConfig {
        applicationId = "ch.luka.aurawecker"
        minSdk = 26          // NSPanel Pro läuft mit Android 8.1 (API 27)
        targetSdk = 34
        versionCode = 11
        versionName = "2.0"
    }

    // Fester Schlüssel: nur so lässt sich die App per Update über die alte Version installieren
    signingConfigs {
        create("aura") {
            storeFile = file("aurawecker-release.jks")
            storePassword = "aurawecker"
            keyAlias = "aurawecker"
            keyPassword = "aurawecker"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("aura")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    // Keine Bibliotheken nötig: reine Android-API + WebView
}
