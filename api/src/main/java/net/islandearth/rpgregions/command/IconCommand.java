package net.islandearth.rpgregions.command;

public class IconCommand {

    private final String command;
    private final CommandClickType clickType;

    public IconCommand(String command, CommandClickType clickType) {
        this.command = command;
        this.clickType = clickType;
    }

    public String getCommand() {
        return command;
    }

    public CommandClickType getClickType() {
        return clickType;
    }

    public enum CommandClickType {
        DISCOVERED,
        UNDISCOVERED
    }
}
