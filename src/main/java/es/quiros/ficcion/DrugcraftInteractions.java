package es.quiros.ficcion;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

/** Interacciones especiales del mod; la lefilla se obtiene usando un cubo en un caballo. */
public final class DrugcraftInteractions {
    public static final Identifier HORSE_MILK_PACKET = new Identifier(FiccionMod.MOD_ID, "horse_milk_interaction");

    private DrugcraftInteractions() { }

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(HORSE_MILK_PACKET, (server, player, handler, buf, responseSender) -> {
            int entityId = buf.readVarInt();
            Hand hand = buf.readBoolean() ? Hand.MAIN_HAND : Hand.OFF_HAND;
            server.execute(() -> collectHorseMilk(player, entityId, hand));
        });
    }

    private static void collectHorseMilk(net.minecraft.server.network.ServerPlayerEntity player, int entityId, Hand hand) {
        if (player.isRemoved()) return;
        Entity target = player.getServerWorld().getEntityById(entityId);
        if (!(target instanceof HorseEntity horse) || !horse.isAlive() || player.squaredDistanceTo(horse) > 36.0) return;
        ItemStack held = player.getStackInHand(hand);
        if (!held.isOf(Items.BUCKET)) return;

        ItemStack milk = new ItemStack(DrugcraftContent.HORSE_MILK);
        if (!player.getAbilities().creativeMode) {
            held.decrement(1);
            if (held.isEmpty()) player.setStackInHand(hand, new ItemStack(Items.BUCKET));
            else if (!player.getInventory().insertStack(new ItemStack(Items.BUCKET))) player.dropItem(new ItemStack(Items.BUCKET), false);
        }
        if (!player.getInventory().insertStack(milk)) player.dropItem(milk, false);
        player.getServerWorld().playSound(null, horse.getBlockPos(), SoundEvents.ITEM_BUCKET_FILL,
                SoundCategory.PLAYERS, 0.9f, 0.85f);
    }
}
