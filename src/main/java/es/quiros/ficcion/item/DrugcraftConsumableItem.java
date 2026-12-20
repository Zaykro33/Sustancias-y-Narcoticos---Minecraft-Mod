package es.quiros.ficcion.item;

import es.quiros.ficcion.DrugcraftConfig;
import es.quiros.ficcion.DrugcraftContent;
import es.quiros.ficcion.effect.ModEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

import java.util.List;

/** Consumibles de Drugcraft con efectos definidos y compatibles con perfiles de mezcla. */
public final class DrugcraftConsumableItem extends Item {
    public enum Kind { ELIXIR, BANANA_CANDY, PEPPER_CANDY, BROCCOLI_CANDY, RADIOACTIVE_ACID, KRYPTO_JOINT }
    private final Kind kind;

    public DrugcraftConsumableItem(Settings settings, Kind kind) {
        super(settings.maxCount(16));
        this.kind = kind;
    }

    @Override public UseAction getUseAction(ItemStack stack) { return kind == Kind.ELIXIR || kind == Kind.RADIOACTIVE_ACID
            ? UseAction.DRINK : UseAction.EAT; }
    @Override public int getMaxUseTime(ItemStack stack) { return 32; }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        user.setCurrentHand(hand);
        return TypedActionResult.consume(user.getStackInHand(hand));
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient && user instanceof PlayerEntity player) {
            boolean clean = SubstanceMixing.isClean(stack);
            switch (kind) {
                case ELIXIR -> {
                    if (!player.hasStatusEffect(ModEffects.IMMORTALITY) && !player.hasStatusEffect(ModEffects.ELIXIR_PENALTY)) {
                        player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(ModEffects.IMMORTALITY,
                                DrugcraftConfig.ELIXIR_IMMORTALITY_TICKS, clean ? 1 : 0, false, true, true));
                    }
                    SubstanceMixing.apply(player, stack, List.of(), DrugcraftConfig.ELIXIR_IMMORTALITY_TICKS
                            + (clean ? 0 : DrugcraftConfig.ELIXIR_PENALTY_TICKS));
                }
                case BANANA_CANDY -> SubstanceMixing.apply(player, stack,
                        List.of(new SubstanceMixing.EffectSpec(ModEffects.SLIPPERY, DrugcraftConfig.CANDY_TICKS, 0, true)), 0);
                case PEPPER_CANDY -> SubstanceMixing.apply(player, stack, List.of(
                        new SubstanceMixing.EffectSpec(StatusEffects.SPEED, DrugcraftConfig.CANDY_TICKS, 2, false),
                        new SubstanceMixing.EffectSpec(ModEffects.RED_RUSH, DrugcraftConfig.CANDY_TICKS, 0, true)), 0);
                case BROCCOLI_CANDY -> SubstanceMixing.apply(player, stack, List.of(
                        new SubstanceMixing.EffectSpec(StatusEffects.REGENERATION, DrugcraftConfig.CANDY_TICKS, 1, false),
                        new SubstanceMixing.EffectSpec(StatusEffects.NAUSEA, Math.min(400, DrugcraftConfig.CANDY_TICKS), 0, true)), 0);
                case RADIOACTIVE_ACID -> {
                    if (clean) {
                        player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(StatusEffects.NIGHT_VISION,
                                DrugcraftConfig.ACID_AFTER_TICKS, 0, false, true, true));
                        player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(StatusEffects.SPEED,
                                DrugcraftConfig.ACID_AFTER_TICKS, 1, false, true, true));
                    } else {
                        player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(ModEffects.RADIOACTIVE_TRIP,
                                DrugcraftConfig.ACID_TRIP_TICKS, 0, false, true, true));
                        player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(StatusEffects.NAUSEA,
                                DrugcraftConfig.ACID_TRIP_TICKS, 1, false, true, true));
                    }
                    SubstanceMixing.apply(player, stack, List.of(), DrugcraftConfig.ACID_TRIP_TICKS
                            + (clean ? 0 : DrugcraftConfig.ACID_AFTER_TICKS));
                }
                case KRYPTO_JOINT -> SubstanceMixing.apply(player, stack, List.of(
                        new SubstanceMixing.EffectSpec(StatusEffects.JUMP_BOOST, DrugcraftConfig.KRYPTO_TICKS, 1, false),
                        new SubstanceMixing.EffectSpec(StatusEffects.SPEED, DrugcraftConfig.KRYPTO_TICKS, 1, false),
                        new SubstanceMixing.EffectSpec(StatusEffects.REGENERATION, DrugcraftConfig.KRYPTO_TICKS, 0, false),
                        new SubstanceMixing.EffectSpec(StatusEffects.STRENGTH, DrugcraftConfig.KRYPTO_TICKS, 1, false),
                        new SubstanceMixing.EffectSpec(StatusEffects.NIGHT_VISION, DrugcraftConfig.KRYPTO_TICKS, 0, false),
                        new SubstanceMixing.EffectSpec(ModEffects.VISUAL_CORRUPTION, DrugcraftConfig.KRYPTO_TICKS, 0, true)), 0);
            }
            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(ParticleTypes.WITCH, player.getX(), player.getEyeY() - 0.2, player.getZ(),
                        8, 0.2, 0.18, 0.2, 0.02);
            }
            player.incrementStat(Stats.USED.getOrCreateStat(this));
            if (!player.getAbilities().creativeMode) stack.decrement(1);
        }
        return stack;
    }
}
