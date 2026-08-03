plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
    id("dev.vlaship.dependencies.versions")
}

group = "dev.vlaship.backoffice"
version = "0.0.0-SNAPSHOT"

tasks.bootJar { enabled = false }
tasks.jar { enabled = true }
