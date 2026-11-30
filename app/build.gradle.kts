
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// Read API key from local.properties
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")

if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use {
        localProperties.load(it)
    }
}

val twelveDataApiKey =
    localProperties.getProperty("TWELVE_DATA_API_KEY", "")

android {

    namespace = "com.basics.sessionpulse"
    compileSdk = 37

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.basics.sessionpulse"
        minSdk = 26
        targetSdk = 37

        // Twelve Data API key - ONLY ONE declaration
        buildConfigField(
            "String",
            "TWELVE_DATA_API_KEY",
            "\"${twelveDataApiKey}\""
        )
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
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)

    testImplementation(libs.junit)

    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
