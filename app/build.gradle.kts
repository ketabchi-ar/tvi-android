plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
    apply(plugin = "com.google.firebase.crashlytics")
}

fun configValue(name: String, default: String = ""): String {
    return System.getenv(name)
        ?: (project.findProperty(name) as String?)
        ?: default
}

android {
    namespace = "ir.tvi.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "ir.tvi.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 2
        versionName = "1.0.2-alpha"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "API_BASE_URL", "\"https://api.tvi.ir/api/v1/\"")
        buildConfigField("String", "MEDIA_BASE_URL", "\"https://api.tvi.ir\"")
        buildConfigField("String", "CLARITY_PROJECT_ID", "\"${configValue("TVI_CLARITY_PROJECT_ID", "zqypibx6k0")}\"")
        buildConfigField("String", "BAZAAR_RSA_KEY", "\"${configValue("TVI_BAZAAR_RSA_KEY")}\"")
        buildConfigField("String", "MYKET_RSA_KEY", "\"${configValue("TVI_MYKET_RSA_KEY")}\"")
        buildConfigField("String", "ADMOB_APP_ID", "\"${configValue("TVI_ADMOB_APP_ID")}\"")
        manifestPlaceholders["admobAppId"] = configValue(
            "TVI_ADMOB_APP_ID",
            "ca-app-pub-3940256099942544~3347511713"
        )
    }

    flavorDimensions += "store"
    productFlavors {
        create("direct") {
            dimension = "store"
            buildConfigField("String", "STORE_NAME", "\"direct\"")
        }
        create("bazaar") {
            dimension = "store"
            buildConfigField("String", "STORE_NAME", "\"bazaar\"")
        }
        create("myket") {
            dimension = "store"
            buildConfigField("String", "STORE_NAME", "\"myket\"")
            val marketApplicationId = "ir.mservices.market"
            manifestPlaceholders["marketApplicationId"] = marketApplicationId
            manifestPlaceholders["marketBindAddress"] = "$marketApplicationId.InAppBillingService.BIND"
            manifestPlaceholders["marketPermission"] = "$marketApplicationId.BILLING"
        }
        create("googlePlay") {
            dimension = "store"
            buildConfigField("String", "STORE_NAME", "\"google_play\"")
        }
    }

    signingConfigs {
        create("release") {
            val ksPath = System.getenv("TVI_KEYSTORE_PATH")
            if (!ksPath.isNullOrBlank() && file(ksPath).exists()) {
                storeFile = file(ksPath)
                storePassword = System.getenv("TVI_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("TVI_KEY_ALIAS")
                keyPassword = System.getenv("TVI_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            val ksPath = System.getenv("TVI_KEYSTORE_PATH")
            if (!ksPath.isNullOrBlank() && file(ksPath).exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)

    implementation(libs.retrofit)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.coil.compose)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.clarity.compose)

    "bazaarImplementation"(libs.poolakey)
    "myketImplementation"(libs.myket.billing)
    "googlePlayImplementation"(libs.play.billing)
    "googlePlayImplementation"(libs.play.services.ads)

    testImplementation(libs.junit)
}
