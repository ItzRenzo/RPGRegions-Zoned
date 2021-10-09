package net.islandearth.rpgregions.api.integrations.rpgregions.region;

import org.bukkit.Location;

public class CuboidRegion extends RPGRegionsRegion {

    public CuboidRegion(final String name) {
        super(name);
    }

    @Override
    public boolean isWithinBounds(Location location) {
        if (getPoints().size() < 2) return false;
        return location.toVector().isInAABB(getPoints().get(0).toVector(), getPoints().get(1).toVector());
    }
}
