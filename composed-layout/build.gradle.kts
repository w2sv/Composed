plugins {
    id("w2sv.cmp")
    // ConstraintLayout Compose publishes an Android runtime variant only.
    id("w2sv.android-kmp-library")
}

kotlin {
    sourceSets {
        androidMain.dependencies {
            api(libs.androidx.constraintlayout.compose)
            api(libs.jetbrains.compose.foundation)
            api(libs.jetbrains.compose.runtime)
            api(libs.jetbrains.compose.ui)
            compileOnly(libs.jetbrains.compose.ui.tooling.preview)
        }

        androidHostTest.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.jetbrains.compose.animation)
            implementation(libs.jetbrains.compose.ui.test.junit4)
            implementation(libs.junit)
            implementation(libs.roboelectric)
        }
    }
}
