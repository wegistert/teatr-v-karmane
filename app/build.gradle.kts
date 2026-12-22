plugins {
    alias(libs.plugins.android.application)
}

val apiUrl = providers.gradleProperty("teatr.url").orNull
val apiKey = providers.gradleProperty("teatr.anonKey").orNull
val demo = apiUrl.isNullOrBlank() && apiKey.isNullOrBlank()
require(demo || (apiUrl?.startsWith("https://") == true && !apiKey.isNullOrBlank())) {
    "Configure both teatr.url (HTTPS) and teatr.anonKey, or omit both for demo mode"
}

android {
    buildFeatures { buildConfig = true }
    namespace = "com.example.teatr"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.teatr"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        if (demo) applicationIdSuffix = ".demo"
        buildConfigField("boolean", "DEMO", demo.toString())
        buildConfigField("String", "API_URL", "\"" + (apiUrl ?: "https://demo.invalid/") + "\"")
        buildConfigField("String", "ANON_KEY", "\"" + (apiKey ?: "demo") + "\"")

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
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")

    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.google.code.gson:gson:2.10.1")

    implementation("de.hdodenhof:circleimageview:3.1.0")

    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")
    implementation("com.google.zxing:core:3.5.3")
}
