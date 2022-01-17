plugins {
    id("com.github.johnrengelman.shadow")
    id("java")
}

repositories {
    maven { url = uri("https://repo.codemc.io/repository/nms/") }
    maven { url = uri("https://repo.dmulloy2.net/repository/public/") }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("com.github.seeseemelk:MockBukkit-v1.17:1.13.0")
    testImplementation("org.reflections:reflections:0.10.2")

    implementation("net.wesjd:anvilgui:1.5.3-SNAPSHOT") // anvilgui
    implementation("com.github.stefvanschie.inventoryframework:IF:0.10.4") // inventory framework
    implementation("net.islandearth:languagy:2.0.4-SNAPSHOT") // languagy
    implementation("co.aikar:acf-paper:0.5.0-SNAPSHOT") // commands
    implementation("co.aikar:idb-core:1.0.0-SNAPSHOT") // database
    implementation("org.bstats:bstats-bukkit:2.2.1") // plugin stats
    implementation("io.papermc:paperlib:1.0.4") // paperlib - async teleport on Paper

    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.4-SNAPSHOT") {
        exclude("com.destroystokyo.paper")
        exclude("org.spigotmc")
    }
    compileOnly("com.sk89q.worldedit:worldedit-bukkit:7.2.0-SNAPSHOT") {
        exclude("com.google")
        exclude("org.bukkit")
        exclude("org.spigotmc")
    }
    //compileOnly 'com.zaxxer:HikariCP:2.4.1' // IMPLEMENTED VIA LIBRARIES - database
    compileOnly("org.spigotmc:spigot:1.17.1-R0.1-SNAPSHOT") // spigot
    compileOnly("me.clip:placeholderapi:2.10.4") // PAPI
    compileOnly("com.github.MilkBowl:VaultAPI:1.7") { // vault
        exclude("org.bukkit")
    }
    compileOnly(":AlonsoLevels_v2.0-BETA") // alonsolevels
    compileOnly(":Quests-4.0.1") // quests
    compileOnly("com.github.shynixn.headdatabase:hdb-api:1.0") // head database
    compileOnly("com.github.plan-player-analytics:Plan:5.3.1284") // plan
    compileOnly("io.lumine.xikage:MythicMobs:4.9.1") {
        exclude("org.apache.commons")
    }
    compileOnly(":Dynmap-3.1-spigot") // Dynmap
    compileOnly("org.jetbrains:annotations:22.0.0")
    compileOnly("com.comphenix.protocol:ProtocolLib:4.7.0")

    compileOnly(project(":api"))
}

configurations.all {
    exclude("commons-io")
    exclude("commons-codec")
}

tasks.javadoc {
    exclude("net/islandearth/rpgregions/translation/**")
    exclude("net/islandearth/rpgregions/listener/**")
    exclude("net/islandearth/rpgregions/gson/**")
    exclude("net/islandearth/rpgregions/commands/**")
    exclude("net/islandearth/rpgregions/utils/**")
}

