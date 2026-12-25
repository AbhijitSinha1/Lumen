// Resources only: colours, fonts, dimensions, motion values, splash. Shared by the Compose and Views modules.
plugins {
    id("com.android.library")
    `maven-publish`
}

android {
    namespace = "com.lumen.tokens"
    compileSdk = 35
    defaultConfig { minSdk = 24 }
    publishing { singleVariant("release") }
}

dependencies {
    api("androidx.core:core-splashscreen:1.0.1")
}

afterEvaluate {
    publishing.publications.create<MavenPublication>("release") {
        from(components["release"])
        groupId = property("LUMEN_GROUP") as String
        artifactId = "lumen-tokens"
        version = property("LUMEN_VERSION") as String
    }
}
