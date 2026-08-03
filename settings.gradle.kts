rootProject.name = "backoffice"

pluginManagement {
    repositories {
        gradlePluginPortal()
        maven { url = uri("https://repo.spring.io/release") }
    }
    includeBuild("gradle-plugins")
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

include("backoffice-api")
include("backoffice-app")
include("backoffice-client")
