package net.islandearth.rpgregions.managers.data;

import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RPGRegionsCache implements IRPGRegionsCache {

    private final RPGRegions plugin;
    private final Map<String, ConfiguredRegion> configuredRegions = new ConcurrentHashMap<>();

    public RPGRegionsCache(RPGRegions plugin) {
        this.plugin = plugin;
    }

    @Nullable
    @Override
    public ConfiguredRegion getConfiguredRegion(String id) {
        return configuredRegions.get(id);
    }

    @Override
    public void addConfiguredRegion(ConfiguredRegion region) {
        configuredRegions.put(region.getId(), region);
    }

    @Override
    public void removeConfiguredRegion(String id) {
        configuredRegions.remove(id);
    }

    @Override
    public Map<String, ConfiguredRegion> getConfiguredRegions() {
        return configuredRegions;
    }
}
