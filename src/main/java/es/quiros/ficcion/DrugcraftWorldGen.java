package es.quiros.ficcion;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.PlacedFeature;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.registry.tag.BiomeTags;

public final class DrugcraftWorldGen {
    private DrugcraftWorldGen() { }

    private static RegistryKey<PlacedFeature> key(String id) {
        return RegistryKey.of(RegistryKeys.PLACED_FEATURE, new Identifier(FiccionMod.MOD_ID, id));
    }

    public static void register() {
        BiomeModifications.addFeature(BiomeSelectors.all(), GenerationStep.Feature.VEGETAL_DECORATION,
                key("flor_mistica_rara"));
        var jungle = BiomeSelectors.tag(BiomeTags.IS_JUNGLE);
        BiomeModifications.addFeature(jungle, GenerationStep.Feature.VEGETAL_DECORATION, key("limonero_jungla"));
        BiomeModifications.addFeature(jungle, GenerationStep.Feature.VEGETAL_DECORATION, key("platanero_jungla"));
        BiomeModifications.addFeature(jungle, GenerationStep.Feature.VEGETAL_DECORATION, key("fruta_dragon_jungla"));
    }
}
