package es.quiros.ficcion.item;

import es.quiros.ficcion.DrugcraftConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

import java.util.List;

public final class CigaretteItem extends Item {
    public enum Variant { NORMAL, FIRE, POISON, WATER }
    private final Variant variant;

    public CigaretteItem(Settings settings, Variant variant) {
        super(settings.maxCount(16));
        this.variant = variant;
    }

    @Override public UseAction getUseAction(ItemStack stack) { return UseAction.BOW; }
    @Override public int getMaxUseTime(ItemStack stack) { return 28; }
    @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        user.setCurrentHand(hand);
        return TypedActionResult.consume(user.getStackInHand(hand));
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient && user instanceof PlayerEntity player) {
            if (player.getHealth() < player.getMaxHealth()) player.heal(1.0f);
            if (!SubstanceMixing.isClean(stack)) {
                switch (variant) {
                    case FIRE -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 1200, 0));
                    case POISON -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 400, 0));
                    case WATER -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 1200, 0));
                    default -> { }
                }
            }
            SubstanceMixing.apply(player, stack, List.of(), 0);
            player.incrementStat(Stats.USED.getOrCreateStat(this));
            if (!player.getAbilities().creativeMode) stack.decrement(1);
        }
        return stack;
    }
}
