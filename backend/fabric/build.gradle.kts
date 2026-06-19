plugins {
    id("net.fabricmc.fabric-loom")
    alias(libs.plugins.shadow)
}

val shade: Configuration by configurations.creating
val fabricArchiveVersion = project.version.toString().removeSuffix("-SNAPSHOT") + "-anomalyce1"

dependencies {
    minecraft(libs.minecraft)
    implementation(libs.fabric.loader)
    implementation(libs.fabric.api)

    shadeModule(projects.signedvelocityBackendCommon)
    shadeModule(projects.signedvelocityShared)
}

fun DependencyHandlerScope.shadeModule(module: ProjectDependency) {
    shade(module) {
        isTransitive = false
    }
    implementation(module) {
        isTransitive = false
    }
}

tasks {
    shadowJar {
        configurations = listOf(shade)
        archiveFileName.set("${rootProject.name}-Fabric-$fabricArchiveVersion.jar")
        destinationDirectory.set(file("${rootProject.projectDir}/build"))
    }
    processResources {
        filesMatching("fabric.mod.json") {
            expand("version" to project.version)
        }
    }
    assemble {
        dependsOn(shadowJar)
    }
}

java {
    withSourcesJar()
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.withType<JavaCompile> {
    options.release.set(25)
}
