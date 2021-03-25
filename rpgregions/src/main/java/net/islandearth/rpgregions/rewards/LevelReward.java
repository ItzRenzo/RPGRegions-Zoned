package net.islandearth.rpgregions.rewards;

import net.islandearth.rpgregions.api.IRPGRegionsAPI;

public abstract class LevelReward extends DiscoveryReward {

    private final int level;

    public LevelReward(IRPGRegionsAPI api) {
        super(api);
        this.level = 1;
    }

    public LevelReward(IRPGRegionsAPI api, int level) {
        super(api);
        this.level = level;
    }

    @Override
    public String getName() {
        return "Level";
    }

    public int getLevel() {
        return level;
    }
}
