package net.islandearth.rpgregions.api.integrations;

import net.islandearth.rpgregions.RPGRegions;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.InvocationTargetException;
import java.util.Optional;

public enum IntegrationType {
	WORLDGUARD_LEGACY("worldguard.WorldGuardLegacyIntegration"),
	WORLDGUARD("worldguard.WorldGuardIntegration");

	private final String path;

	IntegrationType(String path) {
		this.path = path;
	}

	public Optional<IntegrationManager> get() throws ClassNotFoundException {
		RPGRegions plugin = JavaPlugin.getPlugin(RPGRegions.class);
		plugin.getLogger().info("Loading IntegrationManager implementation...");
		Class<? extends IntegrationManager> clazz = (Class<? extends IntegrationManager>) Class
				.forName("net.islandearth.rpgregions.api.integrations." + path);
		IntegrationManager generatedClazz = null;
		try {
			generatedClazz = clazz.getConstructor(RPGRegions.class).newInstance(JavaPlugin.getPlugin(RPGRegions.class));
			plugin.getLogger().info("Loaded IntegrationManager implementation " + clazz.getName() + ".");
		} catch (InstantiationException | InvocationTargetException | NoSuchMethodException | IllegalAccessException e) {
			plugin.getLogger().severe("Unable to load StorageManager (" + clazz.getName() + ")! Plugin will disable.");
			e.printStackTrace();
			Bukkit.getPluginManager().disablePlugin(plugin);
		}

		return Optional.ofNullable(generatedClazz);
	}
}
