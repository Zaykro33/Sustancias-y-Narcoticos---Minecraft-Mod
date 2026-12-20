package es.quiros.ficcion.block;

import es.quiros.ficcion.FiccionMod;
import es.quiros.ficcion.block.entity.MushroomPotBlockEntity;
import es.quiros.ficcion.block.entity.ProcessingTableBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class ModBlocks {
    public static final Block MUSHROOM_POT = register("maceta_mistica", new MushroomPotBlock(
            FabricBlockSettings.copyOf(Blocks.FLOWER_POT).mapColor(MapColor.TERRACOTTA_BROWN)
                    .strength(0.6f).nonOpaque().sounds(BlockSoundGroup.DECORATED_POT)));
    public static final ProcessingTableBlock CIGARETTE_TABLE = (ProcessingTableBlock) register(
            "mesa_de_cigarrillos", new ProcessingTableBlock(false,
                    FabricBlockSettings.create().mapColor(MapColor.BROWN).strength(2.0f)
                            .sounds(BlockSoundGroup.WOOD)));
    public static final ProcessingTableBlock MIXING_TABLE = (ProcessingTableBlock) register(
            "mesa_de_mezclas", new ProcessingTableBlock(true,
                    FabricBlockSettings.create().mapColor(MapColor.BROWN).strength(2.0f)
                            .sounds(BlockSoundGroup.WOOD)));

    private ModBlocks() { }

    private static Block register(String name, Block block) {
        return Registry.register(Registries.BLOCK, new Identifier(FiccionMod.MOD_ID, name), block);
    }

    public static void register() {
        FiccionMod.LOGGER.info("Registrando bloques de Ficción");
    }
}
