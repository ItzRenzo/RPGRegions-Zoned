package net.islandearth.rpgregions.requirements;

import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import net.islandearth.rpgregions.gui.GuiEditable;
import net.islandearth.rpgregions.gui.IGuiEditable;
import net.islandearth.rpgregions.gui.element.ICustomGuiFeedback;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

public abstract class RegionRequirement implements IGuiEditable, ICustomGuiFeedback {

    private final transient IRPGRegionsAPI api;
    @GuiEditable(value = "Prevent Type", type = GuiEditable.GuiEditableType.CHAT)
    private PreventType preventType;

    @GuiEditable(value = "Prevention Entry Message", type = GuiEditable.GuiEditableType.CHAT)
    private String preventMessage;

    public RegionRequirement(IRPGRegionsAPI api) {
        this(api, PreventType.TELEPORT);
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

    public abstract String getText(Player player);

    public String getPluginRequirement() {
        return null;
    }

    @Nullable
    public String getPreventMessage() {
        return preventMessage;
    }

    public void setPreventMessage(String preventMessage) {
        this.preventMessage = preventMessage;
    }

    @Override
    public boolean feedback(Player player, String input) {
        if (EnumUtils.isValidEnum(PreventType.class, input.toUpperCase())) {
            this.preventType = PreventType.valueOf(input.toUpperCase());
            return true;
        } else {
            player.sendMessage(ChatColor.RED + "That is not a valid prevent type.");
        }
        return false;
    }

    @Override
    public String info(String field) {
        if (field.equals("preventType")) {
            String preventTypes = StringUtils.join(PreventType.values(), ", ");
            return "Enter one of the following: " + preventTypes;
        }
        return "";
    }
}
