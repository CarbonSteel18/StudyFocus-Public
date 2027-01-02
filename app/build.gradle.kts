plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.kapt")
}

val releaseKeystorePath = System.getenv("ANDROID_KEYSTORE_PATH")
val releaseKeystorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
val releaseKeyAlias = System.getenv("ANDROID_KEY_ALIAS")
val releaseKeyPassword = System.getenv("ANDROID_KEY_PASSWORD")

// Release tags define both the visible app version and Android's install ordering.
// CI test builds must pass the latest stable release tag explicitly; never guess a version.
val requestedReleaseTag = System.getenv("STUDYFOCUS_RELEASE_LABEL")
    ?.takeIf { it.isNotBlank() }
    ?: System.getenv("GITHUB_REF_NAME")?.takeIf { it.startsWith("v") }
    ?: throw GradleException(
        "Missing StudyFocus version. Set STUDYFOCUS_RELEASE_LABEL to a release tag (for example v1.0.8c)."
    )
val releaseVersionMatch = Regex("^v?(\\d+)\\.(\\d+)\\.(\\d+)([a-z]*)$", RegexOption.IGNORE_CASE)
    .matchEntire(requestedReleaseTag)
    ?: throw GradleException("Invalid StudyFocus release tag: $requestedReleaseTag")

val versionMajor = releaseVersionMatch.groupValues[1].toInt()
val versionMinor = releaseVersionMatch.groupValues[2].toInt()
val versionPatch = releaseVersionMatch.groupValues[3].toInt()
val versionSuffix = releaseVersionMatch.groupValues[4].lowercase()
val suffixOrdinal = versionSuffix.fold(0) { total, character ->
    total * 26 + (character - 'a' + 1)
}

if (versionMajor > 210 || versionMinor > 99 || versionPatch > 99 || suffixOrdinal > 999) {
    throw GradleException("Release version is outside the supported Android versionCode range: $requestedReleaseTag")
}

val appVersionName = "$versionMajor.$versionMinor.$versionPatch$versionSuffix"
val appVersionCode = versionMajor * 10_000_000 + versionMinor * 100_000 +
    versionPatch * 1_000 + suffixOrdinal
if (appVersionCode > 2_100_000_000) {
    throw GradleException("Generated Android versionCode exceeds 2,100,000,000: $appVersionCode")
}
val releaseLabel = "v$appVersionName"

android {
    namespace = "com.study.focus"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.study.focus"
        minSdk = 26
        targetSdk = 34
        versionCode = appVersionCode
        versionName = appVersionName
        buildConfigField("String", "RELEASE_LABEL", "\"$releaseLabel\"")
    }

    buildFeatures {
        buildConfig = true
    }

    signingConfigs {
        if (
            !releaseKeystorePath.isNullOrBlank() &&
            !releaseKeystorePassword.isNullOrBlank() &&
            !releaseKeyAlias.isNullOrBlank() &&
            !releaseKeyPassword.isNullOrBlank()
        ) {
            create("release") {
                storeFile = file(releaseKeystorePath)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            if (!releaseKeystorePath.isNullOrBlank()) {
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

    testOptions {
        unitTests.isIncludeAndroidResources = true
        // Robolectric downloads its Android SDK instrumented jar at test runtime.
        // Use the same Google-hosted Maven Central mirror as Gradle dependency
        // resolution to avoid intermittent Maven Central endpoint failures in CI.
        unitTests.all {
            it.systemProperty(
                "robolectric.dependency.repo.url",
                "https://maven-central.storage-download.googleapis.com/maven2/"
            )
        }
    }
}

dependencies {
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("com.google.android.gms:play-services-auth:21.3.0")
    kapt("androidx.room:room-compiler:2.6.1")

    testImplementation("junit:junit:4.13.2")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.room:room-testing:2.6.1")
    testImplementation("org.robolectric:robolectric:4.14.1")
}

kapt {
    correctErrorTypes = true
    arguments {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}
