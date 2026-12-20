package es.quiros.ficcion.block;

import es.quiros.ficcion.block.entity.MushroomPotBlockEntity;
import es.quiros.ficcion.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class MushroomPotBlock extends BlockWithEntity implements BlockEntityProvider {
    public static final IntProperty AGE = IntProperty.of("age", 0, 3);

    public MushroomPotBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(AGE, 0));
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    protected void appendProperties(StateManager.Builder<net.minecraft.block.Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new MushroomPotBlockEntity(es.quiros.ficcion.block.ModBlockEntities.MUSHROOM_POT, pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient ? null : checkType(type, ModBlockEntities.MUSHROOM_POT, MushroomPotBlockEntity::tick);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                              Hand hand, BlockHitResult hit) {
        BlockEntity raw = world.getBlockEntity(pos);
        if (!(raw instanceof MushroomPotBlockEntity pot)) return ActionResult.PASS;
        ItemStack held = player.getStackInHand(hand);

        if (held.isOf(Items.BONE_MEAL)) {
            if (!pot.hasPlant() || pot.isMature()) return ActionResult.PASS;
            if (!world.isClient) {
                if (!player.getAbilities().creativeMode) held.decrement(1);
                pot.accelerate();
                player.sendMessage(Text.translatable("message.ficcion.bone_meal_boosted", pot.getGrowthPercent()), true);
            }
            return ActionResult.success(world.isClient);
        }

        if (!pot.hasPlant() && held.isOf(ModItems.MUSHROOM_SEEDS)) {
            if (!world.isClient) {
                if (!player.getAbilities().creativeMode) held.decrement(1);
                pot.plantSeed();
                player.sendMessage(Text.translatable("message.ficcion.seed_planted"), true);
            }
            return ActionResult.success(world.isClient);
        }

        if (pot.isMature()) {
            if (!world.isClient) {
                pot.harvest();
                ItemStack crop = new ItemStack(ModItems.MAGIC_MUSHROOM, 2);
                giveOrDrop(player, world, pos, crop);
                giveOrDrop(player, world, pos, new ItemStack(ModItems.MUSHROOM_SEEDS));
                player.sendMessage(Text.translatable("message.ficcion.harvested"), true);
            }
            return ActionResult.success(world.isClient);
        }

        if (pot.hasPlant()) {
            if (!world.isClient) player.sendMessage(Text.translatable("message.ficcion.growing", pot.getGrowthPercent()), true);
            return ActionResult.success(world.isClient);
        }
        return ActionResult.PASS;
    }

    private void giveOrDrop(PlayerEntity player, World world, BlockPos pos, ItemStack stack) {
        if (!player.getInventory().insertStack(stack) && !stack.isEmpty()) Block.dropStack(world, pos, stack);
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            if (!world.isClient && world.getBlockEntity(pos) instanceof MushroomPotBlockEntity pot && pot.hasPlant()) {
                if (pot.isMature()) {
                    Block.dropStack(world, pos, new ItemStack(ModItems.MAGIC_MUSHROOM, 2));
                    Block.dropStack(world, pos, new ItemStack(ModItems.MUSHROOM_SEEDS));
                } else {
                    Block.dropStack(world, pos, new ItemStack(ModItems.MUSHROOM_SEEDS));
                }
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }
}
