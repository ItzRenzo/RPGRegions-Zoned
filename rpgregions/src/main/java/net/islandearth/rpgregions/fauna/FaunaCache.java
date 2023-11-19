package net.islandearth.rpgregions.fauna;

import com.google.common.base.Enums;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.fauna.trigger.FaunaTrigger;
import net.islandearth.rpgregions.managers.data.fauna.IFaunaCache;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FaunaCache implements IFaunaCache {

    private final List<FaunaInstance<?>> fauna = new ArrayList<>();

    public FaunaCache(RPGRegions plugin) {
        plugin.saveResource("fauna/goat.yml", false);
        File faunaFolder = new File(plugin.getDataFolder() + File.separator + "fauna");
        for (File file : faunaFolder.listFiles()) {
            if (!file.getName().endsWith(".yml")) continue;
            final YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
            final String typeName = config.getString("type", "");
            final String identifier = config.getString("identifier", "");
            final String name = config.getString("name", "");

            List<FaunaTrigger> triggers = new ArrayList<>();
            final ConfigurationSection triggersSection = config.getConfigurationSection("triggers");
            for (String triggerId : triggersSection.getKeys(false)) {
                final ConfigurationSection triggerSection = triggersSection.getConfigurationSection(triggerId);
                if (triggerId.equals("nearby")) {
                    final double radius = triggerSection.getDouble("radius");
                    triggers.add(new NearbyFaunaTrigger(radius));
                    continue;
                }
            }

            final EntityType entityType = Enums.getIfPresent(EntityType.class, typeName).orNull();
            if (entityType != null) {
                this.addFauna(new VanillaMobFaunaInstance(identifier, name, entityType, triggers));
            }
        }
    }

    @Override
    public List<FaunaInstance<?>> getFauna() {
        return fauna;
    }

    @Override
    public void addFauna(FaunaInstance<?> instance) {
        fauna.add(instance);
    }
}
