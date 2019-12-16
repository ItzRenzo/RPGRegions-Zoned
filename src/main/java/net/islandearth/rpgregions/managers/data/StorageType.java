package net.islandearth.rpgregions.managers.data;

import net.islandearth.rpgregions.managers.data.sql.SqlStorage;
import net.islandearth.rpgregions.managers.data.yml.YamlStorage;

import java.lang.reflect.InvocationTargetException;
import java.util.Optional;

public enum StorageType {
	FILE(YamlStorage.class),
	SQL(SqlStorage.class);

	private final Class<? extends StorageManager> clazz;

	StorageType(Class<? extends StorageManager> clazz) {
		this.clazz = clazz;
	}

	public Optional<StorageManager> get() {
		StorageManager generatedClazz = null;
		try {
			generatedClazz = clazz.getConstructor().newInstance();
		} catch (InstantiationException | InvocationTargetException | NoSuchMethodException | IllegalAccessException e) {
			e.printStackTrace();
		}

		return Optional.ofNullable(generatedClazz);
	}
}
