package net.wendy.wendylapidary.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.wendy.wendylapidary.gem.GemEffects;
import net.wendy.wendylapidary.gem.GemElement;
import net.wendy.wendylapidary.gem.GemStatCatalog;
import net.wendy.wendylapidary.gem.GemStatDef;
import net.wendy.wendylapidary.menu.GemLoadoutMenu;

import java.util.ArrayList;
import java.util.List;

public class GemLoadoutScreen extends AbstractContainerScreen<GemLoadoutMenu> {

    private record Palette(
            int textPrimary,
            int textMuted,
            int elementHeader,
            int statActive,
            int statInactive,
            int lightFooter,
            int scrollbarTrack,
            int scrollbarThumb
    ) {
        static final Palette DARK_DEFAULT = new Palette(
                0xFFFFFF,
                0xA3A3A3,
                0xFFFFFF,
                0xA5E9A5,
                0x666677,
                0xFE8125,
                0x0B0A10,                0x9090A0       );
    }

    private static final Palette PALETTE = Palette.DARK_DEFAULT;

    private static final int STATS_PANEL_X = 178;
    private static final int STATS_PANEL_W = 122;
    private static final int STATS_TEXT_X = STATS_PANEL_X + 6;
    private static final int STATS_Y0 = 22;
    private static final int STATS_STEP = 14;
    private static final int LIGHT_FOOTER_HEIGHT = 14;
    private static final int SCROLLBAR_W = 4;
    private static final int SCROLLBAR_MARGIN = 4;
    private static final int SCROLL_STEP = STATS_STEP;

    private static final int VALUE_GAP = 8;

    private double scrollOffset = 0.0;
    private int maxScroll = 0;

    public GemLoadoutScreen(GemLoadoutMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 300;
        this.imageHeight = 210;
        this.titleLabelY = 6;
        this.inventoryLabelY = 116;
    }

    private int listTop() {
        return STATS_Y0;
    }

    private int listBottom() {
        return imageHeight - LIGHT_FOOTER_HEIGHT - 6;
    }

    private int listHeight() {
        return Math.max(1, listBottom() - listTop());
    }

    private int contentHeight(int statCount) {
        return statCount * STATS_STEP;
    }

    private void updateScrollBounds(int statCount) {
        int totalHeight = contentHeight(statCount);
        this.maxScroll = Math.max(0, totalHeight - listHeight());
        this.scrollOffset = Mth.clamp(this.scrollOffset, 0.0, this.maxScroll);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int panelLeft = leftPos + STATS_PANEL_X;
        int panelRight = leftPos + imageWidth;
        int panelTop = topPos + listTop();
        int panelBottom = topPos + listBottom();

        if (mouseX >= panelLeft && mouseX <= panelRight && mouseY >= panelTop && mouseY <= panelBottom && maxScroll > 0) {
            scrollOffset = Mth.clamp(scrollOffset - scrollY * SCROLL_STEP, 0.0, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        PanelRenderer.panel(graphics, leftPos, topPos, 176, imageHeight);
        PanelRenderer.panel(graphics, leftPos + STATS_PANEL_X, topPos,
                imageWidth - STATS_PANEL_X, imageHeight);
        PanelRenderer.slots(graphics, menu, leftPos, topPos);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        Palette colors = PALETTE;

        graphics.drawString(font, title, titleLabelX, titleLabelY, colors.textPrimary(), false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, colors.textMuted(), false);

        for (GemElement element : GemElement.values()) {
            int cx = GemLoadoutMenu.COLUMN_X0 + element.ordinal() * GemLoadoutMenu.COLUMN_STEP + 8;
            graphics.drawCenteredString(font, element.displayName(), cx, 20, colors.elementHeader());
        }

        GemEffects.Totals totals = GemEffects.compute(menu.gemStacks());
        List<ResourceLocation> statIds = new ArrayList<>(GemStatCatalog.all().keySet());
        updateScrollBounds(statIds.size());

        graphics.drawString(font, Component.translatable("gui.wendylapidary.stats"),
                STATS_TEXT_X, 6, colors.textPrimary(), false);

        boolean hasScrollbar = maxScroll > 0;
        int scrollbarX = STATS_PANEL_X + STATS_PANEL_W - SCROLLBAR_MARGIN - SCROLLBAR_W;
        int textAreaRight = hasScrollbar ? (scrollbarX - 3) : (STATS_PANEL_X + STATS_PANEL_W - 6);

        int valueColumnX = STATS_TEXT_X;
        for (GemStatDef def : GemStatCatalog.all().values()) {
            int w = font.width(def.displayName());
            if (STATS_TEXT_X + w + VALUE_GAP > valueColumnX) {
                valueColumnX = STATS_TEXT_X + w + VALUE_GAP;
            }
        }
        int maxValueColStart = textAreaRight - 36;
        if (valueColumnX > maxValueColStart) {
            valueColumnX = Math.max(STATS_TEXT_X + 24, maxValueColStart);
        }

        int scissorLeft = leftPos + STATS_TEXT_X;
        int scissorTop = topPos + listTop();
        int scissorRight = leftPos + textAreaRight + 1;
        int scissorBottom = topPos + listBottom();

        graphics.enableScissor(scissorLeft, scissorTop, scissorRight, scissorBottom);

        int y = listTop() - (int) Math.round(scrollOffset);
        for (ResourceLocation statId : statIds) {
            GemStatDef def = GemStatCatalog.get(statId);
            if (def == null) continue;
            double value = totals.get(statId);
            int color = value > 0 ? colors.statActive() : colors.statInactive();

            String nameStr = font.plainSubstrByWidth(
                    def.displayName().getString(),
                    Math.max(1, valueColumnX - STATS_TEXT_X - VALUE_GAP));
            String valueStr = def.format(value);

            graphics.drawString(font, nameStr, STATS_TEXT_X, y, color, false);
            graphics.drawString(font, valueStr, valueColumnX, y, color, false);
            y += STATS_STEP;
        }

        graphics.disableScissor();

        if (hasScrollbar) {
            int trackTop = listTop();
            int trackHeight = listHeight();
            graphics.fill(scrollbarX, trackTop, scrollbarX + SCROLLBAR_W, trackTop + trackHeight, colors.scrollbarTrack());

            int thumbHeight = Math.max(14, (int) ((trackHeight / (double) contentHeight(statIds.size())) * trackHeight));
            thumbHeight = Math.min(thumbHeight, trackHeight);
            int thumbTravel = Math.max(0, trackHeight - thumbHeight);
            int thumbY = trackTop + (int) Math.round((scrollOffset / maxScroll) * thumbTravel);
            graphics.fill(scrollbarX, thumbY, scrollbarX + SCROLLBAR_W, thumbY + thumbHeight, colors.scrollbarThumb());
        }

        int lightY = imageHeight - LIGHT_FOOTER_HEIGHT;
        graphics.drawString(font,
                Component.translatable("gui.wendylapidary.light", totals.light()),
                STATS_TEXT_X, lightY, colors.lightFooter(), false);
    }
}