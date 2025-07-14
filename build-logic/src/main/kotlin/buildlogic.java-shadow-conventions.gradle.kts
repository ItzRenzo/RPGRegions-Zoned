
plugins {
    // Apply the java Plugin to add support for Java.
    java
    id("com.gradleup.shadow")
}

tasks {
    build {
        dependsOn(shadowJar)
    }

    shadowJar {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveBaseName.set("rpgregions-2-${project.name}")
        archiveClassifier.set("")
//        relocate("net.kyori", "rpgregions-libs.adventure")
        relocate("com.google.gson", "rpgregions-libs.gson")
        relocate("org.incendo.cloud", "rpgregions-libs.commandframework")
        relocate("io.leangen.geantyref", "rpgregions-libs.typetoken")
        relocate("com.convallyria.languagy", "rpgregions-libs.languagy")
        relocate("io.papermc.lib", "rpgregions-libs.paperlib")
        relocate("redempt.crunch", "rpgregions-libs.crunch")
        relocate("co.aikar.idb", "rpgregions-libs.idb")
        relocate("com.github.stefvanschie.inventoryframework", "rpgregions-libs.inventoryframework")
        relocate("org.bstats", "rpgregions-libs.bstats")
        relocate("me.lucko.helper", "rpgregions-libs.helper")
        relocate("net.wesjd.anvilgui", "rpgregions-libs.anvilgui")
    }
}