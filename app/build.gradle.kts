import org.gradle.kotlin.dsl.implementation

plugins {
    id("com.android.application")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.pedrox.onedayatatime"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.pedrox.onedayatatime"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    // 🔹 ANDROID BASE
    implementation("androidx.core:core-ktx:1.18.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity:1.13.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // 🔹 MATERIAL DESIGN
    implementation("com.google.android.material:material:1.11.0")

    // 🔹 FIREBASE (BOM)
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")

    // 🔹 GOOGLE LOGIN
    implementation("com.google.android.gms:play-services-auth:20.7.0")

    // 🔹 TESTES
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")

    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    implementation("androidx.core:core-splashscreen:1.0.1")
}
configurations.all {
    resolutionStrategy {
        force("org.jetbrains:annotations:23.0.0")
    }
}

