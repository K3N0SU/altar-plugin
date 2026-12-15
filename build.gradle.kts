plugins {
    java
}

group = "dev.k3nosu"
version = "1.0.0"
description = "Item altars with hologram recipes and shared cooldowns for Paper."

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io") {
        content {
            includeGroup("com.github.DecentSoftware-eu.DecentHolograms")
        }
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly("com.github.DecentSoftware-eu.DecentHolograms:decentholograms:2.10.1") {
        isTransitive = false
    }

    testImplementation("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
    options.compilerArgs.addAll(listOf("-Xlint:deprecation,unchecked"))
}

tasks.processResources {
    filteringCharset = "UTF-8"
    val values = mapOf("version" to project.version.toString())
    inputs.properties(values)
    filesMatching("plugin.yml") {
        expand(values)
    }
}

tasks.jar {
    archiveBaseName.set("AltarPlugin")
    archiveClassifier.set("")
    manifest {
        attributes(
            "Implementation-Title" to "AltarPlugin",
            "Implementation-Version" to project.version,
        )
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<Copy>("dist") {
    group = "distribution"
    description = "Copies the plugin jar into dist/."
    dependsOn(tasks.jar)
    from(tasks.jar.flatMap { it.archiveFile })
    into(layout.projectDirectory.dir("dist"))
    rename { "AltarPlugin-${project.version}.jar" }
}
