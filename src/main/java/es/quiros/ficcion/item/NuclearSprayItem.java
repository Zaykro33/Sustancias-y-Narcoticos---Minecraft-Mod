package es.quiros.ficcion.item;

import es.quiros.ficcion.DrugcraftContent;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;

/** Spray de líquido nuclear sin procesar; convierte exclusivamente lechuga de suelo. */
public final class NuclearSprayItem extends Item {
    public NuclearSprayItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (!context.getWorld().getBlockState(context.getBlockPos()).isOf(DrugcraftContent.LETTUCE_CROP)) {
            return ActionResult.PASS;
        }
        if (context.getWorld().isClient) return ActionResult.SUCCESS;
        BlockState oldState = context.getWorld().getBlockState(context.getBlockPos());
        int age = oldState.get(CropBlock.AGE);
        context.getWorld().setBlockState(context.getBlockPos(),
                DrugcraftContent.RADIOACTIVE_LETTUCE_CROP.getDefaultState().with(CropBlock.AGE, age), 3);
        PlayerEntity player = context.getPlayer();
        if (player != null && !player.getAbilities().creativeMode) context.getStack().decrement(1);
        context.getWorld().playSound(null, context.getBlockPos(), net.minecraft.sound.SoundEvents.ITEM_BOTTLE_EMPTY,
                net.minecraft.sound.SoundCategory.BLOCKS, 0.9f, 0.8f);
        return ActionResult.CONSUME;
    }
}
