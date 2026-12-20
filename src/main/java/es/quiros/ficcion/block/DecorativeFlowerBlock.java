package es.quiros.ficcion.block;

import net.minecraft.block.BlockState;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Flor decorativa: su presencia y aparición rara no otorgan efectos no especificados. */
public final class DecorativeFlowerBlock extends FlowerBlock {
    public DecorativeFlowerBlock(Settings settings) {
        // FlowerBlock requiere un efecto para construir el bloque; la colisión está anulada abajo.
        super(StatusEffects.LUCK, 1, settings);
    }

    @Override
    public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
        // No aplicar suerte ni ningún otro efecto al tocar la flor.
    }
}
