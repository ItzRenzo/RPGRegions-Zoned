package net.islandearth.rpgregions.api.integrations.rpgregions.region;

import org.bukkit.Location;

public class CuboidRegion extends RPGRegionsRegion {

    public CuboidRegion(final String name) {
        super(name);
    }

    @Override
    public boolean isWithinBounds(Location location) {
        if (getPoints().size() < 2) return false;
        Location min = getPoints().get(0);
        Location max = getPoints().get(1);
        if (min.getY() > max.getY()) { // todo improve this
            max = getPoints().get(0);
            min = getPoints().get(1);
            removePoint(max);
            removePoint(min);
            addPoint(min);
            addPoint(max);
        }
        return location.toVector().isInAABB(getPoints().get(0).toVector(), getPoints().get(1).toVector());
    }
}
