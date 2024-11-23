buildscript {
    repositories { mavenCentral() }

    dependencies {
        classpath("org.testcontainers:postgresql:1.19.3")
        classpath("org.flywaydb:flyway-database-postgresql:10.20.1")
    }

    configurations.all {
        resolutionStrategy {
            force("org.apache.commons:commons-compress:1.25.0")
        }
    }
}

rootProject.name = "todo"
