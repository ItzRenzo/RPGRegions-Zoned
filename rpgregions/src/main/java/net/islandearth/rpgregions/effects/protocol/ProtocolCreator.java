package net.islandearth.rpgregions.effects.protocol;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.effects.RegionEffect;
import net.islandearth.rpgregions.effects.fog.FogEffect;
import net.islandearth.rpgregions.managers.RPGRegionsManagers;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import net.minecraft.core.Holder;
import net.minecraft.core.IRegistryWritable;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundChunksBiomesPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.WorldServer;
import net.minecraft.world.level.ChunkCoordIntPair;
import net.minecraft.world.level.biome.BiomeBase;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.Chunk;
import net.minecraft.world.level.chunk.ChunkSection;
import net.minecraft.world.level.chunk.DataPaletteBlock;
import net.minecraft.world.level.material.FluidType;
import net.minecraft.world.ticks.LevelChunkTicks;
import org.bukkit.craftbukkit.v1_19_R3.CraftWorld;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class ProtocolCreator {

    public ProtocolCreator(final RPGRegions plugin, final RPGRegionsManagers managers) {
        ProtocolManager manager = ProtocolLibrary.getProtocolManager();
//        manager.addPacketListener(new PacketAdapter(plugin, ListenerPriority.NORMAL, PacketType.Play.Server.MAP_CHUNK) {
//            @Override
//            public void onPacketSending(PacketEvent event) {
//                Player player = event.getPlayer();
//                PacketContainer packet = event.getPacket();
//                for (ConfiguredRegion region : managers.getRegionsCache().getConfiguredRegions().values()) {
//                    if (region.getEffects() == null) continue;
//                    for (RegionEffect effect : region.getEffects()) {
//                        if (effect instanceof FogEffect fogEffect) {
//                            event.setPacket(fogEffect.onSendChunk(packet, player));
//                        }
//                    }
//                }
//            }
//        });

        manager.addPacketListener(new PacketAdapter(plugin, ListenerPriority.NORMAL, PacketType.Play.Server.CHUNKS_BIOMES) {
            @Override
            public void onPacketSending(PacketEvent event) {
                Player player = event.getPlayer();
                PacketContainer packet = event.getPacket();
                WorldServer level = ((CraftWorld) player.getWorld()).getHandle();
                for (ConfiguredRegion region : managers.getRegionsCache().getConfiguredRegions().values()) {
                    if (region.getEffects() == null) continue;
                    for (RegionEffect effect : region.getEffects()) {
                        if (!(effect instanceof FogEffect fogEffect)) continue;
                        if (!fogEffect.getAffectedPlayers().contains(player.getUniqueId())) continue;

                        final ClientboundChunksBiomesPacket handle = (ClientboundChunksBiomesPacket) packet.getHandle();
                        List<ClientboundChunksBiomesPacket.a> chunks = new ArrayList<>();
                        for (ClientboundChunksBiomesPacket.a a : handle.a()) {
                            final ChunkCoordIntPair coordIntPair = a.b();
                            final Chunk loadedChunk = level.getChunkIfLoaded(coordIntPair.e, coordIntPair.f);
                            chunks.add(new ClientboundChunksBiomesPacket.a(remapChunk(loadedChunk, fogEffect.getBiomeBase())));
                        }

                        event.setPacket(new PacketContainer(PacketType.Play.Server.CHUNKS_BIOMES, new ClientboundChunksBiomesPacket(chunks)));
                        return;
                    }
                }
            }
        });
    }

    // https://github.com/aecsocket/alexandria/blob/91389b5fca49bac870289152c17b758a06ac7e24/paper/src/main/java/com/github/aecsocket/minecommons/paper/biome/BiomeInjector.java
    private Chunk remapChunk(Chunk chunk, Holder<BiomeBase> newBiome) {
        WorldServer level = chunk.q;
        ChunkCoordIntPair pos = chunk.f();

        ChunkSection[] origSections = chunk.d();
        ChunkSection[] sections = new ChunkSection[origSections.length];
        IRegistryWritable<BiomeBase> nmsBiomes = (IRegistryWritable<BiomeBase>) MinecraftServer.getServer().aX().d(Registries.an);
        for (int i = 0; i < origSections.length; i++) {
            var origSection = origSections[i];

            DataPaletteBlock<Holder<BiomeBase>> biomes = new DataPaletteBlock<>(nmsBiomes.t(), nmsBiomes.f(Biomes.a), DataPaletteBlock.d.e);
            for (int x = 0; x < 4; x++) {
                for (int y = 0; y < 4; y++) {
                    for (int z = 0; z < 4; z++) {
                        biomes.c(x, y, z, newBiome);
                    }
                }
            }
            sections[i] = new ChunkSection(origSection.g() >> 4,
                    origSection.i(),
                    biomes);
        }

        return new Chunk(level, pos,
                chunk.r(), (LevelChunkTicks<Block>) chunk.o(), (LevelChunkTicks<FluidType>) chunk.p(),
                chunk.u(), sections,
                null, chunk.t());
    }
}
