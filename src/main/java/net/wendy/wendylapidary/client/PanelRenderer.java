package net.wendy.wendylapidary.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.wendy.wendylapidary.menu.GemSlot;

final class PanelRenderer {
    private PanelRenderer() {}

    static final int FRAME = 0xCC4A236B;
    static final int BG = 0xD9160B22;
    static final int BG_LIGHT = 0x66D4AF37;
    static final int SLOT_BG = 0xB8211133;
    static final int SLOT_FRAME_DEFAULT = 0xCC6B3896;
    static final int SLOT_EMPTY_ALPHA = 0x66000000;

    static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, FRAME);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, BG);
        g.fill(x + 2, y + 2, x + w - 2, y + 3, BG_LIGHT);
    }

    static void slots(GuiGraphics g, AbstractContainerMenu menu, int left, int top) {
        for (Slot slot : menu.slots) {
            int sx = left + slot.x - 1;
            int sy = top + slot.y - 1;

            int frame = SLOT_FRAME_DEFAULT;
            if (slot instanceof GemSlot gemSlot) {
                frame = 0xCC000000 | (gemSlot.element().color() & 0x00FFFFFF);
            }

            g.fill(sx, sy, sx + 18, sy + 18, frame);
            g.fill(sx + 1, sy + 1, sx + 17, sy + 17, SLOT_BG);

            if (slot instanceof GemSlot gemSlot && !slot.hasItem()) {
                int tint = SLOT_EMPTY_ALPHA | (gemSlot.element().color() & 0x00FFFFFF);
                int inset = gemSlot.size().slotsPerElement() == 1 ? 4 : 6;
                g.fill(sx + inset, sy + inset, sx + 18 - inset, sy + 18 - inset, tint);
            }
        }
    }
}