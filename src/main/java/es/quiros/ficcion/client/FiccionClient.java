package es.quiros.ficcion.client;

import es.quiros.ficcion.block.entity.MushroomPotBlockEntity;
import es.quiros.ficcion.effect.ModEffects;
import es.quiros.ficcion.screen.ModScreenHandlers;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;

public final class FiccionClient implements ClientModInitializer {
    private static final int[] WARM_COLOURS = {0xFF2600, 0xFF4B00, 0xFF8200, 0xFFC800};
    private static final int[] TRIP_COLOURS = {0xF21BBD, 0x4026FF, 0x18CDEB, 0xFFBC24};

    @Override
    public void onInitializeClient() {
        HandledScreens.register(ModScreenHandlers.CIGARETTE_TABLE, MachineScreen::new);
        HandledScreens.register(ModScreenHandlers.MIXING_TABLE, MachineScreen::new);
        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null) return;

            if (client.player.hasStatusEffect(ModEffects.OVERLOAD)) {
                drawChromaticWash(context, client, tickDelta, WARM_COLOURS, 142, 30, 1);
            }
            if (client.player.hasStatusEffect(ModEffects.MUSHROOM_TRIP)) {
                drawChromaticWash(context, client, tickDelta, TRIP_COLOURS, 116, 32, 3);
            }
            drawMushroomGrowth(context, client);
        });
    }

    private static void drawChromaticWash(DrawContext context, MinecraftClient client, float tickDelta,
                                           int[] palette, int baseAlpha, int pulse, int speed) {
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        float age = client.player.age + tickDelta;
        int paletteIndex = Math.floorMod((int) (age / 11.0f), palette.length);
        float wave = (float) Math.sin(age * 0.045f);
        int alpha = Math.min(190, Math.max(80, baseAlpha + (int) (wave * pulse)));
        context.fill(0, 0, width, height, withAlpha(palette[paletteIndex], alpha));

        int bandWidth = Math.max(10, width / 13);
        for (int i = 0; i < 4; i++) {
            int x = Math.floorMod((int) (age * speed + i * (width / 4.0)), Math.max(1, width));
            int bandColour = palette[(paletteIndex + i + 1) % palette.length];
            int bandAlpha = Math.min(135, alpha / 2 + 24);
            context.fill(x, 0, Math.min(width, x + bandWidth), height, withAlpha(bandColour, bandAlpha));
        }

        int edgeAlpha = Math.min(116, alpha / 2 + 12);
        context.fill(0, 0, width, 3, withAlpha(palette[(paletteIndex + 2) % palette.length], edgeAlpha));
        context.fill(0, height - 3, width, height,
                withAlpha(palette[(paletteIndex + 1) % palette.length], edgeAlpha));
    }

    private static int withAlpha(int rgb, int alpha) {
        return ((alpha & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }

    private static void drawMushroomGrowth(DrawContext context, MinecraftClient client) {
        if (!(client.crosshairTarget instanceof BlockHitResult hit)
                || !(client.world.getBlockEntity(hit.getBlockPos()) instanceof MushroomPotBlockEntity pot)
                || !pot.hasPlant()) return;

        int width = 132;
        int x = (context.getScaledWindowWidth() - width) / 2;
        int y = context.getScaledWindowHeight() / 2 + 14;
        int percent = pot.getGrowthPercent();
        context.fill(x - 2, y - 2, x + width + 2, y + 25, 0xD91A1110);
        context.fill(x - 2, y - 2, x + width + 2, y, 0xFFFFB653);
        context.drawText(client.textRenderer, Text.translatable("hud.ficcion.mushroom_growth"),
                x + 4, y + 4, 0xFFFFE8C8, false);
        String percentText = percent + "%";
        context.drawText(client.textRenderer, percentText,
                x + width - client.textRenderer.getWidth(percentText) - 4, y + 4, 0xFFFFCE6D, false);
        context.fill(x + 4, y + 15, x + width - 4, y + 20, 0xFF100C0A);
        int barWidth = (width - 8) * percent / 100;
        if (barWidth > 0) context.fill(x + 4, y + 15, x + 4 + barWidth, y + 20, 0xFFFF8A32);
    }
}
