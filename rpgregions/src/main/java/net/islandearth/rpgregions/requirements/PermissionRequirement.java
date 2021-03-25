package net.islandearth.rpgregions.requirements;

import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import net.islandearth.rpgregions.gui.GuiEditable;
import org.bukkit.entity.Player;

public final class PermissionRequirement extends QuestRequirement {

    @GuiEditable("Permission")
    private String permission;

    public PermissionRequirement(IRPGRegionsAPI api) {
        super(api);
    }

    @Override
    public boolean meetsRequirements(Player player) {
        return player.hasPermission(permission);
    }

    @Override
    public String getName() {
        return "Permission";
    }
}
