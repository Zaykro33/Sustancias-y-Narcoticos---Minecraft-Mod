package es.quiros.ficcion.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PlantBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

/** Sapling plantable que crece en servidor y produce una copa con fruto replantable. */
public final class FruitSaplingBlock extends PlantBlock {
    public static final IntProperty AGE = IntProperty.of("age", 0, 7);
    private final Block log;
    private final Block leaves;
    private final FruitOnTreeBlock fruit;

    public FruitSaplingBlock(Settings settings, Block log, Block leaves, FruitOnTreeBlock fruit) {
        super(settings.ticksRandomly().nonOpaque());
        this.log = log;
        this.leaves = leaves;
        this.fruit = fruit;
        setDefaultState(getStateManager().getDefaultState().with(AGE, 0));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected boolean canPlantOnTop(BlockState floor, BlockView world, BlockPos pos) {
        return floor.isIn(BlockTags.DIRT) || floor.isOf(Blocks.FARMLAND);
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        if (world.getLightLevel(pos.up()) < 9 || random.nextInt(5) != 0) return;
        int age = state.get(AGE);
        if (age < 7) {
            world.setBlockState(pos, state.with(AGE, age + 1), 2);
            return;
        }
        growTree(world, pos, random);
    }

    private void growTree(ServerWorld world, BlockPos base, Random random) {
        int height = 4 + random.nextInt(2);
        for (int y = 0; y <= height + 1; y++) {
            BlockPos target = base.up(y);
            if (world.getBlockState(target).isAir() || world.getBlockState(target).isOf(this)
                    || world.getBlockState(target).isOf(leaves)) {
            } else {
                return;
            }
        }
        for (int y = 0; y <= height + 1; y++) world.setBlockState(base.up(y), log.getDefaultState(), 3);
        for (int y = height - 1; y <= height + 2; y++) {
            int radius = y == height + 2 ? 1 : 2;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) == radius && Math.abs(dz) == radius && random.nextBoolean()) continue;
                    BlockPos target = base.add(dx, y, dz);
                    if (world.getBlockState(target).isAir() || world.getBlockState(target).isOf(this)) {
                        world.setBlockState(target, leaves.getDefaultState(), 3);
                    }
                }
            }
        }
        BlockPos fruitPos = base.add(random.nextBoolean() ? 1 : -1, height, 0);
        if (world.getBlockState(fruitPos).isAir() || world.getBlockState(fruitPos).isOf(leaves)) {
            world.setBlockState(fruitPos, fruit.getDefaultState(), 3);
        }
    }
}
