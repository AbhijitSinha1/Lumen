// XML Views theme: Theme.Lumen with text appearances, shape appearances and widget styles.
plugins {
    id("com.android.library")
    `maven-publish`
}

android {
    namespace = "com.lumen.theme.views"
    compileSdk = 35
    defaultConfig { minSdk = 24 }
    publishing { singleVariant("release") }
}

dependencies {
    api(project(":lumen-tokens"))
    // Views apps need Material Components on their classpath for Theme.Material3 and the widgets.
    api("com.google.android.material:material:1.12.0")
}

afterEvaluate {
    publishing.publications.create<MavenPublication>("release") {
        from(components["release"])
        groupId = property("LUMEN_GROUP") as String
        artifactId = "lumen-theme-views"
        version = property("LUMEN_VERSION") as String
    }
}
