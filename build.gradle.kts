import org.springframework.boot.gradle.tasks.bundling.BootBuildImage
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.images.PullPolicy

plugins {
    kotlin("jvm") version "2.1.0"
    kotlin("plugin.spring") version "2.1.0"
    kotlin("plugin.serialization") version "2.1.0"
    id("org.springframework.boot") version "3.4.1"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.flywaydb.flyway") version "11.0.0"
    id("org.jooq.jooq-codegen-gradle") version "3.19.15"
    id("org.jetbrains.kotlinx.kover") version "0.9.0"
    id("de.undercouch.download") version "5.6.0"
}

group = "cr.edify.demo"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

extra["kotlin.version"] = "2.1.0"
extra["kotlin-coroutines.version"] = "1.10.1"
extra["kotlin-serialization.version"] = "1.7.0"

dependencies {
    implementation(platform("org.springframework.cloud:spring-cloud-dependencies:2024.0.0"))
    implementation(platform("io.arrow-kt:arrow-stack:1.2.4"))
    implementation(platform("io.awspring.cloud:spring-cloud-aws-dependencies:3.0.0"))

    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-jooq")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-client")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.springframework.session:spring-session-core")
    implementation("org.springframework.session:spring-session-data-redis")
    implementation("org.springframework.boot:spring-boot-starter-data-redis-reactive")
    implementation("org.springframework.cloud:spring-cloud-starter-config")
    implementation("org.springframework:spring-r2dbc")
    implementation("io.awspring.cloud:spring-cloud-aws-starter-secrets-manager")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlinx:kotlinx-html-jvm:0.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json")
    implementation("io.projectreactor.kotlin:reactor-kotlin-extensions")
    implementation("org.flywaydb:flyway-core")
    implementation("org.flywaydb:flyway-database-postgresql")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")
    implementation("org.jooq:jooq-kotlin")
    implementation("org.jooq:jooq-kotlin-coroutines:${dependencyManagement.importedProperties["jooq.version"]}")
    implementation("com.github.f4b6a3:uuid-creator:6.0.0")
    implementation("io.arrow-kt:arrow-core")
    implementation("io.arrow-kt:arrow-fx-coroutines")

    testAndDevelopmentOnly("org.springframework.boot:spring-boot-devtools")

    runtimeOnly("io.micrometer:micrometer-registry-prometheus")
    runtimeOnly("org.postgresql:postgresql")
    runtimeOnly("org.postgresql:r2dbc-postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("io.projectreactor:reactor-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testImplementation("org.springframework.security:spring-security-test")
    testImplementation("org.testcontainers:junit-jupiter")
    testImplementation("org.testcontainers:postgresql")
    testImplementation("org.testcontainers:r2dbc")
    testImplementation("io.mockk:mockk:1.13.13")
    testImplementation("com.ninja-squad:springmockk:4.0.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test")
    testImplementation("io.kotest:kotest-runner-junit5:5.9.1")
    testImplementation("io.kotest:kotest-framework-datatest:5.9.1")
    testImplementation("io.kotest.extensions:kotest-assertions-arrow:1.4.0")
    testImplementation("it.skrape:skrapeit:1.2.2")

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    jooqCodegen("org.postgresql:postgresql")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

tasks.register("rdsCertificate") {
    doLast {
        val bindingDir = layout.buildDirectory.dir("buildpacks/bindings/rds-ca-cert")
        mkdir(bindingDir)
        download.run {
            src("https://truststore.pki.rds.amazonaws.com/global/global-bundle.pem")
            dest(bindingDir)
            overwrite(false)
        }
        val bindingTypeFile = bindingDir.map { it.file("type").asFile }.get()
        bindingTypeFile.createNewFile()
        bindingTypeFile.writeText("ca-certificates")
    }
}

tasks.named<BootBuildImage>("bootBuildImage") {
    dependsOn("rdsCertificate")

    buildpacks.set(
        listOf(
            "paketo-buildpacks/ca-certificates@3.9.0",
            "gcr.io/paketo-buildpacks/adoptium:12.0.0",
            "paketo-buildpacks/syft@2.6.1",
            "paketo-buildpacks/executable-jar@6.12.0",
            "paketo-buildpacks/dist-zip@5.9.0",
            "paketo-buildpacks/spring-boot@5.32.0",
            "gcr.io/paketo-buildpacks/health-checker:2.6.0"
        )
    )

    val bindingDir = layout.buildDirectory.dir("buildpacks/bindings/rds-ca-cert").get().asFile.absolutePath
    bindings.add("${bindingDir}:/platform/bindings/rds-ca-cert")
    environment.put("BP_HEALTH_CHECKER_ENABLED", "true")
    environment.put("BP_EMBED_CERTS", "true")
}

tasks.withType<Test> {
    useJUnitPlatform()
    finalizedBy(tasks.koverHtmlReport)
}

val databaseContainer = createDatabaseContainer()

flyway {
    url = databaseContainer.jdbcUrl
    user = databaseContainer.username
    password = databaseContainer.password
}

jooq {
    configuration {
        jdbc {
            driver = "org.postgresql.Driver"
            url = flyway.url
            user = flyway.user
            password = flyway.password
        }
        generator {
            name = "org.jooq.codegen.KotlinGenerator"
            database {
                name = "org.jooq.meta.postgres.PostgresDatabase"
                inputSchema = "public"
                excludes = "flyway_schema_history"
            }
            generate {
                isDeprecated = false
                isRecords = true
                isPojos = false
                isFluentSetters = true
                isKotlinNotNullRecordAttributes = true
                isKotlinNotNullInterfaceAttributes = true
            }
            target {
                packageName = "cr.edify.demo.jooq"
            }
            strategy {
                name = "org.jooq.codegen.DefaultGeneratorStrategy"
            }
        }
    }
}

tasks.named<org.jooq.codegen.gradle.CodegenTask>("jooqCodegen") {
    dependsOn(tasks.flywayMigrate)

    inputs.dir("src/main/resources/db/migration")
        .withPropertyName("migrations")
        .withPathSensitivity(PathSensitivity.RELATIVE)

    doLast {
        databaseContainer.stop()
    }
}

tasks.named("compileKotlin") {
    dependsOn(tasks.named("jooqCodegen"))
}

fun createDatabaseContainer(): PostgreSQLContainer<*> {
    val container = PostgreSQLContainer("postgres:17.2-alpine")
        .withImagePullPolicy(PullPolicy.alwaysPull())
    container.start()
    return container
}
