import java.util.Properties

plugins {
    id("com.android.application")
}

// Release signing comes from environment variables (GitHub Actions secrets)
// or from android/keystore.properties on your own computer. Neither is in git.
val keyProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun signingValue(env: String, prop: String): String? = System.getenv(env) ?: keyProps.getProperty(prop)
val storeFilePath = signingValue("CM_KEYSTORE_FILE", "storeFile")

android {
    namespace = "io.github.mrwengkb.classmanager"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.mrwengkb.classmanager"
        minSdk = 24
        targetSdk = 36
        // Bump both for every upload to Play (versionCode must always go up).
        versionCode = 5
        versionName = "0.3.2"
    }

    signingConfigs {
        if (storeFilePath != null) {
            create("release") {
                storeFile = file(storeFilePath)
                storePassword = signingValue("CM_KEYSTORE_PASSWORD", "storePassword")
                keyAlias = signingValue("CM_KEY_ALIAS", "keyAlias")
                keyPassword = signingValue("CM_KEY_PASSWORD", "keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // R8: shrink, optimize and obfuscate the code; drop unused resources.
            // Play warns when obfuscation is below 25%. The mapping file
            // (app/build/outputs/mapping/release/mapping.txt) is also packed into the AAB.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (storeFilePath != null) signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("com.google.androidbrowserhelper:androidbrowserhelper:2.8.0")
    implementation("com.google.android.gms:play-services-ads:25.5.0")

    // Play flagged old androidx.fragment 1.1.0 / androidx.activity 1.0.0 pulled in
    // by the libraries above. Pin current stable versions.
    implementation("androidx.activity:activity:1.13.0")
    implementation("androidx.fragment:fragment:1.9.1")
    implementation("androidx.core:core:1.17.0")
}
