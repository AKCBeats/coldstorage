package com.coldstorage.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** Desenha a interface por codigo (sem textura de GUI), no estilo do vanilla. */
public final class GuiHelper {
    private GuiHelper() {}

    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF000000);                 // contorno
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFFFFFFF); // brilho
        g.fill(x + 3, y + 3, x + w - 1, y + h - 1, 0xFF555555); // sombra
        g.fill(x + 3, y + 3, x + w - 3, y + h - 3, 0xFFC6C6C6); // miolo
    }

    public static void slot(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFFFFFFFF);
        g.fill(x - 1, y - 1, x + 16, y + 16, 0xFF373737);
        g.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
    }

    public static void slots(GuiGraphics g, AbstractContainerMenu menu, int originX, int originY) {
        for (Slot s : menu.slots) {
            slot(g, originX + s.x, originY + s.y);
        }
    }

    public static void bar(GuiGraphics g, int x, int y, int w, int h, float fill, int color) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF373737);
        g.fill(x, y, x + w, y + h, 0xFF1B1B1B);
        int fw = (int) (w * Mth.clamp(fill, 0.0F, 1.0F));
        if (fw > 0) {
            g.fill(x, y, x + fw, y + h, color);
            g.fill(x, y, x + fw, y + 2, 0x55FFFFFF); // reflexo no topo
        }
    }
}
