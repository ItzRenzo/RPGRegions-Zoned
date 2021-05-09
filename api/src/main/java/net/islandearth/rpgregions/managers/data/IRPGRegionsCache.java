package net.islandearth.rpgregions.managers.data;

import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface IRPGRegionsCache {

    @Nullable
    ConfiguredRegion getConfiguredRegion(String id);

    void addConfiguredRegion(ConfiguredRegion region);

    void removeConfiguredRegion(String id);

    Map<String, ConfiguredRegion> getConfiguredRegions();

    CompletableFuture<Boolean> saveAll(boolean async);
}
