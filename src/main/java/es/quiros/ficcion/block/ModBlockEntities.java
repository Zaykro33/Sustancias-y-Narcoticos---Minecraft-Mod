package es.quiros.ficcion.block;

import es.quiros.ficcion.DrugcraftContent;
import es.quiros.ficcion.FiccionMod;
import es.quiros.ficcion.block.entity.MushroomPotBlockEntity;
import es.quiros.ficcion.block.entity.ProcessingTableBlockEntity;
import es.quiros.ficcion.block.entity.StationProcessorBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class ModBlockEntities {
    public static final BlockEntityType<MushroomPotBlockEntity> MUSHROOM_POT = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, new Identifier(FiccionMod.MOD_ID, "maceta_mistica"),
            FabricBlockEntityTypeBuilder.create(ModBlockEntities::createMushroomPot, ModBlocks.MUSHROOM_POT).build());
    public static final BlockEntityType<ProcessingTableBlockEntity> CIGARETTE_TABLE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, new Identifier(FiccionMod.MOD_ID, "mesa_de_cigarrillos"),
            FabricBlockEntityTypeBuilder.create(ModBlockEntities::createCigaretteTable, ModBlocks.CIGARETTE_TABLE).build());
    public static final BlockEntityType<ProcessingTableBlockEntity> MIXING_TABLE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, new Identifier(FiccionMod.MOD_ID, "mesa_de_mezclas"),
            FabricBlockEntityTypeBuilder.create(ModBlockEntities::createMixingTable, ModBlocks.MIXING_TABLE).build());
    public static final BlockEntityType<StationProcessorBlockEntity> STATIONS = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, new Identifier(FiccionMod.MOD_ID, "estaciones_drugcraft"),
            FabricBlockEntityTypeBuilder.create(ModBlockEntities::createStation,
                    DrugcraftContent.MORTAR, DrugcraftContent.PASTRY_OVEN, DrugcraftContent.ADVANCED_MIXER,
                    DrugcraftContent.LABORATORY, DrugcraftContent.JOINT_TABLE, DrugcraftContent.DNA_TABLE,
                    DrugcraftContent.AGRICULTURAL_TABLE).build());

    private ModBlockEntities() { }

    private static MushroomPotBlockEntity createMushroomPot(BlockPos pos, BlockState state) {
        return new MushroomPotBlockEntity(MUSHROOM_POT, pos, state);
    }
    private static ProcessingTableBlockEntity createCigaretteTable(BlockPos pos, BlockState state) {
        return new ProcessingTableBlockEntity(CIGARETTE_TABLE, pos, state, false);
    }
    private static ProcessingTableBlockEntity createMixingTable(BlockPos pos, BlockState state) {
        return new ProcessingTableBlockEntity(MIXING_TABLE, pos, state, true);
    }
    private static StationProcessorBlockEntity createStation(BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof StationBlock block) return new StationProcessorBlockEntity(pos, state, block.getKind());
        throw new IllegalArgumentException("Bloque no compatible con estación Drugcraft: " + state);
    }

    public static void register() { FiccionMod.LOGGER.info("Entidades de bloque registradas"); }
}
