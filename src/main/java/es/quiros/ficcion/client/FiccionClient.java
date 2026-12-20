package es.quiros.ficcion.client;

import es.quiros.ficcion.DrugcraftContent;
import es.quiros.ficcion.block.EightStageCropBlock;
import es.quiros.ficcion.block.FruitOnTreeBlock;
import es.quiros.ficcion.block.FruitSaplingBlock;
import es.quiros.ficcion.block.ModBlocks;
import es.quiros.ficcion.block.entity.MushroomPotBlockEntity;
import es.quiros.ficcion.effect.ModEffects;
import es.quiros.ficcion.screen.ModScreenHandlers;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;

public final class FiccionClient implements ClientModInitializer {
    private static final int[] WARM_COLOURS = {0xFF2600, 0xFF4B00, 0xFF8200, 0xFFC800};
    private static final int[] TRIP_COLOURS = {0xF21BBD, 0x4026FF, 0x18CDEB, 0xFFBC24};
    private static final int[] ACID_COLOURS = {0x74FF00, 0xFF00D4, 0x00F5FF, 0xFFED00, 0xFF1B1B, 0x9B20FF};

    @Override
    public void onInitializeClient() {
        DrugcraftClientInteractions.register();
        HandledScreens.register(ModScreenHandlers.CIGARETTE_TABLE, MachineScreen::new);
        HandledScreens.register(ModScreenHandlers.MIXING_TABLE, MachineScreen::new);
        HandledScreens.register(ModScreenHandlers.STATIONS, StationScreen::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(),
                DrugcraftContent.MYSTIC_FLOWER,
                DrugcraftContent.STRAWBERRY_CROP, DrugcraftContent.HOT_PEPPER_CROP,
                DrugcraftContent.BROCCOLI_CROP, DrugcraftContent.LETTUCE_CROP,
                DrugcraftContent.RADIOACTIVE_LETTUCE_CROP,
                DrugcraftContent.LEMON_SAPLING, DrugcraftContent.BANANA_SAPLING,
                DrugcraftContent.DRAGONFRUIT_SAPLING,
                DrugcraftContent.LEMON_FRUIT_BLOCK, DrugcraftContent.BANANA_FRUIT_BLOCK,
                DrugcraftContent.DRAGONFRUIT_BLOCK, ModBlocks.MUSHROOM_POT);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutoutMipped(),
                DrugcraftContent.LEMON_LEAVES, DrugcraftContent.BANANA_LEAVES,
                DrugcraftContent.DRAGONFRUIT_LEAVES);
        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null) return;
            if (client.player.hasStatusEffect(ModEffects.OVERLOAD)) drawChromaticWash(context, client, tickDelta, WARM_COLOURS, 142, 30, 1);
            if (client.player.hasStatusEffect(ModEffects.MUSHROOM_TRIP)) drawChromaticWash(context, client, tickDelta, TRIP_COLOURS, 116, 32, 3);
            if (client.player.hasStatusEffect(ModEffects.RADIOACTIVE_TRIP)) drawAcidVisual(context, client, tickDelta);
            if (client.player.hasStatusEffect(ModEffects.VISUAL_CORRUPTION)) drawCorruption(context, client, tickDelta);
            if (client.player.hasStatusEffect(ModEffects.RED_RUSH)) {
                context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), 0x28F24730);
            }
            drawMushroomGrowth(context, client);
            drawCropGrowth(context, client);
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
            context.fill(x, 0, Math.min(width, x + bandWidth), height, withAlpha(bandColour, Math.min(135, alpha / 2 + 24)));
        }
        int edgeAlpha = Math.min(116, alpha / 2 + 12);
        context.fill(0, 0, width, 3, withAlpha(palette[(paletteIndex + 2) % palette.length], edgeAlpha));
        context.fill(0, height - 3, width, height, withAlpha(palette[(paletteIndex + 1) % palette.length], edgeAlpha));
    }

    private static void drawAcidVisual(DrawContext context, MinecraftClient client, float tickDelta) {
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        float age = client.player.age + tickDelta;
        int phase = Math.floorMod((int) (age / 5), ACID_COLOURS.length);
        context.fill(0, 0, width, height, withAlpha(ACID_COLOURS[phase], 135));
        for (int i = 0; i < 26; i++) {
            int x = Math.floorMod((int) (age * (1 + i % 3) + i * 97), Math.max(1, width));
            int y = Math.floorMod((int) (age * (2 + i % 4) + i * 53), Math.max(1, height));
            int w = 8 + (i * 13 % Math.max(12, width / 3));
            int h = 2 + (i * 7 % Math.max(6, height / 12));
            int colour = ACID_COLOURS[(phase + i) % ACID_COLOURS.length];
            context.fill(x, y, Math.min(width, x + w), Math.min(height, y + h), withAlpha(colour, 112 + (i % 5) * 20));
            if (i % 4 == 0) context.fill(Math.max(0, x - h), Math.max(0, y - w / 2),
                    Math.min(width, x + h), Math.min(height, y + w / 2), withAlpha(colour, 65));
        }
    }

    private static void drawCorruption(DrawContext context, MinecraftClient client, float tickDelta) {
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        float age = client.player.age + tickDelta;
        int[] palette = {0x12FF72, 0xA600FF, 0xFF1744, 0x03D9FF};
        for (int i = 0; i < 14; i++) {
            int y = Math.floorMod((int) (age * (i % 4 + 1) + i * 47), Math.max(1, height));
            int x = Math.floorMod((int) (age * (2 + i % 3) + i * 81), Math.max(1, width));
            int stripe = Math.max(4, width / (5 + i % 6));
            context.fill(x, y, Math.min(width, x + stripe), Math.min(height, y + 2 + i % 8),
                    withAlpha(palette[i % palette.length], 105 + (i % 4) * 25));
        }
        context.fill(0, 0, width, height, 0x181EEDAA);
    }

    private static int withAlpha(int rgb, int alpha) { return ((alpha & 0xFF) << 24) | (rgb & 0x00FFFFFF); }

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
        context.drawText(client.textRenderer, Text.translatable("hud.ficcion.mushroom_growth"), x + 4, y + 4, 0xFFFFE8C8, false);
        String percentText = percent + "%";
        context.drawText(client.textRenderer, percentText, x + width - client.textRenderer.getWidth(percentText) - 4,
                y + 4, 0xFFFFCE6D, false);
        context.fill(x + 4, y + 15, x + width - 4, y + 20, 0xFF100C0A);
        int barWidth = (width - 8) * percent / 100;
        if (barWidth > 0) context.fill(x + 4, y + 15, x + 4 + barWidth, y + 20, 0xFFFF8A32);
    }

    private static void drawCropGrowth(DrawContext context, MinecraftClient client) {
        if (!(client.crosshairTarget instanceof BlockHitResult hit)) return;
        BlockState state = client.world.getBlockState(hit.getBlockPos());
        int age;
        if (state.getBlock() instanceof EightStageCropBlock) age = state.get(CropBlock.AGE);
        else if (state.getBlock() instanceof FruitSaplingBlock) age = state.get(FruitSaplingBlock.AGE);
        else if (state.getBlock() instanceof FruitOnTreeBlock) age = state.get(FruitOnTreeBlock.AGE);
        else return;
        int percent = age * 100 / 7;
        int width = 132;
        int x = (context.getScaledWindowWidth() - width) / 2;
        int y = context.getScaledWindowHeight() / 2 + 14;
        context.fill(x - 2, y - 2, x + width + 2, y + 25, 0xD91A1110);
        context.fill(x - 2, y - 2, x + width + 2, y, 0xFF85C66F);
        context.drawText(client.textRenderer, Text.translatable("hud.ficcion.crop_growth"), x + 4, y + 4, 0xFFE8F3D8, false);
        String percentText = percent + "%";
        context.drawText(client.textRenderer, percentText, x + width - client.textRenderer.getWidth(percentText) - 4,
                y + 4, 0xFFD4F59A, false);
        context.fill(x + 4, y + 15, x + width - 4, y + 20, 0xFF100C0A);
        int barWidth = (width - 8) * percent / 100;
        if (barWidth > 0) context.fill(x + 4, y + 15, x + 4 + barWidth, y + 20, 0xFF7FC649);
    }
}
