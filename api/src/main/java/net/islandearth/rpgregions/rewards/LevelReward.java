package net.islandearth.rpgregions.rewards;

public abstract class LevelReward extends DiscoveryReward {

    private final int level;

    public LevelReward(int level) {
        super();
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
