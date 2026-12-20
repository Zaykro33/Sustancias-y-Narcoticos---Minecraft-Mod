package es.quiros.ficcion;

import es.quiros.ficcion.effect.ModEffects;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class DrugcraftEvents {
    private DrugcraftEvents() { }

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !entity.hasStatusEffect(ModEffects.IMMORTALITY));
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (PlayerEntity player : world.getPlayers()) {
                if (player.hasStatusEffect(ModEffects.SLIPPERY) && player.isOnGround()) {
                    Vec3d velocity = player.getVelocity();
                    double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
                    if (horizontal > 0.025) {
                        double multiplier = Math.min(1.10, 1.045 + horizontal * 0.08);
                        double max = 0.62;
                        double x = velocity.x * multiplier;
                        double z = velocity.z * multiplier;
                        double nextSpeed = Math.sqrt(x * x + z * z);
                        if (nextSpeed > max) { x *= max / nextSpeed; z *= max / nextSpeed; }
                        player.setVelocity(x, velocity.y, z);
                        player.velocityModified = true;
                    }
                }
                if (!player.hasStatusEffect(ModEffects.MOB_SHIFT)) {
                    for (String tag : player.getCommandTags().toArray(String[]::new)) {
                        if (tag.startsWith("ficcion:morph:")) player.getCommandTags().remove(tag);
                    }
                }
            }
        });
    }
}
