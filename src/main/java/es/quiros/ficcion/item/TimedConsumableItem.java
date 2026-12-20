package es.quiros.ficcion.item;

import es.quiros.ficcion.effect.ModEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.UseAction;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class TimedConsumableItem extends Item {
    public enum Kind { MUSHROOM, OVERLOAD }

    private final Kind kind;

    public TimedConsumableItem(Settings settings, Kind kind) {
        super(settings);
        this.kind = kind;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return kind == Kind.MUSHROOM ? UseAction.DRINK : UseAction.EAT;
    }

    @Override
    public int getMaxUseTime(ItemStack stack) {
        return kind == Kind.MUSHROOM ? 32 : 24;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        user.setCurrentHand(hand);
        return TypedActionResult.consume(user.getStackInHand(hand));
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient) {
            if (kind == Kind.MUSHROOM) {
                user.addStatusEffect(new StatusEffectInstance(ModEffects.MUSHROOM_TRIP, 20 * 28, 0));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 45, 2));
            } else {
                user.addStatusEffect(new StatusEffectInstance(ModEffects.OVERLOAD, 20 * 30, 0));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SATURATION, 20 * 5, 1));
            }
            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(kind == Kind.MUSHROOM ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.WITCH,
                        user.getX(), user.getEyeY() - 0.2, user.getZ(), 12, 0.22, 0.22, 0.22, 0.04);
            }
        }
        if (user instanceof PlayerEntity player) {
            player.incrementStat(Stats.USED.getOrCreateStat(this));
            if (!player.getAbilities().creativeMode) stack.decrement(1);
        }
        return stack;
    }
}
