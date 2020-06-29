package net.islandearth.rpgregions.regenerate.entity;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.util.List;

public class RegeneratingEntity {

    private final EntityType entityType;
    private final List<Material> validSpawnSurfaces;
    private final int maxPerChunk;
    private final int rarity;

    public RegeneratingEntity(EntityType entityType, List<Material> validSpawnSurfaces, int maxPerChunk, int rarity) {
        this.entityType = entityType;
        this.validSpawnSurfaces = validSpawnSurfaces;
        this.maxPerChunk = maxPerChunk;
        this.rarity = rarity;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public List<Material> getValidSpawnSurfaces() {
        return validSpawnSurfaces;
    }

    public int getMaxPerChunk() {
        return maxPerChunk;
    }

    public int getRarity() {
        return rarity;
    }
}
