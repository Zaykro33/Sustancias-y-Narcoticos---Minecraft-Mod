package es.quiros.ficcion.block;

import es.quiros.ficcion.block.entity.ProcessingTableBlockEntity;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class ProcessingTableBlock extends BlockWithEntity implements BlockEntityProvider {
    private final boolean mixing;

    public ProcessingTableBlock(boolean mixing, Settings settings) {
        super(settings);
        this.mixing = mixing;
    }

    public boolean isMixing() {
        return mixing;
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        BlockEntityType<?> type = mixing ? ModBlockEntities.MIXING_TABLE : ModBlockEntities.CIGARETTE_TABLE;
        return new ProcessingTableBlockEntity(type, pos, state, mixing);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient) return null;
        BlockEntityType<ProcessingTableBlockEntity> expected = mixing
                ? ModBlockEntities.MIXING_TABLE : ModBlockEntities.CIGARETTE_TABLE;
        return checkType(type, expected, ProcessingTableBlockEntity::tick);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                              Hand hand, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof ProcessingTableBlockEntity table)) return ActionResult.PASS;
        if (!world.isClient) player.openHandledScreen(table);
        return ActionResult.success(world.isClient);
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            if (!world.isClient && world.getBlockEntity(pos) instanceof ProcessingTableBlockEntity table) {
                ItemScatterer.spawn(world, pos, table);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }
}
