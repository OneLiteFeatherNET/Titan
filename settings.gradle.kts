rootProject.name = "titan"


dependencyResolutionManagement {
    repositories {
        mavenCentral()
        // minestom-extensions is published here and, unlike the onelitefeather repository
        // below, needs no credentials - keep it separate so a fresh clone resolves it.
        maven {
            name = "OneLiteFeatherReleases"
            url = uri("https://repo.onelitefeather.dev/releases")
        }
        maven("https://central.sonatype.com/repository/maven-snapshots/")
        maven("https://repository.derklaro.dev/snapshots/")
        maven("https://repository.derklaro.dev/releases/")
        maven {
            name = "OneLiteFeatherRepository"
            url = uri("https://repo.onelitefeather.dev/onelitefeather")
            if (System.getenv("CI") != null) {
                credentials {
                    username = System.getenv("ONELITEFEATHER_MAVEN_USERNAME")
                    password = System.getenv("ONELITEFEATHER_MAVEN_PASSWORD")
                }
            } else {
                credentials(PasswordCredentials::class)
                authentication {
                    create<BasicAuthentication>("basic")
                }
            }
        }
    }

    versionCatalogs {
        create("libs") {
            version("aonyx-bom", "0.8.10")
            version("cloudnet", "4.0.0-RC18-SNAPSHOT")

            version("luckperms", "6.0.2")

            version("tomcat-annotations-api", "6.0.53")

            version("guava", "33.8.0-jre")
            version("minestom-extensions", "2.2.0")
            version("pica", "0.2.2")

            version("mockito", "5.25.0")
            version("archunit", "1.5.1")
            version("pmd", "7.28.0")
            version("avaje-inject", "12.8")
            version("avaje-config", "5.2")
            version("snakeyaml", "2.7")
            version("gson", "2.15.0")

            version("slf4j", "2.0.20")
            version("logback", "1.6.10")
            version("sentry", "8.65.1")
            // The API the OpenTelemetry Java agent 2.16.0 bundles (SDK/API 1.50.0); keep both in step.
            version("opentelemetry", "1.69.1")

            version("hibernate", "7.4.18.Final")
            version("hikaricp", "7.1.0")
            version("postgresql", "42.7.15")
            version("flyway", "13.15.0")
            version("testcontainers", "2.0.5")

            // Minestom
            library("aonyx-bom", "net.onelitefeather", "aonyx-bom").versionRef("aonyx-bom")
            library("minestom","net.minestom", "minestom").withoutVersion()
            // OneLiteFeather fork of the archived hollow-cube/minestom-ce-extensions. Same
            // packages (net.hollowcube.minestom.extensions, net.minestom.server.extensions), but
            // extension dependencies resolve through Maven Resolver instead of the Kotlin-based
            // DependencyGetter, so no Kotlin stdlib is needed on the class path anymore.
            library("minestom-extensions-bom", "net.onelitefeather", "minestom-extensions-bom").versionRef("minestom-extensions")
            library("minestom-extensions", "net.onelitefeather", "minestom-extensions").withoutVersion()
            // Generates extension.json from @ExtensionInfo at compile time; source retention, so
            // the annotation itself never reaches the extension jar.
            library("minestom-extensions-processor", "net.onelitefeather", "minestom-extensions-processor").withoutVersion()
            library("aves", "net.theevilreaper", "aves").withoutVersion()
            library("adventure.minimessage", "net.kyori", "adventure-text-minimessage").withoutVersion()

            library("tomcat-annotations-api", "org.apache.tomcat", "annotations-api").versionRef("tomcat-annotations-api")

            library("cloudnet-bom", "eu.cloudnetservice.cloudnet", "bom").versionRef("cloudnet")
            library("cloudnet-bridge", "eu.cloudnetservice.cloudnet", "bridge-api").withoutVersion()
            library("cloudnet-bridge-impl", "eu.cloudnetservice.cloudnet", "bridge-impl").withoutVersion()
            library("cloudnet-driver-api", "eu.cloudnetservice.cloudnet", "driver-api").withoutVersion()
            library("cloudnet-driver-impl", "eu.cloudnetservice.cloudnet", "driver-impl").withoutVersion()
            library("cloudnet-platform-inject", "eu.cloudnetservice.cloudnet", "platform-inject-api").withoutVersion()
            library("cloudnet-jvm-wrapper", "eu.cloudnetservice.cloudnet", "wrapper-jvm-api").withoutVersion()

            library("junit.api", "org.junit.jupiter", "junit-jupiter-api").withoutVersion()
            library("junit.engine", "org.junit.jupiter", "junit-jupiter-engine").withoutVersion()
            library("junit.params", "org.junit.jupiter", "junit-jupiter-params").withoutVersion()
            library("junit.platform.launcher", "org.junit.platform", "junit-platform-launcher").withoutVersion()

            library("luckperms.api", "net.luckperms", "api").versionRef("luckperms")
            library("luckperms.minestom.loader", "net.luckperms", "minestom-loader").versionRef("luckperms")

            library("cyano", "net.onelitefeather", "cyano").withoutVersion()
            library("pica", "net.onelitefeather", "pica").versionRef("pica")
            library("mockito", "org.mockito", "mockito-core").versionRef("mockito")
            library("archunit", "com.tngtech.archunit", "archunit-junit5").versionRef("archunit")

            // Compile-time dependency injection for the lobby feature modules and their platform
            // services; see openspec/changes/avaje-dependency-injection.
            library("avaje-inject", "io.avaje", "avaje-inject").versionRef("avaje-inject")
            library("avaje-inject-generator", "io.avaje", "avaje-inject-generator").versionRef("avaje-inject")
            library("avaje-config", "io.avaje", "avaje-config").versionRef("avaje-config")
            library("snakeyaml", "org.yaml", "snakeyaml").versionRef("snakeyaml")
            // Otis JSON for the settings adapter (platform/otis); the same Gson Minestom already brings.
            library("gson", "com.google.code.gson", "gson").versionRef("gson")

            // Guava: unrelocated, expected by LuckPerms (was transitive via CloudNet).
            library("guava", "com.google.guava", "guava").versionRef("guava")

            // Logging. slf4j-api used to arrive transitively through Minestom and no binding was
            // ever declared, so the shipped fat jars logged nothing at all ("No SLF4J providers
            // were found"). Declare both explicitly: the API where code compiles against it, the
            // Logback binding as runtimeOnly in the two application modules.
            library("slf4j-api", "org.slf4j", "slf4j-api").versionRef("slf4j")
            library("logback-classic", "ch.qos.logback", "logback-classic").versionRef("logback")

            // Error reporting. sentry-logback is the appender referenced from logback.xml; it
            // pulls io.sentry:sentry, which TitanObservability compiles against.
            library("sentry-bom", "io.sentry", "sentry-bom").versionRef("sentry")
            library("sentry", "io.sentry", "sentry").withoutVersion()
            library("sentry-logback", "io.sentry", "sentry-logback").withoutVersion()

            // Only the API is compiled against: the agent provides the SDK at runtime, without it
            // every span and counter is a no-op. The SDK is for tests only (TestTelemetry).
            library("opentelemetry-bom", "io.opentelemetry", "opentelemetry-bom").versionRef("opentelemetry")
            library("opentelemetry-api", "io.opentelemetry", "opentelemetry-api").withoutVersion()
            library("opentelemetry-sdk-testing", "io.opentelemetry", "opentelemetry-sdk-testing").withoutVersion()

            // Persistence: one pool and one SessionFactory per process, see the :persistence module.
            // Flyway (not Liquibase) because Liquibase Core is no longer Apache-2.0 licensed.
            library("hibernate-core", "org.hibernate.orm", "hibernate-core").versionRef("hibernate")
            library("hikaricp", "com.zaxxer", "HikariCP").versionRef("hikaricp")
            library("postgresql", "org.postgresql", "postgresql").versionRef("postgresql")
            library("flyway-core", "org.flywaydb", "flyway-core").versionRef("flyway")
            library("flyway-postgresql", "org.flywaydb", "flyway-database-postgresql").versionRef("flyway")
            library("testcontainers-postgresql", "org.testcontainers", "testcontainers-postgresql").versionRef("testcontainers")
            library("testcontainers-junit", "org.testcontainers", "testcontainers-junit-jupiter").versionRef("testcontainers")
        }
    }
}

include("runtime")
include("core")
include("persistence")
include("common")
include("setup")
include("bridge")

// Every lobby feature column is a directory under features/ with its own build.gradle.kts - a new
// column needs no change here or to any app variant's build file (see titanFeatureProjectPaths
// below and titan.column/titan.app-variant). Sorted so the project list (and a variant's
// dependency order) is deterministic.
val featureProjectPaths = mutableListOf<String>()
file("features").listFiles()
    ?.filter { it.isDirectory && File(it, "build.gradle.kts").exists() }
    ?.sortedBy { it.name }
    ?.forEach { featureDir ->
        val path = "features:${featureDir.name}"
        include(path)
        featureProjectPaths += ":$path"
    }
gradle.extensions.extraProperties["titanFeatureProjectPaths"] = featureProjectPaths.toList()

// Every permission platform module is a directory under platform/ with its own
// build.gradle.kts - mirrors the features/ scan above. A variant opts into one by depending on
// its project (see titan.app-variant).
file("platform").listFiles()
    ?.filter { it.isDirectory && File(it, "build.gradle.kts").exists() }
    ?.sortedBy { it.name }
    ?.forEach { platformDir -> include("platform:${platformDir.name}") }

// Every app variant is a directory under apps/ with its own build.gradle.kts - see titan.app-variant.
file("apps").listFiles()
    ?.filter { it.isDirectory && File(it, "build.gradle.kts").exists() }
    ?.sortedBy { it.name }
    ?.forEach { appDir -> include("apps:${appDir.name}") }
