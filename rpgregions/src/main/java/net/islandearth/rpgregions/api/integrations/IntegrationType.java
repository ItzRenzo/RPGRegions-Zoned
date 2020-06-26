package net.islandearth.rpgregions.api.integrations;

import net.islandearth.rpgregions.RPGRegions;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Optional;

public enum IntegrationType {
	WORLDGUARD_LEGACY("worldguard.WorldGuardLegacyIntegration"),
	WORLDGUARD("worldguard.WorldGuardIntegration"),
	RESIDENCE("residence.ResidenceIntegration"),
	GRIEFPREVENTION("griefprevention.GriefPreventionIntegration");

	private final String path;

	IntegrationType(String path) {
		this.path = path;
	}

	public Optional<IntegrationManager> get() throws ClassNotFoundException {
		RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
		if (plugin.getManagers() != null && plugin.getManagers().getIntegrationManager() != null) throw new UnsupportedOperationException("IntegrationManager already loaded");
		plugin.getLogger().info("Loading IntegrationManager implementation...");
		if (Bukkit.getPluginManager().getPlugin(path.split(".")[0]) == null) {
			plugin.getLogger().severe("Unable to load IntegrationManager. The rquested plugin is not enabled.");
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
