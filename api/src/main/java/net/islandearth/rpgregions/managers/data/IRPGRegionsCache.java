package net.islandearth.rpgregions.managers.data;

import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public interface IRPGRegionsCache {

    Optional<ConfiguredRegion> getConfiguredRegion(String id);

    void addConfiguredRegion(ConfiguredRegion region);

    void removeConfiguredRegion(String id);

    /**
     * @deprecated Subject to removal, as direct access should not be used.
     * @return {@link Map} of region names and the {@link ConfiguredRegion} pair.
     */
    @Deprecated
    Map<String, ConfiguredRegion> getConfiguredRegions();

    CompletableFuture<Boolean> saveAll(boolean async);
}
