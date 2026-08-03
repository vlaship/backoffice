import org.gradle.api.tasks.Copy

plugins {
    id("java-library")
    id("org.springframework.boot")
}

tasks.register<Copy>("unpack") {
    dependsOn("build")
    from(zipTree(tasks.bootJar.get().archiveFile.get()))
    into("build/unpacked")
}
