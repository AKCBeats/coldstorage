package com.coldstorage.client;

import com.coldstorage.menu.CoolerBoxMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class CoolerBoxScreen extends AbstractContainerScreen<CoolerBoxMenu> {
    public CoolerBoxScreen(CoolerBoxMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = menu.getImageHeight();
        this.inventoryLabelY = menu.getPlayerInvY() - 11;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        GuiHelper.panel(g, x, y, this.imageWidth, this.imageHeight);
        GuiHelper.slots(g, this.menu, x, y);

        // "Tanque" do liquido (gelo derretido)
        GuiHelper.bar(g, x + 34, y + 22, 134, 12, this.menu.getFillPermille() / 1000.0F, 0xFF4FC3F7);

        Component status;
        if (this.menu.isCold()) {
            status = Component.translatable("gui.coldstorage.cold_left", formatTime(this.menu.getColdSeconds()));
        } else {
            status = Component.translatable("gui.coldstorage.no_ice");
        }
        g.drawString(this.font, status, x + 34, y + 38, 0x404040, false);
    }

    private static String formatTime(int totalSeconds) {
        int h = totalSeconds / 3600;
        int m = (totalSeconds % 3600) / 60;
        int s = totalSeconds % 60;
        if (h > 0) return String.format("%dh %02dmin", h, m);
        return String.format("%dmin %02ds", m, s);
    }
}
