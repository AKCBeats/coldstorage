package com.coldstorage.client;

import com.coldstorage.menu.WaterClimatizerMenu;
import com.coldstorage.util.TimeText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class WaterClimatizerScreen extends AbstractContainerScreen<WaterClimatizerMenu> {
    public WaterClimatizerScreen(WaterClimatizerMenu menu, Inventory inventory, Component title) {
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

        int water = this.menu.getWater();
        int capacity = this.menu.getCapacity();
        float fill = capacity > 0 ? (float) ((double) water / capacity) : 0.0F;
        GuiHelper.bar(g, x + 8, y + 22, 160, 12, fill, 0xFF3F8FE8);

        g.drawString(this.font, Component.translatable("gui.coldstorage.water_amount", water, capacity),
                x + 8, y + 38, 0x404040, false);

        Component status = this.menu.isRunning()
                ? Component.translatable("gui.coldstorage.climatizer_time", TimeText.formatSeconds(this.menu.getRemainingSeconds()))
                : Component.translatable("gui.coldstorage.climatizer_off");
        g.drawString(this.font, status, x + 8, y + 49, 0x404040, false);

        g.drawString(this.font, Component.translatable("gui.coldstorage.bucket"), x + 8, y + 61, 0x404040, false);
        g.drawString(this.font, "\u2192", x + 28, y + 76, 0x404040, false); // seta entre entrada e saida
        g.drawString(this.font, Component.translatable("gui.coldstorage.consumption_mb", this.menu.getMbPerSecond()),
                x + 68, y + 76, 0x404040, false);
    }
}
