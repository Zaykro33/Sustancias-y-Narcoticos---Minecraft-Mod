package es.quiros.ficcion.block;

import es.quiros.ficcion.block.entity.StationProcessorBlockEntity;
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

public final class StationBlock extends BlockWithEntity implements BlockEntityProvider {
    private final StationKind kind;

    public StationBlock(Settings settings, StationKind kind) {
        super(settings);
        this.kind = kind;
    }

    public StationKind getKind() { return kind; }
    @Override public BlockRenderType getRenderType(BlockState state) { return BlockRenderType.MODEL; }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new StationProcessorBlockEntity(pos, state, kind);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient) return null;
        return checkType(type, ModBlockEntities.STATIONS, StationProcessorBlockEntity::tick);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                              Hand hand, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof StationProcessorBlockEntity station)) return ActionResult.PASS;
        if (!world.isClient) player.openHandledScreen(station);
        return ActionResult.success(world.isClient);
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            if (!world.isClient && world.getBlockEntity(pos) instanceof StationProcessorBlockEntity station) {
                ItemScatterer.spawn(world, pos, station);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }
}
