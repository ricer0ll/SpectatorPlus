plugins {
    id("spectatorplus.platform")
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24"
    id("xyz.jpenilla.run-paper") version "3.1.0"
}

description = "Paper server-side companion for the SpectatorPlus mod"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

dependencies {
    // The dev bundle provides both the Paper API and the (Mojang-named, unobfuscated) server internals.
    paperweight.paperDevBundle(property("paper_version").toString())
}

tasks {
    processResources {
        inputs.property("version", project.version)
        filesMatching("paper-plugin.yml") {
            expand(
                mapOf(
                    "version" to project.version,
                    "description" to project.description,
                )
            )
        }
    }

    runServer {
        // "26.3.build.265-stable" -> "26.3"
        minecraftVersion(project.property("paper_version").toString().substringBefore(".build"))
    }
}
