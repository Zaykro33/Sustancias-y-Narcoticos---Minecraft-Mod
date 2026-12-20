package es.quiros.ficcion.client;

import es.quiros.ficcion.DrugcraftContent;
import es.quiros.ficcion.screen.StationScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public final class StationScreen extends HandledScreen<StationScreenHandler> {
    public StationScreen(StationScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        backgroundWidth = 202;
        backgroundHeight = 174;
        playerInventoryTitleY = 80;
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;
        context.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFF120F0D);
        context.fill(x + 1, y + 1, x + backgroundWidth - 1, y + backgroundHeight - 1, 0xFF78563C);
        context.fill(x + 3, y + 3, x + backgroundWidth - 3, y + backgroundHeight - 3, 0xFF29211B);
        context.fill(x + 5, y + 5, x + backgroundWidth - 5, y + 23, 0xFF17120F);
        context.fill(x + 5, y + 5, x + backgroundWidth - 5, y + 7, 0xFFD29A55);
        context.fill(x + 8, y + 27, x + backgroundWidth - 8, y + 72, 0xFF1A1511);
        for (int i = 0; i < 4; i++) slotFrame(context, x + 26 + i * 22, y + 38);
        slotFrame(context, x + 143, y + 38);
        slotFrame(context, x + 167, y + 38);
        context.fill(x + 119, y + 47, x + 136, y + 49, 0xFFD69D57);
        context.fill(x + 132, y + 43, x + 136, y + 47, 0xFFD69D57);
        context.fill(x + 132, y + 49, x + 136, y + 53, 0xFFD69D57);
        context.fill(x + 20, y + 67, x + 179, y + 73, 0xFF0F0B09);
        context.fill(x + 21, y + 68, x + 178, y + 72, 0xFF3A2B20);
        int width = MathHelper.clamp(handler.getProgress() * 155 / handler.getMaxProgress(), 0, 155);
        if (width > 0) context.fill(x + 22, y + 69, x + 22 + width, y + 71, 0xFFFF9C42);
        context.fill(x + 8, y + 78, x + backgroundWidth - 8, y + 79, 0xFF9C704A);
        context.fill(x + 9, y + 81, x + backgroundWidth - 9, y + 82, 0xFF15110F);
        context.drawItem(new ItemStack(DrugcraftContent.stationItem(handler.getKind())), x + 11, y + 30);
    }

    private void slotFrame(DrawContext context, int x, int y) {
        context.fill(x - 2, y - 2, x + 20, y + 20, 0xFF0F0B08);
        context.fill(x - 1, y - 1, x + 19, y + 19, 0xFFD6A66B);
        context.fill(x, y, x + 18, y + 18, 0xFF211A14);
        context.fill(x + 1, y + 1, x + 17, y + 2, 0xFF76583B);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        context.drawText(textRenderer, title, 35, 8, 0xFFF2D8B4, false);
        context.drawText(textRenderer, Text.translatable("gui.ficcion.station_subtitle"), 35, 19, 0xFFC9A77B, false);
        for (int i = 0; i < 4; i++) context.drawText(textRenderer, Text.literal("•"), 32 + i * 22, 28, 0xFFD6C4A4, false);
        context.drawText(textRenderer, Text.translatable("gui.ficcion.station_result"), 143, 28, 0xFFE8D2B5, false);
        context.drawText(textRenderer, Text.translatable(handler.getProgress() > 0
                ? "gui.ficcion.processing" : "gui.ficcion.ready"), 19, 57, 0xFFFFD78C, false);
        String percent = handler.getProgress() * 100 / handler.getMaxProgress() + "%";
        context.drawText(textRenderer, percent, 164, 57, 0xFFFFE9C5, false);
        context.drawText(textRenderer, Text.translatable("gui.ficcion.inventory"), 20, 80, 0xFFDCC5A5, false);
    }
}
