import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    kotlin("plugin.serialization")
}

kotlin {
    jvm()

    android {
        namespace = "org.example.project.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
            implementation(libs.ktor.client.okhttp)
            implementation("io.ktor:ktor-client-okhttp:2.3.12")
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(compose.materialIconsExtended)
            implementation(libs.kstore)
            implementation(libs.kstore.file)
            implementation("io.github.xxfast:kstore:0.9.1")
            implementation("io.github.xxfast:kstore-file:0.9.1")

            implementation("com.aallam.openai:openai-client:4.2.0")

            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")

            implementation(libs.ktor.client.core)
            implementation("androidx.datastore:datastore-preferences:1.1.1")
            implementation("androidx.compose.material:material-icons-extended:1.6.0")
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }

        jvmMain.dependencies {
            implementation(libs.ktor.client.java)
            implementation("io.ktor:ktor-client-java:2.3.12")
        }
    }
}

compose.resources {
    generateResClass = always
    packageOfResClass = "org.example.project.shared.generated.resources"
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}