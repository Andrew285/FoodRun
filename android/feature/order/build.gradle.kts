plugins {
    id("foodrun.android.feature")
    id("foodrun.android.paparazzi")
}

android {
    namespace = "com.rainyday.foodrun.feature.order"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:data"))
    implementation(project(":core:domain"))
}