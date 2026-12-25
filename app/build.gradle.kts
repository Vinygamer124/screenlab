plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.hiep.screenlab"
    compileSdk = 35
    defaultConfig { applicationId = "com.hiep.screenlab"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "1.0" }
    signingConfigs { getByName("debug") {
        val k = file("test.jks")
        if (k.exists()) { storeFile = k; storePassword = "android"; keyAlias = "test"; keyPassword = "android" }
    } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
}
