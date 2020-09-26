package net.islandearth.rpgregions.translation;

import me.clip.placeholderapi.PlaceholderAPI;
import net.islandearth.languagy.api.language.Language;
import net.islandearth.rpgregions.RPGRegions;
import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public enum Translations {
    NEXT_PAGE("&aNext Page"),
    NEXT_PAGE_LORE("&fGo to the next page", true),
    PREVIOUS_PAGE("&cPrevious Page"),
    PREVIOUS_PAGE_LORE("&fGo to the previous page", true),
    REGIONS("Regions"),
    DISCOVERED_ON("&7Discovered on: %0"),
    DISCOVERED_TITLE("&d%0 discovered!", true),
    DISCOVERED_SUBTITLE("&fKeep exploring to discover more!", true),
    ALREADY_DISCOVERED_TITLE("&d%0 entered!", true),
    ALREADY_DISCOVERED_SUBTITLE("&fAlready discovered!", true),
    TELEPORT("&aClick to teleport"),
    CANNOT_TELEPORT("&cWe can't teleport you because that world doesn't exist!"),
    UNKNOWN_REGION("Unknown Realm"),
    EXIT("&cExit"),
    EXIT_LORE("&fExit the GUI", true),
    CANNOT_ENTER("&cYou require %0 to enter this area."),
    COOLDOWN("&cThat is currently on cooldown.");

    private final String defaultValue;
    private final boolean isList;

    Translations(String defaultValue) {
        this.defaultValue = defaultValue;
        this.isList = false;
    }

    Translations(String defaultValue, boolean isList) {
        this.defaultValue = defaultValue;
        this.isList = isList;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public boolean isList() {
        return isList;
    }

    private String getPath() {
        return this.toString().toLowerCase();
    }

    public void send(Player player) {
        String message = RPGRegions.getAPI().getTranslator().getTranslationFor(player, this.getPath());
        Component component = MiniMessage.markdown().parse(this.setPapi(player, message));
        BukkitAudiences.create(JavaPlugin.getPlugin(RPGRegions.class)).player(player).sendMessage(component);
    }

    public void send(Player player, String... values) {
        String message = RPGRegions.getAPI().getTranslator().getTranslationFor(player, this.getPath());
        message = this.setPapi(player, replaceVariables(message, values));
        Component component = MiniMessage.markdown().parse(message);
        BukkitAudiences.create(JavaPlugin.getPlugin(RPGRegions.class)).player(player).sendMessage(component);
    }

    public void sendList(Player player) {
        List<String> messages = RPGRegions.getAPI().getTranslator().getTranslationListFor(player, this.getPath());
        messages.forEach(message -> {
            Component component = MiniMessage.markdown().parse(this.setPapi(player, message));
            BukkitAudiences.create(JavaPlugin.getPlugin(RPGRegions.class)).player(player).sendMessage(component);
        });
    }

    public void sendList(Player player, String... values) {
        List<String> messages = RPGRegions.getAPI().getTranslator().getTranslationListFor(player, this.getPath());
        messages.forEach(message -> {
            message = this.setPapi(player, replaceVariables(message, values));
            Component component = MiniMessage.markdown().parse(message);
            BukkitAudiences.create(JavaPlugin.getPlugin(RPGRegions.class)).player(player).sendMessage(component);
        });
    }

    public String get(Player player) {
        return this.setPapi(player, RPGRegions.getAPI().getTranslator().getTranslationFor(player, this.getPath()));
    }

    public String get(Player player, String... values) {
        String message = RPGRegions.getAPI().getTranslator().getTranslationFor(player, this.getPath());
        message = replaceVariables(message, values);
        return this.setPapi(player, message);
    }

    public List<String> getList(Player player) {
        List<String> list = new ArrayList<>();
        RPGRegions.getAPI().getTranslator().getTranslationListFor(player, this.getPath()).forEach(text -> list.add(this.setPapi(player, text)));
        return list;
    }

    public List<String> getList(Player player, String... values) {
        List<String> messages = new ArrayList<>();
        RPGRegions.getAPI().getTranslator()
                .getTranslationListFor(player, this.getPath())
                .forEach(message -> messages.add(this.setPapi(player, replaceVariables(message, values))));
        return messages;
    }

    public static void generateLang(RPGRegions plugin) {
        File lang = new File(plugin.getDataFolder() + "/lang/");
        lang.mkdirs();

        for (Language language : Language.values()) {
            try {
                plugin.saveResource("lang/" + language.getCode() + ".yml", false);
                plugin.getLogger().info("Generated " + language.getCode() + ".yml");
            } catch (IllegalArgumentException ignored) { }

            File file = new File(plugin.getDataFolder() + "/lang/" + language.getCode() + ".yml");
            if (file.exists()) {
                FileConfiguration config = YamlConfiguration.loadConfiguration(file);
                for (Translations key : values()) {
                    if (config.get(key.toString().toLowerCase()) == null) {
                        plugin.getLogger().warning("No value in translation file for key "
                                + key.toString() + " was found. Regenerate language files?");
                    }
                }
            }
        }
    }

    @NotNull
    private String replaceVariables(String message, String... values) {
        String modifiedMessage = message;
        for (int i = 0; i < 10; i++) {
            if (values.length > i) modifiedMessage = modifiedMessage.replaceAll("%" + i, values[i]);
            else break;
        }

        return modifiedMessage;
    }

    @NotNull
    private String setPapi(Player player, String message) {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            return PlaceholderAPI.setPlaceholders(player, message);
        }

        return message;
    }
}
