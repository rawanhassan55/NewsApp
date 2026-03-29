import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.google.gms.google-services")
    id("com.google.devtools.ksp")
    id("kotlin-parcelize")
    //for safe args
    id("androidx.navigation.safeargs.kotlin")
}

val secretsProperties = Properties()
val secretsFile = rootProject.file("secrets.properties")

if (!secretsFile.exists()) {
    throw GradleException("secrets.properties file not found")
}

secretsProperties.load(FileInputStream(secretsFile))

val apiKey = secretsProperties.getProperty("NEWS_API_KEY")
    ?: throw GradleException("NEWS_API_KEY not found")


android {
    namespace = "com.example.news_app"
    compileSdk = 35

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
    defaultConfig {
        applicationId = "com.example.news_app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"


        buildConfigField(
            "String",
            "NEWS_API_KEY",
            "\"$apiKey\""
        )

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
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // for Fragments
    implementation("androidx.navigation:navigation-dynamic-features-fragment:2.8.6")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.0")

    //for coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Import the Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:32.8.0"))
// Add the dependency for the Firebase Authentication library
    implementation("com.google.firebase:firebase-auth")

//to deal with Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // OkHttp logging
    implementation("com.squareup.okhttp3:logging-interceptor:4.9.1")

// for slider
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation("me.relex:circleindicator:2.1.6")

    //Glid library (deal with images)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    //kapt("com.github.bumptech.glide:compiler:4.16.0")

//shimmer effect
    implementation("com.facebook.shimmer:shimmer:0.5.0")

    //for Room Database
    implementation("androidx.room:room-runtime:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    //to deal room with coroutine
    implementation("androidx.room:room-ktx:2.6.1")


}