package es.quiros.ficcion.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

import java.util.function.Supplier;

/** Fruto visible de árbol: madura en el árbol y se cosecha sin destruir la copa. */
public final class FruitOnTreeBlock extends Block {
    public static final IntProperty AGE = IntProperty.of("age", 0, 7);
    private final Supplier<Item> fruit;
    private final Supplier<Item> seed;
    private final int seedCount;

    public FruitOnTreeBlock(Settings settings, Supplier<Item> fruit, Supplier<Item> seed, int seedCount) {
        super(settings.ticksRandomly().nonOpaque());
        this.fruit = fruit;
        this.seed = seed;
        this.seedCount = seedCount;
        setDefaultState(getStateManager().getDefaultState().with(AGE, 0));
    }

    @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(AGE); }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        if (state.get(AGE) < 7 && random.nextInt(4) == 0) {
            world.setBlockState(pos, state.with(AGE, state.get(AGE) + 1), 2);
        }
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                              Hand hand, BlockHitResult hit) {
        if (state.get(AGE) < 7) return ActionResult.PASS;
        if (world.isClient) return ActionResult.SUCCESS;
        give(player, new ItemStack(fruit.get(), 1));
        Item seedItem = seed.get();
        if (seedItem != null && seedCount > 0) give(player, new ItemStack(seedItem, seedCount));
        world.setBlockState(pos, state.with(AGE, 0), 2);
        world.playSound(null, pos, SoundEvents.BLOCK_SWEET_BERRY_BUSH_PICK_BERRIES,
                SoundCategory.BLOCKS, 0.8f, 1.05f);
        return ActionResult.CONSUME;
    }

    private static void give(PlayerEntity player, ItemStack stack) {
        if (!player.getInventory().insertStack(stack)) player.dropItem(stack, false);
    }
}
