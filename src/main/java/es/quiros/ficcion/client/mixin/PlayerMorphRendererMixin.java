package es.quiros.ficcion.client.mixin;

import es.quiros.ficcion.effect.ModEffects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.WeakHashMap;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerMorphRendererMixin {
    private static final Map<AbstractClientPlayerEntity, Entity> DRUGCRAFT_FORMS = new WeakHashMap<>();

    @Inject(method = "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"), cancellable = true)
    private void ficcion$renderVanillaForm(AbstractClientPlayerEntity player, float entityYaw, float tickDelta,
                                           MatrixStack matrices, VertexConsumerProvider consumers, int light,
                                           CallbackInfo callback) {
        StatusEffectInstance form = player.getStatusEffect(ModEffects.MOB_SHIFT);
        if (form == null) {
            DRUGCRAFT_FORMS.remove(player);
            return;
        }
        EntityType<?> type = formType(MathHelper.clamp(form.getAmplifier(), 0, 15));
        Entity disguise = DRUGCRAFT_FORMS.get(player);
        if (disguise == null || disguise.getType() != type) {
            disguise = type.create(player.getWorld());
            if (disguise == null) return;
            DRUGCRAFT_FORMS.put(player, disguise);
        }
        disguise.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), player.getYaw(), player.getPitch());
        disguise.setSneaking(player.isSneaking());
        if (disguise instanceof LivingEntity living) {
            living.setHeadYaw(player.getHeadYaw());
            living.setBodyYaw(player.getBodyYaw());
        }
        EntityRenderDispatcher dispatcher = MinecraftClient.getInstance().getEntityRenderDispatcher();
        dispatcher.render(disguise, player.getX(), player.getY(), player.getZ(), player.getYaw(), tickDelta,
                matrices, consumers, light);
        callback.cancel();
    }

    private static EntityType<?> formType(int id) {
        return switch (id) {
            case 0 -> EntityType.BAT;
            case 1 -> EntityType.SPIDER;
            case 2 -> EntityType.DOLPHIN;
            case 3 -> EntityType.FOX;
            case 4 -> EntityType.BEE;
            case 5 -> EntityType.TURTLE;
            case 6 -> EntityType.CAT;
            case 7 -> EntityType.FROG;
            case 8 -> EntityType.COW;
            case 9 -> EntityType.PIG;
            case 10 -> EntityType.CHICKEN;
            case 11 -> EntityType.WOLF;
            case 12 -> EntityType.ENDERMAN;
            case 13 -> EntityType.SKELETON;
            case 14 -> EntityType.ZOMBIE;
            default -> EntityType.IRON_GOLEM;
        };
    }
}
