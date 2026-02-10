plugins {
    id("java")
    id("io.micronaut.application") version "4.4.2"
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "com.distribuida.app"
version = "0.0.1-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

repositories {
    mavenCentral()
}

micronaut {
    version = "4.4.2"
    runtime("netty")
    testRuntime("junit5")
    processing {
        incremental(true)
        annotations("com.distribuida.app.*")
    }
}

dependencies {

    // 🔹 Annotation Processing
    annotationProcessor("io.micronaut:micronaut-http-validation")
    annotationProcessor("io.micronaut.serde:micronaut-serde-processor")
    annotationProcessor("org.projectlombok:lombok")

    // 🔹 Micronaut Web
    implementation("io.micronaut:micronaut-http-server-netty")
    implementation("io.micronaut:micronaut-http-client")
    implementation("io.micronaut.serde:micronaut-serde-jackson")
    implementation("io.micronaut.validation:micronaut-validation")
    implementation("io.micronaut:micronaut-runtime")

    // 🔥 MICRONAUT AI + OPENAI
    // implementation("io.micronaut.ai:micronaut-ai-openai:1.0.0")  // Librería no disponible en Maven Central

    // 🔹 Jackson
    implementation("com.fasterxml.jackson.core:jackson-databind:2.16.1")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")

    // 🔹 Lombok
    compileOnly("org.projectlombok:lombok")

    // 🔹 Logging & YAML
    runtimeOnly("ch.qos.logback:logback-classic")
    runtimeOnly("org.yaml:snakeyaml")

    // 🔹 Tests
    testImplementation("io.micronaut.test:micronaut-test-junit5")
    testImplementation("org.junit.jupiter:junit-jupiter-api")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
}

application {
    mainClass = "com.distribuida.app.recommend.AppRecommendMain"
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// Asegurarnos de que la tarea `shadowJar` se ejecute antes de `build`.
tasks.named("build") {
    dependsOn("shadowJar")
}

