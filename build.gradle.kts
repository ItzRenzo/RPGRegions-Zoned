plugins {
    id("com.github.johnrengelman.shadow") version("7.1.2")
    id("java")
}

java.sourceCompatibility = JavaVersion.VERSION_16
java.targetCompatibility = JavaVersion.VERSION_16

dependencies {
    testImplementation("junit:junit:4.13.2")
    implementation(project(":rpgregions", "shadow"))
    implementation(project(":modern", "shadow"))
}

allprojects {
    group = "net.islandearth.rpgregions"
    version = "1.4.5"

    //tasks.withType(JavaCompile).configureEach {
    // ensure that the encoding is set to UTF-8, no matter what the system default is
    // this fixes some edge cases with special characters not displaying correctly
    // see http://yodaconditions.net/blog/fix-for-java-file-encoding-problems-with-gradle.html
    // If Javadoc is generated, this must be specified in that task too.
    //it.options.encoding = "UTF-8"

    // Force warnings
    //options.compilerArgs << '-Xlint:all'
    //options.deprecation = true
    //}

    apply(plugin = "com.github.johnrengelman.shadow")
    apply(plugin = "java")

    repositories {
        mavenCentral()
        mavenLocal()

        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://repo.codemc.io/repository/maven-snapshots/")
        maven("https://jitpack.io")
        maven("https://repo.convallyria.com/releases")
        maven("https://repo.convallyria.com/snapshots")
        maven("https://papermc.io/repo/repository/maven-public/")
        maven("https://oss.sonatype.org/content/groups/public/")
        maven("https://repo.aikar.co/content/groups/aikar/")

        // worldguard
        maven("https://maven.enginehub.org/repo/")

        // PAPI
        maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")

        // MythicMobs
        maven("https://mvn.lumine.io/repository/maven-public/")

        // Dynmap
        maven("https://repo.mikeprimm.com")

        // GriefDefender
        maven("https://repo.glaremasters.me/repository/bloodshot")

        // Crunch
        maven("https://redempt.dev")

        flatDir { dir("../libraries") }
    }

    dependencies {
        implementation("com.convallyria.languagy:api:3.0.1")
        compileOnly("org.spigotmc:spigot-api:1.19.4-R0.1-SNAPSHOT")
    }

    tasks {
        test {
            useJUnitPlatform()

            testLogging {
                events("passed", "skipped", "failed")
            }
        }

        shadowJar {
            archiveClassifier.set("")

            relocate("com.convallyria.languagy", "net.islandearth.rpgregions.libs.languagy")
            relocate("io.papermc.lib", "net.islandearth.rpgregions.libs.paperlib")
            relocate("redempt.crunch", "net.islandearth.rpgregions.libs.crunch")
			relocate("co.aikar.commands", "net.islandearth.rpgregions.libs.acf")
			relocate("co.aikar.locales", "net.islandearth.rpgregions.libs.acf.locales")
			relocate("co.aikar.idb", "net.islandearth.rpgregions.libs.idb")
			relocate("com.github.stefvanschie.inventoryframework", "net.islandearth.rpgregions.libs.inventoryframework")
			relocate("org.bstats", "net.islandearth.rpgregions.libs.bstats")
			relocate("org.apache.commons.lang3", "net.islandearth.rpgregions.libs.lang3")
			relocate("me.lucko.helper", "net.islandearth.rpgregions.libs.helper")
			relocate("net.wesjd", "net.islandearth.rpgregions.libs.anvilgui")
        }

        build {
            dependsOn(shadowJar)
        }

        processResources {
            filesMatching("plugin.yml") {
                expand("version" to project.version)
            }
        }
    }
}