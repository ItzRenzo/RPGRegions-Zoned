package net.islandearth.rpgregions.requirements;

import org.bukkit.entity.Player;

public class LevelRequirement extends RegionRequirement {

    private final int level;

    public LevelRequirement(int level) {
        super();
        this.level = level;
    }

    @Override
    public boolean meetsRequirements(Player player) {
        return player.getLevel() >= level;
    }

    @Override
    public String getName() {
        return "Level";
    }

    @Override
    public String getText(Player player) {
        return "Level " + level;
    }

    public int getLevel() {
        return level;
    }
}
