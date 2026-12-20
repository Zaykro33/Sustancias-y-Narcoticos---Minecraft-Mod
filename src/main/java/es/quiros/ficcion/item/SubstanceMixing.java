package es.quiros.ficcion.item;

import es.quiros.ficcion.DrugcraftConfig;
import es.quiros.ficcion.DrugcraftContent;
import es.quiros.ficcion.effect.ModEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.List;

/** Perfil de efectos serializado en la pila; permite mezclas seguras y repetibles en servidor. */
public final class SubstanceMixing {
    private static final String EFFECTS_KEY = "DrugcraftEffects";
    private static final String CLEAN_KEY = "DrugcraftCleanSideEffects";
    private static final String SPICY_KEY = "DrugcraftSpicyEnd";
    private static final String MORPH_KEY = "DrugcraftMorph";

    public record EffectSpec(StatusEffect effect, int ticks, int amplifier, boolean negative) { }

    private SubstanceMixing() { }

    public static void addEffect(ItemStack stack, StatusEffect effect, int ticks, int amplifier, boolean negative) {
        if (stack.isEmpty() || ticks <= 0) return;
        NbtCompound root = stack.getOrCreateNbt();
        NbtList list = root.getList(EFFECTS_KEY, NbtCompound.COMPOUND_TYPE);
        Identifier id = Registries.STATUS_EFFECT.getId(effect);
        if (id == null) return;
        for (int i = 0; i < list.size(); i++) {
            NbtCompound existing = list.getCompound(i);
            if (id.toString().equals(existing.getString("Id"))) {
                existing.putInt("Ticks", Math.max(existing.getInt("Ticks"), Math.min(ticks, 72000)));
                existing.putInt("Amplifier", Math.max(existing.getInt("Amplifier"), Math.min(amplifier, 4)));
                existing.putBoolean("Negative", existing.getBoolean("Negative") && negative);
                root.put(EFFECTS_KEY, list);
                return;
            }
        }
        if (list.size() >= 8) return;
        NbtCompound value = new NbtCompound();
        value.putString("Id", id.toString());
        value.putInt("Ticks", Math.min(ticks, 72000));
        value.putInt("Amplifier", Math.min(amplifier, 4));
        value.putBoolean("Negative", negative);
        list.add(value);
        root.put(EFFECTS_KEY, list);
    }

    public static void setCleanSideEffects(ItemStack stack) { stack.getOrCreateNbt().putBoolean(CLEAN_KEY, true); }
    public static void setSpicyEnd(ItemStack stack) { stack.getOrCreateNbt().putBoolean(SPICY_KEY, true); }
    public static void setMorph(ItemStack stack) { stack.getOrCreateNbt().putBoolean(MORPH_KEY, true); }

    public static boolean isClean(ItemStack stack) {
        return !stack.isEmpty() && stack.hasNbt() && stack.getNbt().getBoolean(CLEAN_KEY);
    }

    public static void apply(PlayerEntity player, ItemStack stack, List<EffectSpec> baseEffects, int baseTimelineTicks) {
        boolean clean = isClean(stack);
        int totalTicks = Math.max(0, baseTimelineTicks);
        for (EffectSpec spec : baseEffects) {
            if (spec.ticks() <= 0 || (clean && spec.negative())) continue;
            player.addStatusEffect(new StatusEffectInstance(spec.effect(), Math.min(spec.ticks(), 72000),
                    Math.min(spec.amplifier(), 4), false, true, true));
            totalTicks = Math.max(totalTicks, spec.ticks());
        }
        if (!stack.isEmpty() && stack.hasNbt()) {
            NbtCompound root = stack.getNbt();
            NbtList list = root.getList(EFFECTS_KEY, NbtCompound.COMPOUND_TYPE);
            for (int i = 0; i < Math.min(list.size(), 8); i++) {
                NbtCompound value = list.getCompound(i);
                if (clean && value.getBoolean("Negative")) continue;
                StatusEffect effect = Registries.STATUS_EFFECT.get(new Identifier(value.getString("Id")));
                int ticks = Math.max(1, Math.min(value.getInt("Ticks"), 72000));
                int amplifier = Math.max(0, Math.min(value.getInt("Amplifier"), 4));
                if (effect != null) {
                    player.addStatusEffect(new StatusEffectInstance(effect, ticks, amplifier, false, true, true));
                    totalTicks = Math.max(totalTicks, ticks);
                }
            }
            if (root.getBoolean(SPICY_KEY) && !clean) {
                if (stack.isOf(DrugcraftContent.ELIXIR_MYSTICO)) totalTicks = Math.max(totalTicks,
                        DrugcraftConfig.ELIXIR_IMMORTALITY_TICKS + DrugcraftConfig.ELIXIR_PENALTY_TICKS);
                if (stack.isOf(DrugcraftContent.RADIOACTIVE_ACID)) totalTicks = Math.max(totalTicks,
                        DrugcraftConfig.ACID_TRIP_TICKS + DrugcraftConfig.ACID_AFTER_TICKS);
                player.addStatusEffect(new StatusEffectInstance(ModEffects.SPICY_COUNTDOWN,
                        Math.max(1, Math.min(totalTicks, 72000)), 0, false, true, true));
            }
            if (root.getBoolean(MORPH_KEY)) applyRandomForm(player);
        }
    }

    public static void applyRandomForm(PlayerEntity player) {
        String[] forms = {"murcielago", "araña", "delfin", "zorro", "abeja", "tortuga", "gato", "rana",
                "vaca", "cerdo", "pollo", "lobo", "enderman", "esqueleto", "zombie", "golem"};
        Random random = player.getRandom();
        int formIndex = random.nextInt(forms.length);
        String selected = forms[formIndex];
        player.addStatusEffect(new StatusEffectInstance(ModEffects.MOB_SHIFT, 20 * 600, formIndex, false, true, true));
        StatusEffect ability = switch (selected) {
            case "murcielago", "abeja", "pollo", "gato" -> StatusEffects.SLOW_FALLING;
            case "delfin" -> StatusEffects.DOLPHINS_GRACE;
            case "tortuga" -> StatusEffects.RESISTANCE;
            case "enderman" -> StatusEffects.JUMP_BOOST;
            case "esqueleto", "zombie", "golem", "lobo" -> StatusEffects.STRENGTH;
            case "rana", "zorro" -> StatusEffects.JUMP_BOOST;
            default -> StatusEffects.SPEED;
        };
        player.addStatusEffect(new StatusEffectInstance(ability, 20 * 600, 0, false, true, true));
        if (selected.equals("golem")) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 20 * 600, 0, false, true, true));
        }
        if (selected.equals("delfin") || selected.equals("tortuga")) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 20 * 600, 0, false, true, true));
        }
        player.sendMessage(net.minecraft.text.Text.translatable("message.ficcion.morph_form", selected), true);
    }

    public static boolean hasSpicy(ItemStack stack) {
        return !isClean(stack) && stack.hasNbt() && stack.getNbt().getBoolean(SPICY_KEY);
    }
}
