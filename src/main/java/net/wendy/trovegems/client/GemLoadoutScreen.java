    package net.wendy.trovegems.client;

    import net.wendy.trovegems.gem.GemEffects;
    import net.wendy.trovegems.gem.GemElement;
    import net.wendy.trovegems.gem.GemStatCatalog;
    import net.wendy.trovegems.gem.GemStatDef;
    import net.wendy.trovegems.menu.GemLoadoutMenu;
    import net.minecraft.client.gui.GuiGraphics;
    import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
    import net.minecraft.network.chat.Component;
    import net.minecraft.resources.ResourceLocation;
    import net.minecraft.world.entity.player.Inventory;

    import java.util.Map;

    public class GemLoadoutScreen extends AbstractContainerScreen<GemLoadoutMenu> {

            private static final int STATS_PANEL_X = 178;
        private static final int STATS_PANEL_W = 122;
        private static final int STATS_TEXT_X = STATS_PANEL_X + 6;
        private static final int STATS_Y0 = 22;
        private static final int STATS_STEP = 24;


        private static final int VALUE_GAP = 8;

        public GemLoadoutScreen(GemLoadoutMenu menu, Inventory inventory, Component title) {
            super(menu, inventory, title);
            this.imageWidth = 300;
            this.imageHeight = 210;
            this.titleLabelY = 6;
            this.inventoryLabelY = 116;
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
            graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFFFFF, false);
            graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xA0A0B0, false);

            for (GemElement element : GemElement.values()) {
                int cx = GemLoadoutMenu.COLUMN_X0 + element.ordinal() * GemLoadoutMenu.COLUMN_STEP + 8;
                graphics.drawCenteredString(font, element.displayName(), cx, 20, 0xFFFFFF);
            }

            GemEffects.Totals totals = GemEffects.compute(menu.gemStacks());

            graphics.drawString(font, Component.translatable("gui.trovegems.stats"),
                    STATS_TEXT_X, 6, 0xFFFFFF, false);

                    int valueColumnX = STATS_TEXT_X;
            for (GemStatDef def : GemStatCatalog.all().values()) {
                int w = font.width(def.displayName());
                if (STATS_TEXT_X + w + VALUE_GAP > valueColumnX) {
                    valueColumnX = STATS_TEXT_X + w + VALUE_GAP;
                }
            }

            int y = STATS_Y0;
            for (Map.Entry<ResourceLocation, GemStatDef> entry : GemStatCatalog.all().entrySet()) {
                GemStatDef def = entry.getValue();
                double value = totals.get(entry.getKey());
                int color = value > 0 ? 0x7CFC7C : 0x666677;

                String nameStr = font.plainSubstrByWidth(
                        def.displayName().getString(),
                        Math.max(1, valueColumnX - STATS_TEXT_X - VALUE_GAP));
                String valueStr = def.format(value);

                graphics.drawString(font, nameStr, STATS_TEXT_X, y, color, false);
                graphics.drawString(font, valueStr, valueColumnX, y, color, false);
                y += STATS_STEP;
            }

                    int lightY = STATS_Y0 + GemStatCatalog.all().size() * STATS_STEP + 4;
            graphics.drawString(font,
                    Component.translatable("gui.trovegems.light", totals.light()),
                    STATS_TEXT_X, lightY, 0xFFD24A, false);
        }
    }