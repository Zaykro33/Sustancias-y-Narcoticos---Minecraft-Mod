package es.quiros.ficcion.client;

import es.quiros.ficcion.effect.ModEffects;
import es.quiros.ficcion.screen.ModScreenHandlers;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.MinecraftClient;

public final class FiccionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HandledScreens.register(ModScreenHandlers.CIGARETTE_TABLE, MachineScreen::new);
        HandledScreens.register(ModScreenHandlers.MIXING_TABLE, MachineScreen::new);
        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || !client.player.hasStatusEffect(ModEffects.OVERLOAD)) return;
            float wave = (float) Math.sin((client.player.age + tickDelta) * 0.18f);
            int alpha = 24 + (int) ((wave + 1.0f) * 12.0f);
            int colour = (alpha << 24) | 0x00C22A;
            context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), colour);
            if ((client.player.age / 6) % 2 == 0) {
                context.fill(0, 0, context.getScaledWindowWidth(), 3, 0x45FF4AD8);
                context.fill(0, context.getScaledWindowHeight() - 3, context.getScaledWindowWidth(),
                        context.getScaledWindowHeight(), 0x4544F0CE);
            }
        });
    }
}
