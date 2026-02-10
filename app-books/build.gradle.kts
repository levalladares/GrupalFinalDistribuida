import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import com.github.jengelman.gradle.plugins.shadow.transformers.ServiceFileTransformer

plugins {
    id("java")
    id("application")
    id("com.github.johnrengelman.shadow") version "8.1.1"
    id("org.kordamp.gradle.jandex") version "2.0.0"
}

group = "com.programacion.distribuida"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {

    // LOMBOK
    compileOnly("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")

    // HELIDON (CDI + MicroProfile)
    implementation(platform("io.helidon:helidon-bom:4.1.6"))
    implementation("io.helidon.microprofile.bundles:helidon-microprofile")
    implementation("io.helidon.microprofile.cdi:helidon-microprofile-cdi")

    // DB & JPA
    implementation("io.helidon.integrations.cdi:helidon-integrations-cdi-jpa")
    implementation("io.helidon.integrations.cdi:helidon-integrations-cdi-hibernate")
    implementation("io.helidon.integrations.cdi:helidon-integrations-cdi-jta")           // ← NUEVA
    implementation("io.helidon.integrations.cdi:helidon-integrations-cdi-jta-weld")
    implementation("io.helidon.integrations.cdi:helidon-integrations-cdi-datasource-hikaricp")
    implementation("org.postgresql:postgresql:42.7.4")

    // Flyway
    implementation("org.flywaydb:flyway-core:10.21.0")
    implementation("org.flywaydb:flyway-database-postgresql:10.21.0")

    // Rest Client
    implementation("org.eclipse.microprofile.rest.client:microprofile-rest-client-api")
    implementation("io.helidon.microprofile.rest-client:helidon-microprofile-rest-client")

    // Utilities
    implementation("org.slf4j:slf4j-jdk14:2.0.16")
    implementation("org.modelmapper:modelmapper:3.2.0")
}

application {
    mainClass.set("io.helidon.microprofile.cdi.Main")
}

tasks.named<ShadowJar>("shadowJar") {
    dependsOn("jandex")

    archiveBaseName.set("app-books")
    archiveClassifier.set("all")
    archiveVersion.set("1.0.0")

    mergeServiceFiles()
    transform(ServiceFileTransformer::class.java)

    manifest {
        attributes(mapOf("Main-Class" to "io.helidon.microprofile.cdi.Main"))
    }
}