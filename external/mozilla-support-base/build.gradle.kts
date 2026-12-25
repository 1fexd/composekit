plugins {
}

dependencies {
    api(AndroidX.core.ktx)
    testImplementation(Testing.robolectric)
    testImplementation(AndroidX.test.ext.junit)
    testImplementation(Testing.junit4)
    testImplementation(kotlin("test"))
}
