package net.islandearth.rpgregions.effects;

import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import net.islandearth.rpgregions.managers.registry.RPGRegionsRegistry;
import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Constructor;

public final class RegionEffectRegistry extends RPGRegionsRegistry<RegionEffect> {

    @Override
    public @Nullable RegionEffect getNew(Class<? extends RegionEffect> clazz, IRPGRegionsAPI plugin, Object... data) {
        try {
            Constructor<?> constructor = clazz.getConstructor(IRPGRegionsAPI.class);
            return (RegionEffect) constructor.newInstance(plugin);
        } catch (ReflectiveOperationException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public String getRegistryName() {
        return "effects";
    }

    @Override
    public Class<RegionEffect> getImplementation() {
        return RegionEffect.class;
    }

    @Override
    public Material getIcon() {
        return Material.POTION;
    }
}
