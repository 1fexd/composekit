import com.android.build.api.dsl.AndroidLibrarySourceSet

plugins {
    id("de.infix.testBalloon")
}

android {
//    class com.android.build.gradle.internal.api.DefaultAndroidLibrarySourceSet_Decorated cannot be cast to class com.android.build.gradle.api.AndroidLibrarySourceSet (com.android.build.gradle.internal.api.DefaultAndroidLibrarySourceSet_Decorated and com.android.build.gradle.api.AndroidLibrarySourceSet are in unnamed module of loader org.gradle.internal.classloader.VisitableURLClassLoader$InstrumentingVisitableURLClassLoader @2a7ab924)
    (sourceSets["main"] as AndroidLibrarySourceSet).kotlin.directories.add("src/main/compat")
}

dependencies {
    api(AndroidX.core)
    api(AndroidX.annotation)

    testImplementation("de.infix.testBalloon:testBalloon-framework-core:_")
    testImplementation("de.infix.testBalloon:testBalloon-integration-robolectric:_")
    testImplementation(Testing.junit4)
    testImplementation(AndroidX.test.ext.junit)
    testImplementation(AndroidX.test.ext.junit.ktx)
    testImplementation(kotlin("test"))
    testImplementation("com.willowtreeapps.assertk:assertk:_")
}
