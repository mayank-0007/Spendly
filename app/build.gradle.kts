plugins {
  alias(libs.plugins.android.application)
}

android {
  namespace = "com.spendly"
  compileSdk = 33
  defaultConfig {
    applicationId = "com.spendly"
    minSdk = 21
    targetSdk = 33
    versionCode = 1
    versionName = "1.0"
    testInstrumentationRunner "androidx.test.runner.AndroidJUnitRunner"
  }

  buildTypes {
    release {
      isMinifyEnabled = false
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

dependencies {
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  testImplementation(libs.junit)
}