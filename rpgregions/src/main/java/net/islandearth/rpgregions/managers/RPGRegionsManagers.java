package net.islandearth.rpgregions.managers;

import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.api.integrations.IntegrationManager;
import net.islandearth.rpgregions.api.integrations.IntegrationType;
import net.islandearth.rpgregions.api.integrations.hooks.PlaceholderRegionHook;
import net.islandearth.rpgregions.command.IconCommand;
import net.islandearth.rpgregions.effects.PotionRegionEffect;
import net.islandearth.rpgregions.effects.RegionEffect;
import net.islandearth.rpgregions.managers.data.RPGRegionsCache;
import net.islandearth.rpgregions.managers.data.StorageManager;
import net.islandearth.rpgregions.managers.data.StorageType;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import net.islandearth.rpgregions.managers.regeneration.RegenerationManager;
import net.islandearth.rpgregions.regenerate.Regenerate;
import net.islandearth.rpgregions.regenerate.entity.RegeneratingEntity;
import net.islandearth.rpgregions.requirements.PlaceholderRequirement;
import net.islandearth.rpgregions.rewards.ConsoleCommandReward;
import net.islandearth.rpgregions.rewards.DiscoveryReward;
import net.islandearth.rpgregions.rewards.ExperienceReward;
import net.islandearth.rpgregions.rewards.ItemReward;
import net.islandearth.rpgregions.rewards.MessageReward;
import net.islandearth.rpgregions.rewards.PlayerCommandReward;
import net.islandearth.rpgregions.utils.ItemStackBuilder;
import net.islandearth.rpgregions.utils.XMaterial;
import net.islandearth.rpgregions.utils.XSound;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class RPGRegionsManagers {

    private StorageManager storageManager;
    private IntegrationManager integrationManager;
    private RPGRegionsCache regionsCache;
    private RegenerationManager regenerationManager;

    public RPGRegionsManagers(RPGRegions plugin) {
        StorageType.valueOf(plugin.getConfig().getString("settings.storage.mode").toUpperCase())
                .get()
                .ifPresent(storageManager1 -> storageManager = storageManager1);
        if (storageManager == null) throw new IllegalStateException("Could not find StorageManager!");

        try {
            IntegrationType.valueOf(plugin.getConfig().getString("settings.integration.name").toUpperCase())
                    .get()
                    .ifPresent(integrationManager1 -> integrationManager = integrationManager1);
        } catch (ClassNotFoundException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not find IntegrationManager!", e);
        }

        this.regionsCache = new RPGRegionsCache(plugin);

        File folder = new File(plugin.getDataFolder() + "/regions/");
        if (!folder.exists()) folder.mkdirs();

        // Generate an example config
        List<DiscoveryReward> rewards = new ArrayList<>();
        rewards.add(new ExperienceReward(10));
        rewards.add(new ItemReward(new ItemStack(XMaterial.IRON_BARS.parseMaterial())));
        rewards.add(new PlayerCommandReward("say I discovered a region!"));
        rewards.add(new ConsoleCommandReward("say Server sees you discovered a region!"));
        rewards.add(new MessageReward(Collections.singletonList("&aExample message as a reward")));
        List<RegionEffect> effects = new ArrayList<>();
        if (!plugin.isLegacyServer()) effects.add(new PotionRegionEffect(
                new PotionEffect(PotionEffectType.GLOWING, 100, 1, true, true, true),
                true,
                Collections.singletonList(new ItemStackBuilder(Material.IRON_CHESTPLATE).build())));
        else effects.add(new PotionRegionEffect(
                new PotionEffect(PotionEffectType.GLOWING, 100, 1, true, true),
                true,
                Collections.singletonList(new ItemStackBuilder(Material.IRON_CHESTPLATE).build())));

        ConfiguredRegion configuredRegion = new ConfiguredRegion(null, "exampleconfig", "ExampleConfig", rewards, effects,
                XSound.AMBIENT_UNDERWATER_EXIT.parseSound(),
                XMaterial.WOODEN_AXE);
        configuredRegion.setRegenerate(new Regenerate(50000,
                false,
                Collections.singletonList(
                        new RegeneratingEntity(EntityType.SHULKER, Arrays.asList(
                                Material.PURPUR_BLOCK,
                                Material.PURPUR_PILLAR), 5, 30))));
        configuredRegion.getIconCommand().add(new IconCommand("say", IconCommand.CommandClickType.DISCOVERED, 0));
        try {
            configuredRegion.save(plugin);
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            Files.walk(Paths.get(folder.getPath()))
                    .filter(Files::isRegularFile)
                    .collect(Collectors.toList())
                    .forEach(path -> {
                        File file = path.toFile();
                        if (regionsCache.getConfiguredRegions().containsKey(file.getName().replace(".json", ""))) {
                            plugin.getLogger().severe("Duplicate region files have been found for " + file.getName() + ". " +
                                    "In order to protect your data, the plugin will NOT load the duplicate region config.");
                            return;
                        }
                        // Exclude non-json files
                        if (file.getName().endsWith(".json")) {
                            try {
                                Reader reader = new FileReader(file);
                                ConfiguredRegion region = plugin.getGson().fromJson(reader, ConfiguredRegion.class);
                                if (!region.getId().equals("exampleconfig")) regionsCache.addConfiguredRegion(region);
                                if (region.getRequirements() != null) {
                                    region.getRequirements().forEach(regionRequirement -> {
                                        if (regionRequirement instanceof PlaceholderRequirement) {
                                            if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") == null) {
                                                plugin.getLogger().severe("Region " + region.getId() + " has PlaceholderRequirement but PlaceholderAPI is not installed. It will not be loaded.");
                                                regionsCache.removeConfiguredRegion(region.getId());
                                            }
                                        }
                                        plugin.getLogger().warning("Warning: Region " + region.getId() + " uses requirements. These are highly experimental and there may be bypasses.");
                                    });
                                }
                                reader.close();
                            } catch (Exception e) {
                                plugin.getLogger().severe("Error loading region config " + file.getName() + ":");
                                e.printStackTrace();
                            }
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }

        this.regenerationManager = new RegenerationManager(plugin);

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PlaceholderRegionHook(plugin).register();
        }

        if (Bukkit.getPluginManager().getPlugin("Plan") != null) {
            new PlanRegistryManager(plugin);
        }
    }

    public StorageManager getStorageManager() {
        return storageManager;
    }

    public IntegrationManager getIntegrationManager() {
        return integrationManager;
    }

    public RPGRegionsCache getRegionsCache() {
        return regionsCache;
    }

    public RegenerationManager getRegenerationManager() {
        return regenerationManager;
    }
}
