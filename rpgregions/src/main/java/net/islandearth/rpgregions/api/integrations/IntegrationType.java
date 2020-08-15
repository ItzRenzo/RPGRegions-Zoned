package net.islandearth.rpgregions.api.integrations;

import net.islandearth.rpgregions.RPGRegions;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Optional;

public enum IntegrationType {
    WORLDGUARD_LEGACY("WorldGuard", "worldguard.WorldGuardLegacyIntegration"),
    WORLDGUARD("WorldGuard", "worldguard.WorldGuardIntegration"),
    RESIDENCE("Residence", "residence.ResidenceIntegration"),
    GRIEFPREVENTION("GriefPrevention", "griefprevention.GriefPreventionIntegration"),
    ULTRAREGIONS("UltraRegions", "ultraregions.UltraRegionsIntegration");

    private final String plugin;
    private final String path;

    IntegrationType(String plugin, String path) {
        this.plugin = plugin;
        this.path = path;
    }

    public Optional<IntegrationManager> get() throws ClassNotFoundException {
        RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
        if (plugin.getManagers() != null && plugin.getManagers().getIntegrationManager() != null) throw new UnsupportedOperationException("IntegrationManager already loaded");
        plugin.getLogger().info("Loading IntegrationManager implementation...");
        if (Bukkit.getPluginManager().getPlugin(this.plugin) == null) {
            plugin.getLogger().severe("Unable to load IntegrationManager. The requested plugin is not enabled.");
            Bukkit.getPluginManager().disablePlugin(plugin);
            return Optional.empty();
        }

        Class<? extends IntegrationManager> clazz = (Class<? extends IntegrationManager>) Class
                .forName("net.islandearth.rpgregions.api.integrations." + path);
        IntegrationManager generatedClazz = null;
        try {
            generatedClazz = clazz.getConstructor(RPGRegions.class).newInstance(JavaPlugin.getPlugin(RPGRegions.class));
            if (generatedClazz instanceof Listener) { // Register events if applicable
                Bukkit.getPluginManager().registerEvents((Listener) generatedClazz, plugin);
            }
            plugin.getLogger().info("Loaded IntegrationManager implementation " + clazz.getName() + ".");
        } catch (ReflectiveOperationException e) {
            plugin.getLogger().severe("Unable to load IntegrationManager (" + clazz.getName() + ")! Plugin will disable.");
            e.printStackTrace();
            Bukkit.getPluginManager().disablePlugin(plugin);
        }

        return Optional.ofNullable(generatedClazz);
    }
}
