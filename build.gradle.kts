import xyz.jpenilla.resourcefactory.paper.PaperPluginYaml.Load

plugins {
    alias(libs.plugins.paperweight.userdev)
    alias(libs.plugins.resource.factory)
    alias(libs.plugins.run.paper)
}

group = "com.uravgcode"
version = "0.8.2"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

repositories {
    maven(uri("https://repo.codemc.io/repository/maven-releases/"))
}

dependencies {
    paperweight.paperDevBundle(libs.versions.paper.api)
    compileOnly(libs.packetevents)
    compileOnly(libs.miniplaceholders)
}

paperPluginYaml {
    main = "com.uravgcode.modernessentials.ModernEssentials"
    bootstrapper = "com.uravgcode.modernessentials.ModernEssentialsBootstrap"
    loader = "com.uravgcode.modernessentials.ModernEssentialsLoader"
    foliaSupported = true
    apiVersion = "26.1"

    name = rootProject.name
    description = "a modern essentials plugin"
    website = "https://uravgcode.com"
    authors.add("UrAvgCode")

    dependencies.server.register("MiniPlaceholders") {
        load = Load.BEFORE
        required = false
        joinClasspath = true
    }

    dependencies.server.register("ViaVersion") {
        load = Load.AFTER
        required = false
        joinClasspath = false
    }
}

runPaper {
    folia.registerTask()
}

val templateProperties = mapOf(
    "name" to rootProject.name,
    "version" to project.version,
)

val generateTemplates = tasks.register<Copy>("generateTemplates") {
    inputs.properties(templateProperties)
    from(layout.projectDirectory.dir("src/main/templates"))
    into(layout.buildDirectory.dir("generated/sources/templates"))
    expand(templateProperties)
}

sourceSets {
    main {
        java.srcDir(generateTemplates)
    }
}

tasks {
    processResources {
        filteringCharset = "UTF-8"
        filesMatching("config.yml") {
            expand(templateProperties)
        }
    }

    runServer {
        minecraftVersion("26.4")
        jvmArgs("-Dcom.mojang.eula.agree=true")
    }
}
