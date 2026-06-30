import java.util.Properties

plugins {
    id("com.android.application")
}

val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "rj.kilicompat"
    compileSdk = 36

    defaultConfig {
        applicationId = "rj.kilicompat"
        minSdk = 9
        targetSdk = 36
        versionCode = 6
        versionName = "1.1.0-pre3"
        multiDexEnabled = true
    }

    signingConfigs {
        create("release") {
            if (localProps.containsKey("KEY_PATH")) {
                storeFile = file(localProps.getProperty("KEY_PATH") ?: "key.jks")
                storePassword = localProps.getProperty("KEY_PASSWORD")
                keyAlias = localProps.getProperty("ALIAS_NAME")
                keyPassword = localProps.getProperty("ALIAS_PASSWORD")
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (localProps.containsKey("KEY_PATH")) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true
    }

    packaging {
        resources.excludes += "META-INF/androidx.cardview_cardview.version"
    }
    buildFeatures {
        viewBinding = false
    }
}

dependencies {
    implementation("com.android.support:support-v4:25.2.0")
    implementation("com.android.support:appcompat-v7:25.2.0")
    implementation("com.android.support:multidex:1.0.1")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
}
