package es.quiros.ficcion.client;

import es.quiros.ficcion.item.ModItems;
import es.quiros.ficcion.screen.MachineScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public final class MachineScreen extends HandledScreen<MachineScreenHandler> {
    public MachineScreen(MachineScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        backgroundWidth = 176;
        backgroundHeight = 166;
        playerInventoryTitleY = 76;
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;

        context.fill(x, y, x + 176, y + 166, 0xFF100D0C);
        context.fill(x + 1, y + 1, x + 175, y + 165, 0xFF6B5040);
        context.fill(x + 3, y + 3, x + 173, y + 163, 0xFF29211C);

        // Cabecera y remaches decorativos.
        context.fill(x + 5, y + 5, x + 171, y + 22, 0xFF171311);
        context.fill(x + 5, y + 5, x + 171, y + 7, 0xFFD29A55);
        context.fill(x + 7, y + 21, x + 169, y + 22, 0xFF8A6342);
        context.fill(x + 8, y + 10, x + 10, y + 12, 0xFFE0AE69);
        context.fill(x + 166, y + 10, x + 168, y + 12, 0xFFE0AE69);

        // Placa de trabajo con una columna visual para la estación y otra para el proceso.
        context.fill(x + 6, y + 25, x + 170, y + 74, 0xFF171310);
        context.fill(x + 7, y + 26, x + 169, y + 73, 0xFF49372C);
        context.fill(x + 9, y + 28, x + 32, y + 71, 0xFF211A16);
        context.fill(x + 34, y + 28, x + 167, y + 71, 0xFF2C221C);
        context.fill(x + 33, y + 28, x + 34, y + 71, 0xFF9A7048);
        context.fill(x + 10, y + 30, x + 31, y + 31, 0xFFBD8D58);
        context.fill(x + 10, y + 68, x + 31, y + 69, 0xFF654833);

        // Marcos individuales para entradas y salida.
        slotFrame(context, x + 47, y + 35);
        if (handler.isMixing()) slotFrame(context, x + 77, y + 35);
        slotFrame(context, x + 137, y + 35);

        // Flecha de transformación con un canal iluminado y progreso segmentado.
        context.fill(x + 103, y + 43, x + 125, y + 45, 0xFF8D6842);
        context.fill(x + 120, y + 40, x + 125, y + 45, 0xFFB88B55);
        context.fill(x + 120, y + 45, x + 125, y + 50, 0xFFB88B55);
        context.fill(x + 104, y + 44, x + 120, y + 45, 0xFFE7B86D);

        int barX = x + 36;
        int barY = y + 66;
        int barWidth = 128;
        context.fill(barX - 1, barY - 1, barX + barWidth + 1, barY + 7, 0xFF100C0A);
        context.fill(barX, barY, barX + barWidth, barY + 6, 0xFF211812);
        int maximum = Math.max(1, handler.getMaxProgress());
        int filled = MathHelper.clamp(handler.getProgress() * (barWidth - 2) / maximum, 0, barWidth - 2);
        if (filled > 0) context.fill(barX + 1, barY + 1, barX + 1 + filled, barY + 5, 0xFFFF9A3C);
        for (int i = 1; i < 8; i++) {
            int markerX = barX + i * 16;
            context.fill(markerX, barY + 1, markerX + 1, barY + 5, 0x8A271C12);
        }
        if (handler.getProgress() > 0) {
            int dot = (int) ((System.currentTimeMillis() / 110L) % 5L);
            context.fill(barX + Math.max(1, filled - 5) + dot, barY + 1,
                    barX + Math.max(1, filled - 3) + dot, barY + 5, 0xFFFFE6A1);
        }

        // Insignia de la mesa actual.
        context.fill(x + 12, y + 35, x + 29, y + 52, 0xFF15100D);
        context.drawItem((handler.isMixing() ? ModItems.MIXING_TABLE : ModItems.CIGARETTE_TABLE).getDefaultStack(), x + 12, y + 35);
        context.fill(x + 14, y + 56, x + 27, y + 57, 0xFFB58A5B);
        context.fill(x + 14, y + 60, x + 27, y + 61, 0xFF70523B);

        // Separadores y remaches del panel de inventario.
        context.fill(x + 7, y + 75, x + 169, y + 76, 0xFF8A6547);
        context.fill(x + 7, y + 77, x + 169, y + 78, 0xFF171310);
    }

    private void slotFrame(DrawContext context, int x, int y) {
        context.fill(x - 2, y - 2, x + 20, y + 20, 0xFF17110D);
        context.fill(x - 1, y - 1, x + 19, y + 19, 0xFFD3A267);
        context.fill(x, y, x + 18, y + 18, 0xFF211914);
        context.fill(x + 1, y + 1, x + 17, y + 2, 0xFF6D5038);
    }

    private void drawCenteredText(DrawContext context, Text text, int centerX, int y, int color) {
        context.drawText(textRenderer, text, centerX - textRenderer.getWidth(text) / 2, y, color, false);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        context.drawText(textRenderer, title, 14, 8, 0xFFF2D8B4, false);
        context.drawText(textRenderer, Text.translatable("gui.ficcion.subtitle"), 14, 20, 0xFFC9A77B, false);
        Text inputLabel = Text.translatable(handler.isMixing()
                ? "gui.ficcion.input_berries" : "gui.ficcion.input_mushroom");
        drawCenteredText(context, inputLabel, 56, 27, 0xFFE8D2B5);
        if (handler.isMixing()) {
            drawCenteredText(context, Text.translatable("gui.ficcion.additive"), 86, 27, 0xFFD7C4A4);
        }
        drawCenteredText(context, Text.translatable("gui.ficcion.output"), 146, 27, 0xFFE8D2B5);

        String stateKey = handler.getProgress() > 0 ? "gui.ficcion.processing" : "gui.ficcion.ready";
        Text status = Text.translatable(stateKey);
        context.drawText(textRenderer, status, 37, 56, 0xFFFFD78C, false);
        String progress = String.format("%d%%", handler.getProgress() * 100 / Math.max(1, handler.getMaxProgress()));
        context.drawText(textRenderer, progress, 145, 56, 0xFFFFE9C5, false);
        context.drawText(textRenderer, Text.translatable("gui.ficcion.inventory"), 8, 76, 0xFFDCC5A5, false);
    }
}
