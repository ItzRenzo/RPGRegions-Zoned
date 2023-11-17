package net.islandearth.rpgregions.effects.fog;

import com.mojang.serialization.Lifecycle;
import net.islandearth.rpgregions.api.IRPGRegionsAPI;
import net.islandearth.rpgregions.effects.RegionEffect;
import net.islandearth.rpgregions.gui.GuiEditable;
import net.minecraft.core.Holder;
import net.minecraft.core.IRegistryWritable;
import net.minecraft.core.RegistryMaterials;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.MinecraftKey;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.WorldServer;
import net.minecraft.world.level.biome.BiomeBase;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.IChunkAccess;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_19_R3.CraftWorld;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.UUID;

public class FogEffect extends RegionEffect {

    @GuiEditable("Sky Colour") private final String skyColour;
    @GuiEditable("Water Colour") private final String waterColour;
    @GuiEditable("Water Fog Colour") private final String waterFogColour;
    @GuiEditable("Fog Colour") private final String fogColour;
    @GuiEditable("Grass Colour") private final String grassColour;
    @GuiEditable("Foilage Colour") private final String foilageColour;

    private transient Holder<BiomeBase> biomeBase;
    private transient List<UUID> affectedPlayers;

    public Holder<BiomeBase> getBiomeBase() {
        return biomeBase;
    }

    public FogEffect(IRPGRegionsAPI api) {
        super(api);
        this.skyColour = "FF0000";
        this.waterColour = "FF0000";
        this.waterFogColour = "FF0000";
        this.fogColour = "FF0000";
        this.grassColour = "FF0000";
        this.foilageColour = "FF0000";
        try {
            generateBiomes();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    public void generateBiomes() throws ReflectiveOperationException {
        ResourceKey<BiomeBase> key = ResourceKey.a(Registries.an, new MinecraftKey(UUID.randomUUID().toString()));
        BiomeBase biomeBase = new BiomeBaseWrapper_1_19_R3()
                .build(fogColour,
                        waterColour,
                        waterFogColour,
                        skyColour,
                        grassColour.equals("-1") ? null : grassColour,
                        foilageColour.equals("-1") ? null : foilageColour);

        //Inject into the biome registry
        //al is BIOMES
        //aW is registryAccess
        //d is registryOrThrow
        IRegistryWritable<BiomeBase> registrywritable = (IRegistryWritable<BiomeBase>) MinecraftServer.getServer().aX().d(Registries.an);

        //Unfreeze Biome Registry
        Field frozen = RegistryMaterials.class.getDeclaredField("l");
        frozen.setAccessible(true);
        frozen.set(registrywritable, false);

        //Inject unregisteredIntrusiveHolders with a new map to allow intrusive holders
        //m is unregisteredIntrusiveHolders
        Field unregisteredIntrusiveHolders = RegistryMaterials.class.getDeclaredField("m");
        unregisteredIntrusiveHolders.setAccessible(true);
        unregisteredIntrusiveHolders.set(registrywritable, new IdentityHashMap<>());

        //biome is the BiomeBase that you're registering
        //f is createIntrusiveHolder
        registrywritable.f(biomeBase);
        //a is RegistryMaterials.register
        this.biomeBase = registrywritable.a(key, biomeBase, Lifecycle.stable());

        //Make unregisteredIntrusiveHolders null again to remove potential for undefined behaviour
        unregisteredIntrusiveHolders.set(registrywritable, null);

        //Refreeze biome registry
        frozen.set(registrywritable, true);
    }

    @Override
    public void effect(Player player) {
        if (this.affectedPlayers == null) this.affectedPlayers = new ArrayList<>();

        if (!affectedPlayers.contains(player.getUniqueId())) {
            affectedPlayers.add(player.getUniqueId());

            WorldServer level = ((CraftWorld) player.getWorld()).getHandle();
            (level.k()).a.a(getChunkAround(player.getLocation().getChunk(), Bukkit.getViewDistance()));
        }
    }

    @Override
    public void uneffect(Player player) {
        if (this.affectedPlayers == null) this.affectedPlayers = new ArrayList<>();

        if (affectedPlayers.contains(player.getUniqueId())) {
//            System.out.println("unaffect the player");
            affectedPlayers.remove(player.getUniqueId());

            WorldServer level = ((CraftWorld) player.getWorld()).getHandle();
            (level.k()).a.a(getChunkAround(player.getLocation().getChunk(), Bukkit.getViewDistance()));
        }
    }

    public List<UUID> getAffectedPlayers() {
        return affectedPlayers;
    }

    @Override
    public String getName() {
        return "Fog";
    }

    private List<IChunkAccess> getChunkAround(Chunk origin, int radius) {
        World world = origin.getWorld();

        int length = (radius * 2) + 1;
        List<IChunkAccess> chunks = new ArrayList<>(length * length);

        int cX = origin.getX();
        int cZ = origin.getZ();

        WorldServer level = ((CraftWorld) world).getHandle();

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                IChunkAccess access = level.a(cX + x, cZ + z, ChunkStatus.o, false);
                if (access == null) {
                    continue;
                }

                chunks.add(access);
            }
        }
        return chunks;
    }
}
