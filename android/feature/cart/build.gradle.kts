plugins {
    id("foodrun.android.feature")
    id("foodrun.android.room")
    id("foodrun.android.paparazzi")
}

android {
    namespace = "com.rainyday.foodrun.feature.cart"

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:domain"))
}