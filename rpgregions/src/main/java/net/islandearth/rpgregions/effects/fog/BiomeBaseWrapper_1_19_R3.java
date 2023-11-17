package net.islandearth.rpgregions.effects.fog;

import net.minecraft.world.level.biome.BiomeBase;
import net.minecraft.world.level.biome.BiomeFog;
import net.minecraft.world.level.biome.BiomeSettingsGeneration;
import net.minecraft.world.level.biome.BiomeSettingsMobs;

public class BiomeBaseWrapper_1_19_R3 {

    private String fogColor, waterColor, waterFogColor, skyColor;
    private String grassColor, foliageColor;


    public BiomeBase build(String fogColor, String waterColor, String waterFogColor, String skyColor) {
        return build(fogColor,waterColor,waterFogColor,skyColor,null,null);
    }

    public BiomeBase build(String fogColor, String waterColor, String waterFogColor, String skyColor,String grassColor, String foliageColor) {
        this.fogColor = fogColor;
        this.waterColor = waterColor;
        this.waterFogColor = waterFogColor;
        this.skyColor = skyColor;
        this.grassColor = grassColor;
        this.foliageColor = foliageColor;
        return build();
    }

    public BiomeBase build() {
        BiomeFog.a biomeFogCodec = new BiomeFog.a()
                .a(Integer.parseInt(fogColor, 16)) //fog color
                .b(Integer.parseInt(waterColor, 16)) //water color
                .c(Integer.parseInt(waterFogColor, 16)) //water fog color
                .d(Integer.parseInt(skyColor, 16)); //skycolor
                //.e() //foliage color (leaves, fines and more)
                //.f() //grass blocks color
                //.a(BiomeParticle)
                //a(Music)

        if (foliageColor != null)
            biomeFogCodec.e(Integer.parseInt(foliageColor, 16));
        if (grassColor != null)
            biomeFogCodec.f(Integer.parseInt(grassColor, 16));

        return new BiomeBase.a()
                .a(BiomeBase.TemperatureModifier.a) //none
                .a(BiomeSettingsGeneration.a) //none
                .a(0F) //depth ocean or not // var3 ? -1.8F : -1.0F
                .b(0F) //scale Lower values produce flatter terrain
                .a(biomeFogCodec.a()) //biomefog
                .a(BiomeSettingsMobs.b)
                .a();
    }
}