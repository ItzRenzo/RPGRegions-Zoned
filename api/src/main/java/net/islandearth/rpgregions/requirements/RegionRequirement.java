package net.islandearth.rpgregions.requirements;

import org.bukkit.entity.Player;

public abstract class RegionRequirement {

    private final PreventType preventType;

    public RegionRequirement() {
        super();
        this.preventType = PreventType.TELEPORT;
    }

    public RegionRequirement(PreventType preventType) {
        this.preventType = preventType;
    }

    /**
     * Checks whether this player meets the requirements to enter.
     * @param player player to check
     * @return true if requirements are met by this player
     */
    public abstract boolean meetsRequirements(Player player);

    public PreventType getPreventType() {
        return preventType;
    }

    /**
     * User friendly name of this reward.
     * @return name of reward
     */
    public abstract String getName();

    public abstract String getText(Player player);
}
