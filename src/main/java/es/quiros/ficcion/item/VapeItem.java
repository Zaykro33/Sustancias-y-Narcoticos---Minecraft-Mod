package es.quiros.ficcion.item;

import es.quiros.ficcion.DrugcraftContent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class VapeItem extends Item {
    public enum Flavour { WATERMELON, BERRY, LEMON, STRAWBERRY }
    public static final int MAX_CHARGES = 80;
    private final Flavour flavour;

    public VapeItem(Settings settings, Flavour flavour) {
        super(settings.maxCount(1));
        this.flavour = flavour;
    }

    public Flavour getFlavour() { return flavour; }
    public int getCharges(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().contains("VapeCharges")
                ? Math.max(0, Math.min(MAX_CHARGES, stack.getNbt().getInt("VapeCharges"))) : MAX_CHARGES;
    }
    public static ItemStack charged(Flavour flavour) {
        return DrugcraftContent.vapeItem(flavour).getDefaultStack();
    }
    public static Flavour parseFlavour(String value) {
        try { return Flavour.valueOf(value); } catch (IllegalArgumentException ignored) { return Flavour.WATERMELON; }
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.getItemCooldownManager().isCoolingDown(this)) return TypedActionResult.fail(stack);
        if (getCharges(stack) <= 0) {
            if (!world.isClient) user.setStackInHand(hand, emptyWithFlavor(flavour));
            return TypedActionResult.success(world.isClient ? stack : user.getStackInHand(hand), world.isClient);
        }
        if (!world.isClient) {
            switch (flavour) {
                case WATERMELON -> user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 0));
                case BERRY, STRAWBERRY -> user.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 60, 0));
                case LEMON -> user.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 60, 0));
            }
            if (world instanceof ServerWorld serverWorld) {
                double colour = switch (flavour) {
                    case LEMON -> 0.9; case BERRY, STRAWBERRY -> 0.7; case WATERMELON -> 0.45;
                };
                serverWorld.spawnParticles(ParticleTypes.CLOUD, user.getX(), user.getEyeY() - 0.15,
                        user.getZ(), 8, 0.18, 0.12, 0.18, colour * 0.02);
            }
            int left = getCharges(stack) - 1;
            if (left <= 0) user.setStackInHand(hand, emptyWithFlavor(flavour));
            else stack.getOrCreateNbt().putInt("VapeCharges", left);
            user.getItemCooldownManager().set(this, 50);
            user.incrementStat(Stats.USED.getOrCreateStat(this));
        }
        return TypedActionResult.success(world.isClient ? stack : user.getStackInHand(hand), world.isClient);
    }

    private static ItemStack emptyWithFlavor(Flavour flavour) {
        ItemStack empty = new ItemStack(DrugcraftContent.VAPE_EMPTY);
        empty.getOrCreateNbt().putString("LastFlavour", flavour.name());
        return empty;
    }

    @Override public boolean isItemBarVisible(ItemStack stack) { return getCharges(stack) < MAX_CHARGES; }
    @Override public int getItemBarStep(ItemStack stack) { return Math.round(13.0f * getCharges(stack) / MAX_CHARGES); }
    @Override public int getItemBarColor(ItemStack stack) {
        float ratio = (float) getCharges(stack) / MAX_CHARGES;
        return net.minecraft.util.math.MathHelper.hsvToRgb(ratio / 3.0f, 1.0f, 1.0f);
    }
}
