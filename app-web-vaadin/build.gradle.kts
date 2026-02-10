plugins {
    java
    id("org.springframework.boot") version "3.3.0"
    id("io.spring.dependency-management") version "1.1.0"
    id("com.vaadin") version "24.3.0"
}

group = "com.example"
version = "1.0.0"
java.sourceCompatibility = JavaVersion.VERSION_21

configurations {
    compileOnly {
        extendsFrom(annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}

val vaadinVersion = "24.3.0"

dependencies {
    // Vaadin
    implementation("com.vaadin:vaadin-spring-boot-starter")

    // Spring Boot
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")

    // Database
    runtimeOnly("com.h2database:h2")

    // Lombok
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")

    // Testing
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("com.vaadin:vaadin-testbench")
}

dependencyManagement {
    imports {
        mavenBom("com.vaadin:vaadin-bom:${vaadinVersion}")
    }
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}

// Vaadin plugin configuration
vaadin {
    productionMode = false
    forceProductionBuild = false
}

// Gradle task para ejecutar en desarrollo
tasks.register("runDev") {
    dependsOn("bootRun")
}

tasks.named<org.springframework.boot.gradle.tasks.run.BootRun>("bootRun") {
    systemProperties = mapOf(
        "spring.profiles.active" to "dev"
    )
}

// Build para producción
tasks.register("buildProd") {
    dependsOn("clean")
    dependsOn("build")
}
