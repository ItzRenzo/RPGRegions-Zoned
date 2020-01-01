package net.islandearth.rpgregions.api.integrations;

import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.api.integrations.worldguard.WorldGuardIntegration;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.InvocationTargetException;
import java.util.Optional;

public enum IntegrationType {
	WORLDGUARD(WorldGuardIntegration.class);

	private final Class<? extends IntegrationManager> clazz;

	IntegrationType(Class<? extends IntegrationManager> clazz) {
		this.clazz = clazz;
	}

	public Optional<IntegrationManager> get() {
		IntegrationManager generatedClazz = null;
		try {
			generatedClazz = clazz.getConstructor(RPGRegions.class).newInstance(JavaPlugin.getPlugin(RPGRegions.class));
		} catch (InstantiationException | InvocationTargetException | NoSuchMethodException | IllegalAccessException e) {
			e.printStackTrace();
		}

		return Optional.ofNullable(generatedClazz);
	}
}
