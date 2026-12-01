import java.util.Properties

val releaseKeystoreFile = rootProject.file("keystore.properties")
val releaseKeystore = Properties().apply {
  if (releaseKeystoreFile.isFile) {
    releaseKeystoreFile.inputStream().use(::load)
  }
}
val ciKeystorePath = providers.environmentVariable("CHRISTMAS_LWP_UPLOAD_KEYSTORE_PATH").orNull
val ciStorePassword = providers.environmentVariable("CHRISTMAS_LWP_UPLOAD_STORE_PASSWORD").orNull
val ciKeyAlias = providers.environmentVariable("CHRISTMAS_LWP_UPLOAD_KEY_ALIAS").orNull
val ciKeyPassword = providers.environmentVariable("CHRISTMAS_LWP_UPLOAD_KEY_PASSWORD").orNull
val ciSigningValues = listOf(
  ciKeystorePath,
  ciStorePassword,
  ciKeyAlias,
  ciKeyPassword,
)
val hasCiSigning = ciSigningValues.all { !it.isNullOrBlank() }
check(ciSigningValues.all { it.isNullOrBlank() } || hasCiSigning) {
  "CI signing requires all four CHRISTMAS_LWP_UPLOAD_* environment variables."
}
val releaseVersionCode = providers.gradleProperty("releaseVersionCode").orNull?.let {
  requireNotNull(it.toIntOrNull()) { "releaseVersionCode must be an integer." }
}
val releaseVersionName = providers.gradleProperty("releaseVersionName").orNull?.also {
  require(it.isNotBlank()) { "releaseVersionName must not be blank." }
}

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.gradle.play.publisher)
}

android {
  namespace = "it.rfmariano.lwp.christmas"
  compileSdk = 37
  defaultConfig {
    applicationId = "it.rfmariano.lwp.christmas"
    minSdk = 26
    targetSdk = 37
    versionCode = releaseVersionCode ?: 1
    versionName = releaseVersionName ?: "1.0.0"
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      if (hasCiSigning) {
        signingConfig = signingConfigs.create("ciRelease") {
          storeFile = rootProject.file(requireNotNull(ciKeystorePath))
          storePassword = requireNotNull(ciStorePassword)
          keyAlias = requireNotNull(ciKeyAlias)
          keyPassword = requireNotNull(ciKeyPassword)
        }
      } else if (releaseKeystoreFile.isFile) {
        signingConfig = signingConfigs.create("release") {
          storeFile = rootProject.file(
            releaseKeystore.getProperty("storeFile"),
          )
          storePassword = releaseKeystore.getProperty("storePassword")
          keyAlias = releaseKeystore.getProperty("keyAlias")
          keyPassword = releaseKeystore.getProperty("keyPassword")
        }
      }
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    aidl = false
    buildConfig = false
    shaders = false
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

play {
  useApplicationDefaultCredentials.set(true)
  track.set("internal")
  releaseStatus.set(com.github.triplet.gradle.androidpublisher.ReleaseStatus.COMPLETED)
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.extended)
  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)
  // Instrumented tests
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests: jUnit, coroutines, Android runner
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)

  // Navigation
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.navigation3.runtime)
  implementation(libs.androidx.lifecycle.viewmodel.navigation3)
}
