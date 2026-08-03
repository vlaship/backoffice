plugins {
    id("java")
    id("org.springframework.boot")
    id("org.springframework.boot.aot")
    id("io.spring.dependency-management")
    id("dev.vlaship.lombok")
    id("dev.vlaship.unpack")
    id("dev.vlaship.git-properties")
    id("dev.vlaship.test-coverage")
}

dependencies {
    implementation(project(":backoffice-api"))

    // avoid warnings
    compileOnly(libs.findbugs)

    // non-null annotations
    compileOnly(libs.jspecify)

    // security
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")

    // web
    implementation(libs.springdocWeb)
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // mapper
    compileOnly(libs.mapstruct)
    annotationProcessor(libs.mapstruct.processor)

    // db
    runtimeOnly("org.postgresql:postgresql")
    implementation(libs.preLiquibase)
    implementation("org.springframework.boot:spring-boot-starter-liquibase")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")

    // cache
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("com.github.ben-manes.caffeine:caffeine")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")

    // actuator, tracing, metrics
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-micrometer-tracing-opentelemetry")
    implementation("io.micrometer:micrometer-tracing-bridge-otel")
    implementation("io.micrometer:micrometer-registry-prometheus")
    implementation("io.opentelemetry:opentelemetry-exporter-otlp")

    // test
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-liquibase-test")
    testImplementation("org.springframework.security:spring-security-test")

    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation(libs.testcontainers)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.testcontainers.redis)
    testImplementation(libs.testcontainers.junit.jupiter)

    testImplementation(libs.mapstruct)
}

springBoot {
    mainClass.set("dev.vlaship.backoffice.App")
}

tasks.bootJar {
    manifest {
        attributes("Implementation-Version" to rootProject.version)
    }
}

tasks.processResources {
    filesMatching("application*.y*ml") {
        filter(
            org.apache.tools.ant.filters.ReplaceTokens::class,
            "tokens" to mapOf("project.version" to rootProject.version.toString())
        )
    }
}
