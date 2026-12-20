package es.quiros.ficcion.block;

import es.quiros.ficcion.FiccionMod;
import es.quiros.ficcion.block.entity.MushroomPotBlockEntity;
import es.quiros.ficcion.block.entity.ProcessingTableBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModBlockEntities {
    public static final BlockEntityType<MushroomPotBlockEntity> MUSHROOM_POT = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, new Identifier(FiccionMod.MOD_ID, "maceta_mistica"),
            FabricBlockEntityTypeBuilder.create(
                    ModBlockEntities::createMushroomPot,
                    ModBlocks.MUSHROOM_POT).build());
    public static final BlockEntityType<ProcessingTableBlockEntity> CIGARETTE_TABLE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, new Identifier(FiccionMod.MOD_ID, "mesa_de_cigarrillos"),
            FabricBlockEntityTypeBuilder.create(
                    ModBlockEntities::createCigaretteTable,
                    ModBlocks.CIGARETTE_TABLE).build());
    public static final BlockEntityType<ProcessingTableBlockEntity> MIXING_TABLE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, new Identifier(FiccionMod.MOD_ID, "mesa_de_mezclas"),
            FabricBlockEntityTypeBuilder.create(
                    ModBlockEntities::createMixingTable,
                    ModBlocks.MIXING_TABLE).build());

    private ModBlockEntities() { }

    private static MushroomPotBlockEntity createMushroomPot(net.minecraft.util.math.BlockPos pos,
                                                             net.minecraft.block.BlockState state) {
        return new MushroomPotBlockEntity(MUSHROOM_POT, pos, state);
    }

    private static ProcessingTableBlockEntity createCigaretteTable(net.minecraft.util.math.BlockPos pos,
                                                                    net.minecraft.block.BlockState state) {
        return new ProcessingTableBlockEntity(CIGARETTE_TABLE, pos, state, false);
    }

    private static ProcessingTableBlockEntity createMixingTable(net.minecraft.util.math.BlockPos pos,
                                                                 net.minecraft.block.BlockState state) {
        return new ProcessingTableBlockEntity(MIXING_TABLE, pos, state, true);
    }

    public static void register() {
        FiccionMod.LOGGER.info("Registrando entidades de bloque");
    }
}
