package net.islandearth.rpgregions.requirements;

import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import org.bukkit.entity.Player;

public abstract class RegionRequirement {

    private final IRPGRegionsAPI api;
    private final PreventType preventType;

    public RegionRequirement(IRPGRegionsAPI api) {
        this.api = api;
        this.preventType = PreventType.TELEPORT;
    }

    public RegionRequirement(IRPGRegionsAPI api, PreventType preventType) {
        this.api = api;
        this.preventType = preventType;
    }

    public IRPGRegionsAPI getApi() {
        return api;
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
