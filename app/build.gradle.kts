plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.google.dagger.hilt.android") // Hilt: Inyección de Dependencias
    kotlin("kapt") // Para el pre-procesamiento de código de Hilt
}

android {
    namespace = "com.sena.adso.edusync"
    compileSdk = 34 // Usaremos 34 como estándar moderno

    defaultConfig {
        applicationId = "com.sena.adso.edusync"
        minSdk = 24
        targetSdk = 34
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
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8 // Usaremos 1.8 (Java 8) como estándar para evitar conflictos con viejas dependencias
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }

    // Habilitar View Binding (Crucial para el LoginActivity que acabamos de terminar)
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    // AndroidX Base
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // 1. NETWORK: Retrofit, GSON y Logging
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // 2. MVVM / LiveData / Coroutines (Lógica Asíncrona)
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3") // Solución al error de 'delay'

    // 3. HILT (Inyección de Dependencias - Pro Tip ADSO)
    implementation("com.google.dagger:hilt-android:2.48.1")
    kapt("com.google.dagger:hilt-android-compiler:2.48.1")
    kapt("androidx.hilt:hilt-compiler:1.2.0")

    // 4. FIREBASE (Módulo 3: Notificaciones)
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
    implementation("com.google.firebase:firebase-messaging-ktx")

    // 5. SEGURIDAD
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // 6. PRUEBAS UNITARIAS (JUnit, Mockito y Coroutines Test - Requisito)
    testImplementation(libs.junit) // JUnit base (desde libs)
    testImplementation("org.mockito:mockito-core:5.8.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("androidx.arch.core:core-testing:2.2.0")

    // Android Tests
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}