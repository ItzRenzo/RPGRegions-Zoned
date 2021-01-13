package net.islandearth.rpgregions.utils;

import net.md_5.bungee.api.ChatColor;

public class StringUtils {

    private StringUtils() {}

    public static String colour(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
}
