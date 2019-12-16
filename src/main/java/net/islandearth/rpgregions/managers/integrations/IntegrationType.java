package net.islandearth.rpgregions.managers.integrations;

import net.islandearth.rpgregions.managers.integrations.redprotect.RedProtectIntegration;
import net.islandearth.rpgregions.managers.integrations.worldguard.WorldGuardIntegration;

import java.lang.reflect.InvocationTargetException;
import java.util.Optional;

public enum IntegrationType {
	WORLDGUARD(WorldGuardIntegration.class),
	REDPROTECT(RedProtectIntegration.class);

	private final Class<? extends IntegrationManager> clazz;

	IntegrationType(Class<? extends IntegrationManager> clazz) {
		this.clazz = clazz;
	}

	public Optional<IntegrationManager> get() {
		IntegrationManager generatedClazz = null;
		try {
			generatedClazz = clazz.getConstructor().newInstance();
		} catch (InstantiationException | InvocationTargetException | NoSuchMethodException | IllegalAccessException e) {
			e.printStackTrace();
		}

		return Optional.ofNullable(generatedClazz);
	}
}
