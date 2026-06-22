plugins {
    id("foodrun.android.feature")
    id("foodrun.android.room")
    id("foodrun.android.paparazzi")
}

android {
    namespace = "com.rainyday.foodrun.feature.cart"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:domain"))
}