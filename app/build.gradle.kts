import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    // [P13] KSP untuk men-generate kode Room (AppDatabase_Impl)
    alias(libs.plugins.ksp)
}

// [P12] Kredensial Supabase dibaca dari local.properties (tidak ikut ter-push ke GitHub)
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun localProp(key: String): String = localProps.getProperty(key, "").trim()

android {
    namespace = "com.example.ksh_latio"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.ksh_latio"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "SUPABASE_URL", "\"${localProp("SUPABASE_URL")}\"")
        buildConfigField("String", "SUPABASE_KEY", "\"${localProp("SUPABASE_KEY")}\"")
        buildConfigField("String", "SUPABASE_SCHEMA", "\"${localProp("SUPABASE_SCHEMA").ifEmpty { "sawitmon" }}\"")
    }

    // [P3] ViewBinding aktif
    buildFeatures {
        viewBinding = true
        buildConfig = true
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
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.fragment.ktx)

    // [P9] GridLayout
    implementation(libs.androidx.gridlayout)
    // [P10] Glide (gambar dari URL)
    implementation(libs.glide)
    annotationProcessor(libs.glide.compiler)
    // [P11] RecyclerView, ViewPager2, DotsIndicator
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.viewpager2)
    implementation(libs.dotsindicator)
    implementation(libs.androidx.swiperefreshlayout)

    // [P12] Retrofit + Gson + Coroutines (REST API Supabase)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.coroutines.android)

    // [P13] Room Database
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // [P14] Camera Capture, QR Code, Scan QR (ZXing, CameraX, ML Kit)
    implementation("com.google.zxing:core:3.5.2")
    implementation("androidx.camera:camera-camera2:1.3.3")
    implementation("androidx.camera:camera-lifecycle:1.3.3")
    implementation("androidx.camera:camera-view:1.3.3")
    implementation("com.google.mlkit:barcode-scanning:17.2.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}