package es.quiros.ficcion.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class VapeRefillItem extends Item {
    public VapeRefillItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack refill = user.getStackInHand(hand);
        Hand otherHand = hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
        ItemStack vapeStack = user.getStackInHand(otherHand);
        if (!(vapeStack.getItem() instanceof VapeItem) || !vapeStack.isDamaged()) {
            if (!world.isClient) user.sendMessage(Text.translatable("message.ficcion.vape_refill_unavailable"), true);
            return TypedActionResult.fail(refill);
        }

        if (!world.isClient) {
            vapeStack.setDamage(0);
            if (!user.getAbilities().creativeMode) refill.decrement(1);
            user.sendMessage(Text.translatable("message.ficcion.vape_refilled"), true);
        }
        return TypedActionResult.success(refill, world.isClient);
    }
}
