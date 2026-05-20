plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    // 이렇게 추가해 주시면 됩니다!
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.user.gogoetfwebview"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.user.gogoetfwebview"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        // ✨ debug 블록이 없다면 release 아래에 이렇게 통째로 추가해 줍니다.
        debug {
            applicationIdSuffix = ".debug"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }

    // ✨ BuildConfig 자동 생성을 활성화하는 옵션 추가
    buildFeatures {
        buildConfig = true
    }

    // ✨ 여기에 이 단락을 추가합니다.
    flavorDimensions += "stage"
    productFlavors {
        create("dev") {
            dimension = "stage"
            applicationIdSuffix = ".dev"           // 개발 앱은 패키지 뒤에 .dev가 붙음 (폰에 두 개 다 설치 가능)
            resValue("string", "app_name", "개발용 앱") // 스마트폰에 표시될 앱 이름
        }
        create("prod") {
            dimension = "stage"
            // 운영 앱은 기본 패키지명을 그대로 씁니다.
            resValue("string", "app_name", "운영용 앱") // 스마트폰에 표시될 앱 이름
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation("androidx.security:security-crypto:1.1.0-alpha06")//핀코드
    implementation("androidx.biometric:biometric:1.2.0-alpha05")//생체인식
    // Firebase BoM (버전 관리용) 추가
    implementation(platform("com.google.firebase:firebase-bom:33.1.0"))
    // FCM 라이브러리 추가
    implementation("com.google.firebase:firebase-messaging-ktx")
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
}