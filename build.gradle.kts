plugins {
    id("java-library")
    id("maven-publish")
    alias(libs.plugins.loom)
}

val buildNumber = System.getenv("BUILD_NUMBER") ?: "NO-CI"

group = "com.bergerkiller.bukkit"
version = "2.0.6-SNAPSHOT"

base {
    archivesName.set("TrainCarts-Fabric")
}

repositories {
    mavenCentral()
    maven("https://ci.mg-dev.eu/plugin/repository/everything/") {
        name = "MGDev"
        // Only the jars are needed. The POMs refer to snapshot versions which no longer exist.
        metadataSources { artifact() }
        content {
            includeGroupByRegex("com\\.bergerkiller.*")
            includeGroup("me.m56738")
        }
    }
    maven("https://maven.enginehub.org/repo/") {
        name = "EngineHub"
        content {
            includeGroupByRegex("com\\.sk89q.*")
            includeGroupByRegex("org\\.enginehub.*")
        }
    }
}

/*
 * The platform source set directory holds everything that takes the place of a Bukkit server:
 *  - org.bukkit.**              Bukkit-compatible API, limited to what TrainCarts and BKCommonLib use
 *  - org.bukkit.craftbukkit.**  Implementation of that API on top of the Minecraft server
 *  - com.bergerkiller.bukkit.tc.fabric.**  Mod entrypoint, event bridge and mixins
 *  - com.bergerkiller.bukkit.common.**     Replacements for BKCommonLib classes that only work on Bukkit
 */
val platformDir = layout.projectDirectory.dir("src/platform/java")
sourceSets.main {
    java.srcDir(platformDir)
    resources.srcDir("src/platform/resources")
}

// Libraries of TeamBergerhealer that are merged into the mod jar. They are not (Fabric) mods by themselves.
val mergedLibraries: Configuration = configurations.create("mergedLibraries") {
    isTransitive = false
}

dependencies {
    minecraft(libs.minecraft)
    implementation(libs.fabric.loader)
    implementation(libs.fabric.api)

    mergedLibraries(libs.bkcommonlib)
    mergedLibraries(libs.mountiplex)
    mergedLibraries(libs.regionchangetracker)
    mergedLibraries(libs.regionflagtracker.api)
    mergedLibraries(libs.colorconversionhelper)
    mergedLibraries(libs.softdependency)
    mergedLibraries(libs.smoothcoasters.api)

    // Third-party libraries, shipped as nested jars so that they can be shared with other mods
    listOf(
        libs.objenesis, libs.javassist, libs.snakeyaml, libs.geantyref,
        libs.cloud.core, libs.cloud.services, libs.cloud.annotations, libs.cloud.brigadier, libs.cloud.minecraft.extras,
        libs.adventure.api, libs.adventure.key, libs.adventure.text.serializer.legacy, libs.adventure.text.serializer.gson,
        libs.adventure.text.serializer.json, libs.adventure.text.serializer.plain, libs.adventure.text.minimessage,
        libs.adventure.option, libs.examination.api, libs.examination.string
    ).forEach {
        implementation(it)
        include(it)
    }

    // Optional integration with the WorldEdit mod
    compileOnly(libs.worldedit.core) { isTransitive = false }

    testImplementation(libs.junit)
    testImplementation(libs.fabric.loader.junit)
    testRuntimeOnly(libs.junit.vintage)
    testRuntimeOnly(libs.junit.platform.launcher)
}

// Produces the merged libraries jar, leaving out the classes for which the platform directory has a replacement
val mergeLibraries = tasks.register<Jar>("mergeLibraries") {
    archiveFileName.set("traincarts-libraries.jar")
    destinationDirectory.set(layout.buildDirectory.dir("libraries"))
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    val platformFiles = fileTree(platformDir) { include("com/bergerkiller/bukkit/common/**/*.java") }
    val platformResources = fileTree("src/platform/resources") { include("com/**") }
    inputs.files(platformFiles, platformResources)
    val replaced = provider {
        val root = platformDir.asFile
        platformFiles.files.map { it.relativeTo(root).invariantSeparatorsPath.removeSuffix(".java") }.toSet()
    }
    val replacedResources = provider {
        val root = file("src/platform/resources")
        platformResources.files.map { it.relativeTo(root).invariantSeparatorsPath }.toSet()
    }

    from({ mergedLibraries.map { zipTree(it) } })
    val unused = listOf(
        "META-INF/**", "plugin.yml", "paper-plugin.yml",
        // Creates a CraftBukkit server for unit tests
        "com/bergerkiller/bukkit/common/server/test/*_1_*", "com/bergerkiller/bukkit/common/server/test/*_26_*",
        "com/bergerkiller/bukkit/common/server/test/BackgroundWorkerDefuser*"
    )
    inputs.property("unused", unused)
    exclude(unused)
    exclude {
        val path = it.relativePath.pathString
        (path.endsWith(".class") && path.removeSuffix(".class").substringBefore('$') in replaced.get())
            || path in replacedResources.get()
    }
}

dependencies {
    implementation(files(mergeLibraries))
}

java {
    withSourcesJar()
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

loom {
    accessWidenerPath.set(file("src/platform/resources/traincarts.classtweaker"))
    mods {
        create("traincarts") {
            sourceSet(sourceSets.main.get())
        }
    }
}

// Tests that run on an actual (GameTest) server, in src/gametest. Run using the runGameTest task.
fabricApi {
    configureTests {
        createSourceSet = true
        modId = "traincarts-gametest"
        enableGameTests = true
        enableClientGameTests = false
    }
}

// Runs the same tests using the jar that is released, on a regular Fabric server
val gametestJar = tasks.register<Jar>("gametestJar") {
    archiveClassifier.set("gametest")
    destinationDirectory.set(layout.buildDirectory.dir("gametest"))
    from(sourceSets.named("gametest").map { it.output })
}
val productionTestMods: Configuration = configurations.create("productionTestMods") {
    isTransitive = false
}
dependencies {
    productionTestMods(libs.fabric.api)
    productionTestMods(fabricApi.module("fabric-gametest-api-v1", libs.versions.fabric.api.get()))
}
tasks.register<net.fabricmc.loom.task.prod.ServerProductionRunTask>("productionGameTest") {
    mods.from(tasks.jar, gametestJar, productionTestMods)
    installerVersion.set(libs.versions.fabric.installer)
    runDir.set(layout.buildDirectory.dir("run/productionGameTest"))
    jvmArgs.add("-Dfabric-api.gametest")
    outputs.upToDateWhen { false }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(25)
        options.compilerArgs.addAll(listOf("-Xlint:none", "-Xmaxerrs", "2000"))
    }

    // Runs the tests with the Fabric class loader, so that the Minecraft classes have the changes of the mixins
    test {
        useJUnitPlatform()

        // JUnit 4 must be loaded by the same class loader as the engine that runs the tests
        val junit = sourceSets.test.get().runtimeClasspath.filter { it.name.startsWith("junit-4") || it.name.startsWith("hamcrest") }
        jvmArgumentProviders.add(CommandLineArgumentProvider { listOf("-Dfabric.side=server", "-Dfabric.systemLibraries=${junit.asPath}") })
    }

    processResources {
        val properties = mapOf(
            "version" to version,
            "build" to buildNumber
        )
        inputs.properties(properties)
        filesMatching(listOf("*.yml", "fabric.mod.json")) {
            expand(properties)
        }
    }

    jar {
        from({ zipTree(mergeLibraries.flatMap { it.archiveFile }) })
        from("LICENSE") { rename { "LICENSE_TrainCarts" } }
        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true
    }
}
