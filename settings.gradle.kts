pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "lumen"
include(":lumen-tokens", ":lumen-theme-compose", ":lumen-theme-views", ":lumen-money", ":catalog")
