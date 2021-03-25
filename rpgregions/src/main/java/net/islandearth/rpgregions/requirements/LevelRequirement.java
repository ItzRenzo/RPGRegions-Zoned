package net.islandearth.rpgregions.requirements;

import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import net.islandearth.rpgregions.gui.GuiEditable;
import org.bukkit.entity.Player;

public class LevelRequirement extends RegionRequirement {

    @GuiEditable("Level")
    private final int level;

    public LevelRequirement(IRPGRegionsAPI api) {
        this(api, 1);
    }

    public LevelRequirement(IRPGRegionsAPI api, int level) {
        super(api);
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
