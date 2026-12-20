package es.quiros.ficcion.item;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.minecraft.entity.player.PlayerEntity;

public final class VapeItem extends Item {
    public enum Flavour { WATERMELON, BERRY, LEMON }

    private final Flavour flavour;

    public VapeItem(Settings settings, Flavour flavour) {
        super(settings.maxCount(1));
        this.flavour = flavour;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.getItemCooldownManager().isCoolingDown(this)) {
            return TypedActionResult.fail(stack);
        }
        if (!world.isClient) {
            switch (flavour) {
                case WATERMELON -> user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 0));
                case BERRY -> user.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 60, 0));
                case LEMON -> user.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 60, 0));
            }
            if (world instanceof ServerWorld serverWorld) {
                double colour = flavour == Flavour.LEMON ? 0.9 : (flavour == Flavour.BERRY ? 0.7 : 0.45);
                serverWorld.spawnParticles(ParticleTypes.CLOUD, user.getX(), user.getEyeY() - 0.15,
                        user.getZ(), 8, 0.18, 0.12, 0.18, colour * 0.02);
            }
            stack.damage(1, user, entity -> entity.sendToolBreakStatus(hand));
        }
        user.getItemCooldownManager().set(this, 50);
        user.incrementStat(Stats.USED.getOrCreateStat(this));
        return TypedActionResult.success(stack, world.isClient());
    }
}
