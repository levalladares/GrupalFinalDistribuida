plugins {
    id("com.github.johnrengelman.shadow") version "8.1.1"
    id("io.micronaut.application") version "4.4.2" // Plugin versión 4.4.x
    id("io.micronaut.aot") version "4.4.2"
    id("io.freefair.lombok") version "8.6" // Versión más estable para Gradle 8
}

version = "1.0-SNAPSHOT"
group = "com.programacion.distribuida"

repositories {
    mavenCentral()

}

micronaut {
    // 1. AJUSTE: Sincroniza la versión con el plugin (4.4.2)
    version.set("4.4.2")
    runtime("netty")
    testRuntime("junit5")
    processing {
        incremental(true)
        annotations("com.programacion.distribuida.customers.*")
    }
}

dependencies {
    // 2. AJUSTE: Usa el BOM de la plataforma, es más robusto que el core solo
    implementation(platform("io.micronaut.platform:micronaut-platform:4.4.2"))

    // Annotation Processors
    annotationProcessor("org.projectlombok:lombok")
    annotationProcessor("io.micronaut:micronaut-http-validation")
    annotationProcessor("io.micronaut.serde:micronaut-serde-processor")
    annotationProcessor("io.micronaut.data:micronaut-data-processor")

    // Core & Serde
    implementation("io.micronaut:micronaut-http-server-netty")
    implementation("io.micronaut:micronaut-runtime")
    implementation("io.micronaut:micronaut-http-client")
    implementation("io.micronaut.serde:micronaut-serde-jackson")

    // Data JPA & SQL
    implementation("io.micronaut.data:micronaut-data-hibernate-jpa")
    implementation("io.micronaut.sql:micronaut-jdbc-hikari")
    implementation("io.micronaut.sql:micronaut-hibernate-jpa")
    runtimeOnly("org.postgresql:postgresql")

    // Discovery & Validation
    implementation("io.micronaut.discovery:micronaut-discovery-client")
    implementation("io.micronaut.validation:micronaut-validation")

    // 3. AJUSTE: No es necesario poner versiones manuales a Jakarta
    // si el BOM de Micronaut ya las gestiona.
    compileOnly("jakarta.persistence:jakarta.persistence-api")
    compileOnly("jakarta.transaction:jakarta.transaction-api")

    // Logging & Test
    runtimeOnly("ch.qos.logback:logback-classic")
    testImplementation("io.micronaut.test:micronaut-test-junit5")
}

application {
    // Verifica que "AppCustumersMain" esté bien escrito (¿tal vez es Customers con 'o'?)
    mainClass.set("com.programacion.distribuida.customers.AppCustumersMain")
}

java {
    // Asegúrate de tener instalado el JDK 21 en tu sistema
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}