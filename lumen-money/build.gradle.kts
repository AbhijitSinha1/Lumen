// Optional add-on for apps that show money: Indian rupee formatting, amount kinds (debit, credit,
// refunded, transfer), muted paise. Built only on lumen-theme-compose's app-neutral pieces.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    `maven-publish`
}

android {
    namespace = "com.lumen.money"
    compileSdk = 35
    defaultConfig { minSdk = 24 }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    publishing { singleVariant("release") }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    api(project(":lumen-theme-compose"))
}

afterEvaluate {
    publishing.publications.create<MavenPublication>("release") {
        from(components["release"])
        groupId = property("LUMEN_GROUP") as String
        artifactId = "lumen-money"
        version = property("LUMEN_VERSION") as String
    }
}
