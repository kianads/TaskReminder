plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.example.taskreminder"
    compileSdk = 34
    defaultConfig { applicationId = "com.example.taskreminder"; minSdk = 21; targetSdk = 34; versionCode = 5; versionName = "1.4" }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies { implementation("androidx.appcompat:appcompat:1.7.0"); implementation("com.google.android.material:material:1.12.0")  }
