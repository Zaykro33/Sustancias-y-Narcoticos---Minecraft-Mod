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
        playerInventoryTitleY = 74;
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;
        context.fill(x, y, x + 176, y + 166, 0xFF201B1A);
        context.fill(x + 2, y + 2, x + 174, y + 164, 0xFF44332B);
        context.fill(x + 4, y + 4, x + 172, y + 20, 0xFF241E1C);
        context.fill(x + 6, y + 24, x + 170, y + 76, 0xFF594237);
        context.fill(x + 6, y + 78, x + 170, y + 160, 0xFF332923);
        context.fill(x + 6, y + 82, x + 170, y + 136, 0xFF221E1C);

        // Ranuras con marco propio, para que se distingan de la cuadrícula normal del inventario.
        slotFrame(context, x + 46, y + 34);
        if (handler.isMixing()) slotFrame(context, x + 76, y + 34);
        slotFrame(context, x + 136, y + 34);

        // Flecha y progreso animados; la animación funciona también mientras el servidor sincroniza el contador.
        context.fill(x + 103, y + 42, x + 126, y + 44, 0xFFB69562);
        context.fill(x + 121, y + 39, x + 126, y + 44, 0xFFB69562);
        context.fill(x + 121, y + 44, x + 126, y + 49, 0xFFB69562);
        int barX = x + 35;
        int barY = y + 68;
        context.fill(barX, barY, barX + 106, barY + 6, 0xFF171412);
        int maximum = handler.getMaxProgress();
        int filled = MathHelper.clamp(handler.getProgress() * 104 / maximum, 0, 104);
        if (filled > 0) context.fill(barX + 1, barY + 1, barX + 1 + filled, barY + 5, 0xFFFFBD5B);
        if (handler.getProgress() > 0) {
            int dot = (int) ((System.currentTimeMillis() / 140L) % 4L);
            context.fill(barX + Math.max(1, filled - 5) + dot, barY + 1, barX + Math.max(1, filled - 3) + dot, barY + 5, 0xFFFFE9A7);
        }

        // El objeto de la mesa aparece en el panel para reforzar que cada menú pertenece a una estación propia.
        context.drawItem((handler.isMixing() ? ModItems.MIXING_TABLE : ModItems.CIGARETTE_TABLE).getDefaultStack(), x + 11, y + 30);
    }

    private void slotFrame(DrawContext context, int x, int y) {
        context.fill(x, y, x + 18, y + 18, 0xFF151210);
        context.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8A6B51);
        context.fill(x + 2, y + 2, x + 16, y + 16, 0xFF30251F);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        context.drawText(textRenderer, title, 8, 6, 0xF5DFC0, false);
        context.drawText(textRenderer, Text.translatable("gui.ficcion.input"), 7, 42, 0xE8D5B5, false);
        if (handler.isMixing()) {
            context.drawText(textRenderer, Text.translatable("gui.ficcion.additive"), 75, 57, 0xD7C4A4, false);
        }
        String stateKey = handler.getProgress() > 0 ? "gui.ficcion.processing" : "gui.ficcion.ready";
        Text status = Text.translatable(stateKey);
        String time = String.format("%d%%", handler.getProgress() * 100 / handler.getMaxProgress());
        int statusWidth = textRenderer.getWidth(status);
        context.drawText(textRenderer, status, (176 - statusWidth) / 2, 56, 0xF2D7AA, false);
        context.drawText(textRenderer, time, 151, 58, 0xF2D7AA, false);
        context.drawText(textRenderer, Text.translatable("gui.ficcion.output"), 137, 57, 0xD7C4A4, false);
    }
}
