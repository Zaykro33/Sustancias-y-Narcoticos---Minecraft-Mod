package es.quiros.ficcion.effect;

import es.quiros.ficcion.FiccionMod;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModEffects {
    public static final StatusEffect OVERLOAD = Registry.register(
            Registries.STATUS_EFFECT,
            new Identifier(FiccionMod.MOD_ID, "sobrecarga_cromatica"),
            new StatusEffect(StatusEffectCategory.BENEFICIAL, 0xEF31D4) { }
                    .addAttributeModifier(EntityAttributes.GENERIC_ATTACK_DAMAGE,
                            "a11ce000-0000-4000-8000-000000000001",
                            4.0, EntityAttributeModifier.Operation.ADDITION));

    public static final StatusEffect MUSHROOM_TRIP = Registry.register(
            Registries.STATUS_EFFECT,
            new Identifier(FiccionMod.MOD_ID, "viaje_cromatico"),
            new StatusEffect(StatusEffectCategory.HARMFUL, 0xEF58D5) { });

    private ModEffects() { }

    public static void register() {
        FiccionMod.LOGGER.info("Registrando efectos ficticios");
    }
}
