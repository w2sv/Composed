import org.jetbrains.kotlin.gradle.ExperimentalJsTestDsl

plugins {
    id("w2sv.android-kmp-library")
}

kotlin {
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
