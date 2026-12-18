plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.services)
}

// Endpoints/keys live in gradle.properties and are exposed through BuildConfig.
fun stringProperty(name: String): String =
    providers.gradleProperty(name).orNull?.let { "\"$it\"" }
        ?: error("Missing '$name' in gradle.properties")

// Keep only the locales the app itself translates (derived from res/values-*),
// so library string tables for other languages don't bloat the APK.
val appLocales: List<String> = layout.projectDirectory.dir("src/main/res").asFile
    .listFiles { file -> file.isDirectory && file.name.startsWith("values-") }
    .orEmpty()
    .map { it.name.removePrefix("values-") }
    .filter { it.matches(Regex("[a-z]{2,3}(-r[A-Z]{2})?")) }
    .plus("en")
    .distinct()

android {
    namespace = "com.fexed.spacecadetpinball"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.fexed.spacecadetpinball"
        // Floor imposed by Compose, Hilt 2.60 and Firebase BoM 35 (all API 24+).
        minSdk = 24
        targetSdk = 36
        versionCode = 13
        versionName = "2.5"

        buildConfigField("String", "LEADERBOARD_BASE_URL", stringProperty("pinball.leaderboardBaseUrl"))
        buildConfigField("String", "RELEASES_URL", stringProperty("pinball.releasesUrl"))
        buildConfigField("String", "RELEASES_PAGE_URL", stringProperty("pinball.releasesPageUrl"))
        buildConfigField("String", "DEVELOPER_PAGE_URL", stringProperty("pinball.developerPageUrl"))
        buildConfigField("String", "LEADERBOARD_PUBLIC_KEY", stringProperty("pinball.leaderboardPublicKey"))
    }

    androidResources {
        localeFilters += appLocales
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            ndk {
                debugSymbolLevel = "SYMBOL_TABLE"
            }
        }
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)

    testImplementation(libs.junit)
}
