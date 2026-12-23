plugins {
    kotlin("multiplatform")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
    id("com.android.application")
}

android {
    namespace = "com.malubifrost.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.malubifrost.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 21000
        versionName = "2.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.malubifrost.app"
}

kotlin {
    jvm()
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }
    listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "MaluBifrost"
            isStatic = true
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation("io.ktor:ktor-client-core:2.3.12")
            }
        }
        jvmMain {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation("io.ktor:ktor-client-okhttp:2.3.12")
            }
        }
        androidMain {
            dependencies {
                implementation("androidx.compose.material3:material3:1.3.1")
                implementation("androidx.activity:activity-compose:1.9.3")
                implementation("androidx.activity:activity-ktx:1.9.3")
                implementation("io.ktor:ktor-client-okhttp:2.3.12")
            }
        }
        iosMain {
            dependencies {
                implementation("io.ktor:ktor-client-darwin:2.3.12")
            }
        }
    }
}
