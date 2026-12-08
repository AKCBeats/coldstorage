package com.coldstorage.client;

import com.coldstorage.menu.FridgeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class FridgeScreen extends AbstractContainerScreen<FridgeMenu> {
    public FridgeScreen(FridgeMenu menu, Inventory inventory, Component title) {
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

        int energy = this.menu.getEnergy();
        int capacity = this.menu.getCapacity();
        float fill = capacity > 0 ? (float) ((double) energy / capacity) : 0.0F;
        GuiHelper.bar(g, x + 8, y + 22, 160, 12, fill, 0xFFE53935);

        g.drawString(this.font, Component.translatable("gui.coldstorage.energy", energy, capacity),
                x + 8, y + 38, 0x404040, false);

        Component status = Component.translatable(this.menu.isCold()
                ? "gui.coldstorage.fridge_on" : "gui.coldstorage.fridge_off");
        g.drawString(this.font, status, x + this.imageWidth - 8 - this.font.width(status), y + 6, 0x404040, false);
    }
}
