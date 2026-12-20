package es.quiros.ficcion.client;

import es.quiros.ficcion.DrugcraftInteractions;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.ActionResult;

/** Callback cliente para solicitar al servidor la obtención de lefilla con un cubo. */
public final class DrugcraftClientInteractions {
    private DrugcraftClientInteractions() { }

    public static void register() {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient || !(entity instanceof HorseEntity)
                    || !player.getStackInHand(hand).isOf(Items.BUCKET)) {
                return ActionResult.PASS;
            }
            PacketByteBuf packet = PacketByteBufs.create();
            packet.writeVarInt(entity.getId());
            packet.writeBoolean(hand == net.minecraft.util.Hand.MAIN_HAND);
            ClientPlayNetworking.send(DrugcraftInteractions.HORSE_MILK_PACKET, packet);
            return ActionResult.SUCCESS;
        });
    }
}
