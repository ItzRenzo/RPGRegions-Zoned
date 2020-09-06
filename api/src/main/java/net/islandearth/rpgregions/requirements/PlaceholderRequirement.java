package net.islandearth.rpgregions.requirements;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;

public class PlaceholderRequirement extends RegionRequirement {

    private final CompareType integerCompareType;
    private final String placeholder;
    private final String equal;
    
    public PlaceholderRequirement(String placeholder, String equal) {
        super();
        this.integerCompareType = CompareType.GREATER_THAN_OR_EQUAL_TO;
        this.placeholder = placeholder;
        this.equal = equal;
    }
    
    @Override
    public boolean meetsRequirements(Player player) {
        System.out.println("a");
        try {
            int number = Integer.parseInt(equal);
            int parsedNumber = Integer.parseInt(PlaceholderAPI.setPlaceholders(player, placeholder));
            System.out.println("INT");
            switch (integerCompareType) {
                case GREATER_THAN:
                    if (number > parsedNumber) {
                        return true;
                    }
                    break;
                case GREATER_THAN_OR_EQUAL_TO:
                    if (number >= parsedNumber) {
                        return true;
                    }
                    break;
                case EQUAL_TO:
                    if (number == parsedNumber) {
                        return true;
                    }
                    break;
                case LESS_THAN:
                    if (number < parsedNumber) {
                        return true;
                    }
                    break;
                case LESS_THAN_OR_EQUAL_TO:
                    if (number <= parsedNumber) {
                        return true;
                    }
                    break;
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return PlaceholderAPI.setPlaceholders(player, placeholder).equals(equal);
        }
        return false;
    }
    
    @Override
    public String getName() {
        return "Placeholder";
    }
    
    @Override
    public String getText(Player player) {
        return "placeholder " + placeholder;
    }
    
    public String getPlaceholder() {
        return placeholder;
    }
    
    public String getEqual() {
        return equal;
    }

    public enum CompareType {
        GREATER_THAN,
        EQUAL_TO,
        GREATER_THAN_OR_EQUAL_TO,
        LESS_THAN,
        LESS_THAN_OR_EQUAL_TO
    }
}
