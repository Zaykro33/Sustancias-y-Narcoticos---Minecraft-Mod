package es.quiros.ficcion.block;

import es.quiros.ficcion.DrugcraftContent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Fallout sólido con una carga recolectable de líquido nuclear. */
public final class NuclearBlock extends Block {
    public static final BooleanProperty HAS_LIQUID = BooleanProperty.of("has_liquid");

    public NuclearBlock(Settings settings) {
        super(settings.ticksRandomly());
        setDefaultState(getStateManager().getDefaultState().with(HAS_LIQUID, true));
    }

    @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(HAS_LIQUID);
    }

    @Override
    public void randomTick(BlockState state, net.minecraft.server.world.ServerWorld world, BlockPos pos,
                           net.minecraft.util.math.random.Random random) {
        if (!state.get(HAS_LIQUID) && random.nextInt(30) == 0) {
            world.setBlockState(pos, state.with(HAS_LIQUID, true), 3);
        }
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                              Hand hand, BlockHitResult hit) {
        ItemStack held = player.getStackInHand(hand);
        if (!held.isOf(Items.GLASS_BOTTLE) || !state.get(HAS_LIQUID)) return ActionResult.PASS;
        if (world.isClient) return ActionResult.SUCCESS;
        if (!player.getAbilities().creativeMode) {
            held.decrement(1);
            ItemStack liquid = new ItemStack(DrugcraftContent.RADIOACTIVE_LIQUID_BOTTLE);
            if (held.isEmpty()) player.setStackInHand(hand, liquid);
            else if (!player.getInventory().insertStack(liquid)) player.dropItem(liquid, false);
        } else if (!player.getInventory().insertStack(new ItemStack(DrugcraftContent.RADIOACTIVE_LIQUID_BOTTLE))) {
            player.dropItem(new ItemStack(DrugcraftContent.RADIOACTIVE_LIQUID_BOTTLE), false);
        }
        world.setBlockState(pos, state.with(HAS_LIQUID, false), 3);
        world.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 0.85f, 0.55f);
        return ActionResult.CONSUME;
    }
}
