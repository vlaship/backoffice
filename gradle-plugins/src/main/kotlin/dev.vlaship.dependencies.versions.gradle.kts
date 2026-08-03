import com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask

plugins {
    id("com.github.ben-manes.versions")
}

tasks.named<DependencyUpdatesTask>("dependencyUpdates") {
    rejectVersionIf {
        val version = candidate.version.lowercase()
        listOf("alpha", "beta", "rc", "cr", "m1", "m2", "m3", "m4", "milestone", "preview")
            .any { version.contains(it) }
    }
}
