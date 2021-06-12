package net.islandearth.rpgregions.api.integrations.rpgregions;

import net.islandearth.rpgregions.api.integrations.IntegrationManager;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.player.PlayerMoveEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class RPGRegionsIntegration implements IntegrationManager {

    @Override
    public boolean isInRegion(Location location) {
        return false;
    }

    @Override
    public void handleMove(PlayerMoveEvent pme) {

    }

    @Override
    public Optional<ConfiguredRegion> getPrioritisedRegion(Location location) {
        return null;
    }

    @Override
    public boolean exists(World location, String region) {
        return false;
    }

    @Override
    public Set<String> getAllRegionNames(World world) {
        return null;
    }

    @Override
    public @NotNull List<Location> getBoundingBoxPoints(Location regionLocation, @Nullable String regionId) {
        return new ArrayList<>(); // TODO
    }
}
