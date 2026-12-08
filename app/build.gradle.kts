import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Release signing: read from local.properties (gitignored) or the
// environment, and ONLY applied when all four values exist, so a
// build without them still succeeds (debug). Keys:
//   release.keystore.path / KEYSTORE_PATH  (e.g. keystore/title-chase-release.jks)
//   release.keystore.alias / KEYSTORE_ALIAS
//   release.keystore.storePassword / KEYSTORE_PASSWORD
//   release.keystore.keyPassword / KEY_PASSWORD
// Passwords never live in this file or in the repo.
val keystoreProps = Properties()
val localPropsFile = rootProject.file("local.properties")
if (localPropsFile.exists()) {
    localPropsFile.inputStream().use { keystoreProps.load(it) }
}
fun releaseProp(propName: String, envName: String): String? =
    keystoreProps.getProperty(propName) ?: System.getenv(envName)
val releaseKeystoreFile =
    releaseProp("release.keystore.path", "KEYSTORE_PATH")
        ?.let { rootProject.file(it) }
val hasReleaseSigning = releaseKeystoreFile?.exists() == true &&
    releaseProp("release.keystore.alias", "KEYSTORE_ALIAS") != null &&
    releaseProp("release.keystore.storePassword", "KEYSTORE_PASSWORD") != null &&
    releaseProp("release.keystore.keyPassword", "KEY_PASSWORD") != null

android {
    namespace = "com.titlechase.boxinglegacy"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.titlechase.boxinglegacy"
        minSdk = 24
        targetSdk = 34
        versionCode = 10
        versionName = "0.7.3"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseKeystoreFile
                storeType = "pkcs12"
                storePassword =
                    releaseProp("release.keystore.storePassword", "KEYSTORE_PASSWORD")
                keyAlias =
                    releaseProp("release.keystore.alias", "KEYSTORE_ALIAS")
                keyPassword =
                    releaseProp("release.keystore.keyPassword", "KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }

}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.5")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")
    // v2.2: JUnit for the JVM unit tests in app/src/test/.
    testImplementation("junit:junit:4.13.2")
}
