import org.jetbrains.kotlin.gradle.ExperimentalJsTestDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.kotlinx.kover")
    id("w2sv.kmp")
    id("w2sv.maven-publishing")
}

kotlin {
    compilerOptions {
        // Decouple the Kotlin compiler version from the language and standard library
        // API versions to benefit from newer tooling (e.g. Playwright-based Wasm testing)
        // and compiler improvements without unnecessarily raising the minimum Kotlin
        // version required by consumers of Composed.
        //
        // Targeting Kotlin 2.4 allows, in principle, consumers to use:
        // - Kotlin 2.3+ on Android/JVM (one language version of forward compatibility).
        // - Kotlin 2.4+ on iOS/Wasm (subject to KLIB compatibility).
        //
        // The API version additionally prevents the use of standard library APIs
        // introduced after Kotlin 2.4. Transitive dependencies may impose stricter
        // compatibility requirements.
        //
        // TODO: Remove these overrides once requiring Kotlin 2.5 or later is acceptable for library consumers,
        //  allowing both versions to follow the compiler version.
        languageVersion = KotlinVersion.KOTLIN_2_4
        apiVersion = KotlinVersion.KOTLIN_2_4
    }

    android {
        namespace = pathBasedPackageName
        compileSdk {
            version = release(37) {
                minorApiLevel = 1
            }
        }
        minSdk = 21

        compilerOptions { jvmTarget = JvmTarget.JVM_11 }
        androidResources { enable = true }
        withHostTest {
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
        }
    }

    jvm()

    wasmJs {
        browser {
            @OptIn(ExperimentalJsTestDsl::class)
            test {
                headless = true
                chromium()
            }
        }
        binaries.executable()
    }

    iosArm64()
    iosSimulatorArm64()
}

// Grant Robolectric access to jdk.internal.access to fix
// java.lang.RuntimeException at AndroidInterceptors.java:88
//        Caused by: java.lang.IllegalAccessException at Reflection.java:394
tasks.withType<Test>()
    .matching { it.name == "testAndroidHostTest" }
    .configureEach {
        jvmArgs(
            "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED"
        )
    }
