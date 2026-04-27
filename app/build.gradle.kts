plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.gramswaraj"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.gramswaraj"
        minSdk = 21
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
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

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.cardview)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    implementation("nl.joery.animatedbottombar:library:1.1.0")
    implementation("com.github.dhaval2404:imagepicker:2.1")

    implementation("de.hdodenhof:circleimageview:3.1.0")

    implementation("com.google.ai.client.generativeai:generativeai:0.9.0")

    implementation("com.google.guava:guava:33.0.0-android")


    // ✅ Lottie (only once)
    implementation("com.airbnb.android:lottie:6.4.0")

    implementation("androidx.work:work-runtime-ktx:2.9.0")

}

