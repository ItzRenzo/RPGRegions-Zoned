package net.islandearth.rpgregions.translation;

import com.convallyria.languagy.api.language.Language;
import com.convallyria.languagy.api.language.key.LanguageKey;
import com.convallyria.languagy.api.language.key.TranslationKey;
import com.convallyria.languagy.api.language.translation.Translation;
import me.clip.placeholderapi.PlaceholderAPI;
import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import net.islandearth.rpgregions.api.RPGRegionsAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public enum Translations {
    NEXT_PAGE(TranslationKey.of("next_page")),
    NEXT_PAGE_LORE(TranslationKey.of("next_page_lore")),
    PREVIOUS_PAGE(TranslationKey.of("previous_page")),
    PREVIOUS_PAGE_LORE(TranslationKey.of("previous_page_lore")),
    REGIONS(TranslationKey.of("regions")),
    DISCOVERED_ON(TranslationKey.of("discovered_on")),
    DISCOVERED_TITLE(TranslationKey.of("discovered_title")),
    DISCOVERED_SUBTITLE(TranslationKey.of("discovered_subtitle")),
    ALREADY_DISCOVERED_TITLE(TranslationKey.of("already_discovered_title")),
    ALREADY_DISCOVERED_SUBTITLE(TranslationKey.of("already_discovered_subtitle")),
    TELEPORT(TranslationKey.of("teleport")),
    TELEPORT_COOLDOWN(TranslationKey.of("teleport_cooldown")),
    TELEPORT_COST(TranslationKey.of("teleport_cost")),
    TELEPORT_NO_MONEY(TranslationKey.of("teleport_no_money")),
    CANNOT_TELEPORT(TranslationKey.of("cannot_teleport")),
    UNKNOWN_REGION(TranslationKey.of("unknown_region")),
    EXIT(TranslationKey.of("exit")),
    EXIT_LORE(TranslationKey.of("exit_lore")),
    CANNOT_ENTER(TranslationKey.of("cannot_enter")),
    COOLDOWN(TranslationKey.of("cooldown")),
    REGION_ENTER_ACTIONBAR(TranslationKey.of("region_enter_actionbar")),
    DISCOVERING_AREA_PLACEHOLDER(TranslationKey.of("discovering_area_placeholder"));

    private final TranslationKey key;
    private final boolean isList;

    Translations(TranslationKey key) {
        this.key = key;
        this.isList = false;
    }

    public boolean isList() {
        return isList;
    }

    private String getPath() {
        return this.toString().toLowerCase();
    }

    public void send(Player player, Object... values) {
        final Translation translation = RPGRegionsAPI.getAPI().getTranslator().getTranslationFor(player, key);
        for (String translationString : translation.colour()) {
            player.sendMessage(this.setPapi(player, replaceVariables(translationString, values)));
        }
    }

    public List<String> get(Player player, Object... values) {
        final Translation translation = RPGRegionsAPI.getAPI().getTranslator().getTranslationFor(player, key);
        List<String> transformed = new ArrayList<>();
        for (String translationString : translation.colour()) {
            transformed.add(this.setPapi(player, replaceVariables(translationString, values)));
        }
        return transformed;
    }

    public static void generateLang(IRPGRegionsAPI plugin) {
        File lang = new File(plugin.getDataFolder() + "/lang/");
        lang.mkdirs();

        for (Language language : Language.values()) {
            final LanguageKey languageKey = language.getKey();
            try {
                plugin.saveResource("lang/" + languageKey.getCode() + ".yml", false);
                plugin.getLogger().info("Generated " + languageKey.getCode() + ".yml");
            } catch (IllegalArgumentException ignored) { }

            File file = new File(plugin.getDataFolder() + "/lang/" + languageKey.getCode() + ".yml");
            if (file.exists()) {
                FileConfiguration config = YamlConfiguration.loadConfiguration(file);
                for (Translations key : values()) {
                    if (config.get(key.toString().toLowerCase()) == null) {
                        plugin.getLogger().warning("No value in translation file for key "
                                + key + " was found. Please regenerate or edit your language files with new values!");
                    }
                }
            }
        }
    }

    @NotNull
    private String replaceVariables(String message, Object... values) {
        String modifiedMessage = message;
        for (int i = 0; i < 10; i++) {
            if (values.length > i) modifiedMessage = modifiedMessage.replaceAll("%" + i, String.valueOf(values[i]));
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
