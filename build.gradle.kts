import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

plugins {
    kotlin("jvm") version "2.2.21"
    kotlin("plugin.spring") version "2.2.21"
    id("org.springframework.boot") version "4.0.0"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.asciidoctor.jvm.convert") version "4.0.5"
    kotlin("plugin.jpa") version "2.2.21"
    id("org.liquibase.gradle") version "2.2.0"
}

group = "com.qwhomes"
version = "0.0.1-SNAPSHOT"
description = "qwhomes-kotlin"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

extra["snippetsDir"] = file("build/generated-snippets")

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("tools.jackson.module:jackson-module-kotlin")
    implementation("org.liquibase:liquibase-core")
    implementation("org.apache.poi:poi:5.4.0")
    implementation("org.apache.poi:poi-ooxml:5.4.0")
    implementation("io.jsonwebtoken:jjwt-api:0.11.5")
    implementation("com.github.ben-manes.caffeine:caffeine")


    developmentOnly("org.springframework.boot:spring-boot-devtools")

    runtimeOnly("org.postgresql:postgresql")

    testImplementation("org.springframework.boot:spring-boot-restdocs")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testImplementation("org.springframework.restdocs:spring-restdocs-mockmvc")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")


    liquibaseRuntime("org.liquibase:liquibase-core")
    liquibaseRuntime("org.liquibase:liquibase-groovy-dsl")
    liquibaseRuntime( "org.postgresql:postgresql")
    liquibaseRuntime("org.yaml:snakeyaml:2.3")
    liquibaseRuntime("info.picocli:picocli:4.7.6")
    liquibaseRuntime("org.liquibase.ext:liquibase-hibernate6:4.33.0")
    liquibaseRuntime(sourceSets["main"].output)
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
    }
}

allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.MappedSuperclass")
    annotation("jakarta.persistence.Embeddable")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.test {
    outputs.dir(project.extra["snippetsDir"]!!)
}

tasks.asciidoctor {
    inputs.dir(project.extra["snippetsDir"]!!)
    dependsOn(tasks.test)
}


// Liquibase Configurations
val fileName = project.findProperty("filename")?.toString()
val timeStampStr: String = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
    .withZone(ZoneId.systemDefault())
    .format(Instant.now())


fileName?.let {
    extra["fileName"] = it
}

extra.apply {
    this["LIQUIBASE_DB_URL"] = "jdbc:postgresql://localhost:5432/qwhomes"
    this["LIQUIBASE_DB_USER"] = "postgres"
    this["LIQUIBASE_DB_PASSWORD"] = "1234"
    this["CHANGELOG_FILE_PATH"] = buildString {
        append("src/main/resources/db/changelog/")
        append(timeStampStr)
        append("_")
        append(fileName)
        append("_changelog.xml")
    }
    this["LIQUIBASE_SCHEMA"] = "public"
    this["LIQUIBASE_DRIVER_NAME"] = "org.postgresql.Driver"
}

liquibase {
    activities.register("diffLogLocal") {
        if(!project.hasProperty("fileName")) {
            throw GradleException("Please provide 'fileName' property. Example: -PfileName=add_new_table")
        }
        this.arguments = mapOf<String, String>(
            "driver" to project.ext["LIQUIBASE_DRIVER_NAME"] as String,
            "url" to project.ext["LIQUIBASE_DB_URL"] as String,
            "username" to project.ext["LIQUIBASE_DB_USER"] as String,
            "password" to project.ext["LIQUIBASE_DB_PASSWORD"] as String,
            "changeLogFile" to project.ext["CHANGELOG_FILE_PATH"] as String,
            "defaultSchemaName" to project.ext["LIQUIBASE_SCHEMA"] as String,
            "referenceUrl" to "hibernate:spring:com.qwhomes?hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect&hibernate.physical_naming_strategy=org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy&hibernate.implicit_naming_strategy=org.springframework.boot.orm.jpa.hibernate.SpringImplicitNamingStrategy&hibernate.default_schema=${project.ext["LIQUIBASE_SCHEMA"]}",
            "classpath" to sourceSets["main"].runtimeClasspath.asPath
        )
    }

    runList = "diffLogLocal"
}