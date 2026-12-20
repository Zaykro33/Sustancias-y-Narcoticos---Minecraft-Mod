package es.quiros.ficcion.effect;

import es.quiros.ficcion.DrugcraftConfig;
import es.quiros.ficcion.FiccionMod;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModEffects {
    private static StatusEffect register(String id, StatusEffect effect) {
        return Registry.register(Registries.STATUS_EFFECT, new Identifier(FiccionMod.MOD_ID, id), effect);
    }

    public static final StatusEffect OVERLOAD = register("sobrecarga_cromatica",
            new StatusEffect(StatusEffectCategory.BENEFICIAL, 0xEF31D4) { }
                    .addAttributeModifier(EntityAttributes.GENERIC_ATTACK_DAMAGE,
                            "a11ce000-0000-4000-8000-000000000001", 4.0,
                            EntityAttributeModifier.Operation.ADDITION));
    public static final StatusEffect MUSHROOM_TRIP = register("viaje_cromatico",
            new StatusEffect(StatusEffectCategory.HARMFUL, 0xEF58D5) { });
    public static final StatusEffect IMMORTALITY = register("inmortalidad_mistica", new StatusEffect(
            StatusEffectCategory.BENEFICIAL, 0xFFE58C) {
        @Override public boolean canApplyUpdateEffect(int duration, int amplifier) { return duration <= 1; }
        @Override public void applyUpdateEffect(LivingEntity entity, int amplifier) {
            if (!entity.getWorld().isClient && amplifier == 0) {
                entity.addStatusEffect(new StatusEffectInstance(ELIXIR_PENALTY,
                        DrugcraftConfig.ELIXIR_PENALTY_TICKS, 0, false, true, true));
                entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,
                        DrugcraftConfig.ELIXIR_PENALTY_TICKS, 4, false, true, true));
            }
        }
    });
    public static final StatusEffect ELIXIR_PENALTY = register("resaca_mistica",
            new StatusEffect(StatusEffectCategory.HARMFUL, 0x9A4F65) { }
                    .addAttributeModifier(EntityAttributes.GENERIC_MAX_HEALTH,
                            "a11ce000-0000-4000-8000-000000000002", -0.5,
                            EntityAttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final StatusEffect SLIPPERY = register("resbaladizo",
            new StatusEffect(StatusEffectCategory.HARMFUL, 0xB3E4FF) { });
    public static final StatusEffect RED_RUSH = register("subidon_rojo",
            new StatusEffect(StatusEffectCategory.BENEFICIAL, 0xF24A36) { });
    public static final StatusEffect RADIOACTIVE_TRIP = register("viaje_radiante", new StatusEffect(
            StatusEffectCategory.HARMFUL, 0x91FF2D) {
        @Override public boolean canApplyUpdateEffect(int duration, int amplifier) { return duration <= 1; }
        @Override public void applyUpdateEffect(LivingEntity entity, int amplifier) {
            if (!entity.getWorld().isClient && amplifier == 0) {
                entity.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION,
                        DrugcraftConfig.ACID_AFTER_TICKS, 0, false, true, true));
                entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED,
                        DrugcraftConfig.ACID_AFTER_TICKS, 1, false, true, true));
            }
        }
    });
    public static final StatusEffect VISUAL_CORRUPTION = register("corrupcion_visual",
            new StatusEffect(StatusEffectCategory.HARMFUL, 0x45FF9A) { });
    public static final StatusEffect SPICY_COUNTDOWN = register("polvo_picante", new StatusEffect(
            StatusEffectCategory.HARMFUL, 0xFF4A13) {
        @Override public boolean canApplyUpdateEffect(int duration, int amplifier) { return duration <= 1; }
        @Override public void applyUpdateEffect(LivingEntity entity, int amplifier) {
            if (!entity.getWorld().isClient && entity instanceof net.minecraft.entity.player.PlayerEntity player) {
                entity.getWorld().createExplosion(null, entity.getX(), entity.getY(), entity.getZ(), 3.0f,
                        net.minecraft.world.World.ExplosionSourceType.MOB);
                player.kill();
            }
        }
    });
    public static final StatusEffect MOB_SHIFT = register("reencarnacion",
            new StatusEffect(StatusEffectCategory.BENEFICIAL, 0x78B4FF) { });

    private ModEffects() { }

    public static void register() {
        FiccionMod.LOGGER.info("Registrando efectos ficticios de Drugcraft");
    }
}
