package net.islandearth.rpgregions.regenerate;

import net.islandearth.rpgregions.regenerate.entity.RegeneratingEntity;

import java.util.List;

public class Regenerate {

    private final int regenerateInterval;
    private final boolean loadChunks;
    private final List<RegeneratingEntity> regeneratingEntities;

    public Regenerate(int regenerateInterval, boolean loadChunks, List<RegeneratingEntity> regeneratingEntities) {
        this.regenerateInterval = regenerateInterval;
        this.loadChunks = loadChunks;
        this.regeneratingEntities = regeneratingEntities;
    }

    public int getRegenerateInterval() {
        return regenerateInterval;
    }

    public boolean isLoadChunks() {
        return loadChunks;
    }

    public List<RegeneratingEntity> getRegeneratingEntities() {
        return regeneratingEntities;
    }
}
