import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    // Reads app/google-services.json and connects the app to the Firebase project (Lab 9)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.retractiq.app"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.retractiq.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "2.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Release signing: the keystore and its passwords live outside the repository in a
    // git-ignored keystore.properties file. Without that file the release build is unsigned.
    val keystoreFile = rootProject.file("keystore.properties")
    if (keystoreFile.exists()) {
        val props = Properties().apply { keystoreFile.inputStream().use { load(it) } }
        signingConfigs {
            create("release") {
                storeFile = file(props.getProperty("storeFile"))
                storePassword = props.getProperty("storePassword")
                keyAlias = props.getProperty("keyAlias")
                keyPassword = props.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            if (keystoreFile.exists()) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // AndroidX and Material Components (Labs 3, 6, 7)
    implementation(libs.appcompat)
    implementation(libs.activity)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.coordinatorlayout)
    implementation(libs.recyclerview)
    implementation(libs.swiperefreshlayout)

    // Firebase through the BoM, so the three libraries always match (Labs 9 to 12)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)       // Lab 11: register, login, logout
    implementation(libs.firebase.firestore)  // Labs 10 and 12: cases, profiles, shared directory
    implementation(libs.firebase.database)   // Lab 9: case timeline (activity log)

    // Glide loads online images into ImageViews (Lab 4)
    implementation(libs.glide)

    // WorkManager runs the day 3 / 7 / 14 follow-up reminders (recommended topic: notifications)
    implementation(libs.work.runtime)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
