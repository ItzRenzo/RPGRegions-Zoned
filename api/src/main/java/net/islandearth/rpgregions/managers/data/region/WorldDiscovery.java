package net.islandearth.rpgregions.managers.data.region;

public class WorldDiscovery implements Discovery {

    private final String date;
    private final String region;

    public WorldDiscovery(final String date, final String region) {
        this.date = date;
        this.region = region;
    }

    @Override
    public String getDate() {
        return date;
    }

    @Override
    public String getRegion() {
        return region;
    }
}
