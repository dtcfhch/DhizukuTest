
plugins {
    id("com.android.application")
}

android {
    namespace = "com.dtcfhch.dhizukutest"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.dtcfhch.dhizukutest"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation("io.github.iamr0s:Dhizuku-API:2.6.0")
}
