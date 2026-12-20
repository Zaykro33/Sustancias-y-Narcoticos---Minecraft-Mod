package es.quiros.ficcion;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;

/** Interacciones especiales del mod; la lefilla se obtiene usando un cubo en un caballo. */
public final class DrugcraftInteractions {
    private DrugcraftInteractions() { }

    public static void register() {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!(entity instanceof HorseEntity) || !player.getStackInHand(hand).isOf(Items.BUCKET)) {
                return ActionResult.PASS;
            }
            if (world.isClient) return ActionResult.SUCCESS;
            ItemStack held = player.getStackInHand(hand);
            ItemStack milk = new ItemStack(DrugcraftContent.HORSE_MILK);
            if (!player.getAbilities().creativeMode) {
                held.decrement(1);
                if (held.isEmpty()) player.setStackInHand(hand, new ItemStack(Items.BUCKET));
                else if (!player.getInventory().insertStack(new ItemStack(Items.BUCKET))) player.dropItem(new ItemStack(Items.BUCKET), false);
            }
            if (!player.getInventory().insertStack(milk)) player.dropItem(milk, false);
            world.playSound(null, entity.getBlockPos(), SoundEvents.ITEM_BUCKET_FILL,
                    SoundCategory.PLAYERS, 0.9f, 0.85f);
            return ActionResult.CONSUME;
        });
    }
}
