package es.quiros.ficcion.item;

import es.quiros.ficcion.DrugcraftContent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class VapeRefillItem extends Item {
    private final VapeItem.Flavour flavour;

    /** Recarga antigua genérica, conserva compatibilidad con el contenido previo. */
    public VapeRefillItem(Settings settings) { this(settings, null); }
    public VapeRefillItem(Settings settings, VapeItem.Flavour flavour) {
        super(settings);
        this.flavour = flavour;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack refill = user.getStackInHand(hand);
        Hand otherHand = hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
        ItemStack target = user.getStackInHand(otherHand);
        if (!world.isClient) {
            if (target.isOf(DrugcraftContent.VAPE_EMPTY)) {
                VapeItem.Flavour chosen = flavour;
                if (chosen == null) {
                    String saved = target.hasNbt() ? target.getNbt().getString("LastFlavour") : "";
                    chosen = VapeItem.parseFlavour(saved);
                }
                user.setStackInHand(otherHand, DrugcraftContent.vapeItem(chosen).getDefaultStack());
                consume(refill, user);
                user.sendMessage(Text.translatable("message.ficcion.vape_refilled"), true);
                return TypedActionResult.success(user.getStackInHand(hand), false);
            }
            if (target.getItem() instanceof VapeItem vape && vape.getCharges(target) < VapeItem.MAX_CHARGES
                    && (flavour == null || vape.getFlavour() == flavour)) {
                target.getOrCreateNbt().putInt("VapeCharges", VapeItem.MAX_CHARGES);
                consume(refill, user);
                user.sendMessage(Text.translatable("message.ficcion.vape_refilled"), true);
                return TypedActionResult.success(refill, false);
            }
            user.sendMessage(Text.translatable("message.ficcion.vape_refill_unavailable"), true);
        }
        return world.isClient ? TypedActionResult.success(refill, true) : TypedActionResult.fail(refill);
    }

    private static void consume(ItemStack refill, PlayerEntity user) {
        if (!user.getAbilities().creativeMode) refill.decrement(1);
    }
}
