import java.time.Duration

val serviceCoverage: Double by extra(0.80)
val controllerCoverage: Double by extra(0.75)
val facadeCoverage: Double by extra(0.75)
val basePackage: String by extra("dev.vlaship.backoffice")

plugins {
    id("java")
    id("jacoco")
}

jacoco {
    toolVersion = "0.8.16"
}

val mockitoAgent: Configuration by configurations.creating

dependencies {
    mockitoAgent("org.mockito:mockito-core") { isTransitive = false }
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    maxParallelForks = 1
    forkEvery = 100
    timeout.set(Duration.ofMinutes(10))

    jvmArgs = listOf(
        "-Xmx2g",
        "-XX:+UseG1GC",
        "-javaagent:${mockitoAgent.asPath}"
    )

    systemProperty("testcontainers.reuse.enable", "true")

    val isCI = System.getenv("CI") != null || System.getenv("GITHUB_ACTIONS") != null
    if (isCI) {
        systemProperty("testcontainers.ryuk.disabled", "false")
        systemProperty("testcontainers.checks.disable", "false")
    } else {
        // On Windows with Rancher Desktop the Ryuk container fails to mount /var/run/docker.sock
        // (Git Bash path translation corrupts it). Disable Ryuk locally; reuse handles cleanup.
        systemProperty("testcontainers.ryuk.disabled", "true")
    }

    testLogging {
        events("passed", "skipped", "failed")
        showStandardStreams = false
        showExceptions = true
        showCauses = true
        showStackTraces = true
    }

    reports {
        junitXml.required.set(true)
        html.required.set(true)
    }

    doLast {
        println("\n=== Test Execution Complete ===")
        println("Check reports at: build/reports/tests/test/index.html")
    }
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)

    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }

    // Analyse compiled classes only. The default `classDirectories` is the whole
    // source set output, which also carries build/resources/main and makes this task
    // consume processResources' output without declaring a dependency on it.
    classDirectories.setFrom(
        sourceSets.main.get().output.classesDirs.asFileTree.matching {
            exclude(
                "**/config/**",
                "**/model/**",
                "**/exception/**",
                "**/App.class",
                "**/*Config.class",
                "**/*Properties.class"
            )
        }
    )
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.jacocoTestReport)

    val serviceMin = (project.extra["serviceCoverage"] as? Double) ?: 0.80
    val controllerMin = (project.extra["controllerCoverage"] as? Double) ?: 0.75
    val facadeMin = (project.extra["facadeCoverage"] as? Double) ?: 0.75
    val pkg = (project.extra["basePackage"] as? String) ?: "dev.vlaship.backoffice"

    violationRules {
        rule {
            enabled = true
            element = "CLASS"
            includes = listOf("$pkg.service.*")
            excludes = listOf("$pkg.service.AbstractService")
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = serviceMin.toBigDecimal()
            }
        }

        rule {
            enabled = true
            element = "CLASS"
            includes = listOf("$pkg.controller.*")
            excludes = listOf("$pkg.controller.OpenApiController")
            limit {
                counter = "BRANCH"
                value = "COVEREDRATIO"
                minimum = controllerMin.toBigDecimal()
            }
        }

        rule {
            enabled = true
            element = "CLASS"
            includes = listOf("$pkg.facade.*")
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = facadeMin.toBigDecimal()
            }
        }
    }
}

tasks.check {
    dependsOn(tasks.jacocoTestCoverageVerification)
}
