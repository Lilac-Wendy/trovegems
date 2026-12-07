package net.wendy.trovegems.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.wendy.trovegems.gem.GemData;
import net.wendy.trovegems.gem.GemElement;
import net.wendy.trovegems.gem.GemRarity;
import net.wendy.trovegems.item.GemItem;
import net.wendy.trovegems.menu.GemForgeMenu;
import net.wendy.trovegems.menu.GemForgeMenu.Status;

import java.util.Locale;
import java.util.Optional;

public class GemForgeScreen extends AbstractContainerScreen<GemForgeMenu> {

    private static final int TEXT_X = 14;
    private static final int TEXT_W = 172;
    private static final int BTN_X = 118;
    private static final int BTN_W = 72;
    private static final int LINE_HEIGHT = 9;

    private static final int INFO_Y = 88;
    private static final int SEPARATOR_Y = 130;

    private static final int WHITE_DIM = 0x9090A0;
    private static final int GREEN = 0x7CFC7C;
    private static final int RED = 0xFF6060;
    private static final int GOLD = 0xFFD24A;
    private static final int CYAN = 0x55FFFF;

    private Button upgradeButton;
    private Button convertButton;
    private Button deconstructButton;

    public GemForgeScreen(GemForgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = GemForgeMenu.IMAGE_WIDTH;
        this.imageHeight = GemForgeMenu.IMAGE_HEIGHT;
        this.titleLabelY = 6;
        this.inventoryLabelY = GemForgeMenu.INV_Y - 11;
        this.inventoryLabelX = GemForgeMenu.INV_X0;
    }

    @Override
    protected void init() {
        super.init();
        upgradeButton = addButton("gui.trovegems.upgrade", GemForgeMenu.BTN_UPGRADE, 30);
        convertButton = addButton("gui.trovegems.convert", GemForgeMenu.BTN_CONVERT, 58);
        deconstructButton = Button.builder(Component.translatable("gui.trovegems.deconstruct"),
                        b -> press(GemForgeMenu.BTN_DECONSTRUCT))
                .bounds(leftPos + BTN_X, topPos + GemForgeMenu.DECON_Y, BTN_W, 18).build();
        addRenderableWidget(deconstructButton);
        updateButtons();
    }

    private Button addButton(String key, int id, int y) {
        Button button = Button.builder(Component.translatable(key), b -> press(id))
                .bounds(leftPos + BTN_X, topPos + y, BTN_W, 18).build();
        addRenderableWidget(button);
        return button;
    }

    private void press(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    private void updateButtons() {
        if (upgradeButton == null) return;
        upgradeButton.active = menu.upgradeStatus() == Status.OK;
        convertButton.active = menu.convertStatus() == Status.OK;
        deconstructButton.active = menu.deconstructStatus() == Status.OK;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateButtons();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        PanelRenderer.panel(graphics, leftPos, topPos, imageWidth, imageHeight);
        PanelRenderer.slots(graphics, menu, leftPos, topPos);
        graphics.fill(leftPos + 10, topPos + SEPARATOR_Y,
                leftPos + imageWidth - 10, topPos + SEPARATOR_Y + 1, 0xFF3A3A48);
    }

    private void line(GuiGraphics g, String text, int y, int color) {
        String[] parts = text.split("\n", -1);
        for (int i = 0; i < parts.length; i++) {
            g.drawString(font, font.plainSubstrByWidth(parts[i], TEXT_W),
                    TEXT_X, y + i * LINE_HEIGHT, color, false);
        }
    }

    private void line(GuiGraphics g, Component text, int y, int color) {
        line(g, text.getString(), y, color);
    }

    private void label(GuiGraphics g, String key, int slotX, int slotY) {
        Component text = Component.translatable(key);
        int centerX = slotX + 8;
        g.drawCenteredString(font, text, centerX, slotY - 10, WHITE_DIM);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFFFFF, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xA0A0B0, false);

        label(graphics, "gui.trovegems.slot_gem",      GemForgeMenu.GEM_X,      GemForgeMenu.SLOT_Y);
        label(graphics, "gui.trovegems.slot_dust",     GemForgeMenu.DUST_X,     GemForgeMenu.SLOT_Y);
        label(graphics, "gui.trovegems.slot_booster",  GemForgeMenu.BOOSTER_X,  GemForgeMenu.SLOT_Y2);
        label(graphics, "gui.trovegems.slot_catalyst", GemForgeMenu.CATALYST_X, GemForgeMenu.SLOT_Y2);

        graphics.drawString(font, Component.translatable("gui.trovegems.deconstruct_title"),
                TEXT_X, GemForgeMenu.DECON_Y - 10, WHITE_DIM, false);

        renderUpgradeAndConvertInfo(graphics);
        renderDeconstructInfo(graphics);
    }

    private void renderUpgradeAndConvertInfo(GuiGraphics g) {
        ItemStack gem = menu.gemStack();
        if (!(gem.getItem() instanceof GemItem)) {
            line(g, Component.translatable("gui.trovegems.put_gem"), INFO_Y + 12, 0x777788);
            return;
        }
        GemData data = menu.gemData();
        GemElement element = ((GemItem) gem.getItem()).getElement();

        int y = INFO_Y;

        if (data.isMaxLevel()) {
            line(g, Component.translatable("gui.trovegems.max_level"), y, GOLD);
            y += LINE_HEIGHT + 3;
        } else {
            String chance = String.format(Locale.ROOT, "%.0f", menu.upgradeChance() * 100.0);
            line(g, Component.translatable("gui.trovegems.level_change", data.level(), data.level() + 1).getString()
                            + "  " + Component.translatable("gui.trovegems.chance", chance).getString(),
                    y, menu.upgradeChance() >= 1.0 ? GREEN : GOLD);
            y += LINE_HEIGHT;

            Status st = menu.upgradeStatus();
            if (st == Status.WRONG_DUST) {
                line(g, Component.translatable("gui.trovegems.wrong_dust", element.displayName().getString()),
                        y, RED);
            } else {
                int cost = menu.upgradeDustCost();
                int xp = menu.upgradeXpCost();
                boolean dustOk = menu.dustElement() == element && menu.dustCount() >= cost;
                boolean xpOk = st != Status.NOT_ENOUGH_XP;
                line(g, Component.translatable("gui.trovegems.cost_dust_xp", cost, menu.dustCount(), xp).getString(),
                        y, dustOk && xpOk ? GREEN : RED);
            }
            y += LINE_HEIGHT + 3;
        }

        GemRarity target = menu.convertTarget();
        if (target == null) {
            line(g, Component.translatable("gui.trovegems.max_rarity"), y, GOLD);
            return;
        }
        line(g, Component.translatable("gui.trovegems.rarity_change",
                data.rarity().displayName().getString(), target.displayName().getString()), y, CYAN);
        y += LINE_HEIGHT;

        Status cs = menu.convertStatus();
        if (cs == Status.WRONG_DUST) {
            line(g, Component.translatable("gui.trovegems.wrong_dust", element.displayName().getString()), y, RED);
        } else {
            String catalyst = catalystName(target);
            String text = Component.translatable("gui.trovegems.convert_cost",
                    menu.convertDustCost(), menu.convertXpCost(), menu.convertCatalystCost(), catalyst).getString();
            line(g, text, y, cs == Status.OK ? GREEN : RED);
        }
    }

    private String catalystName(GemRarity target) {
        Optional<HolderSet.Named<Item>> tag = BuiltInRegistries.ITEM.getTag(target.catalystTag());
        if (tag.isPresent()) {
            for (var holder : tag.get()) {
                return new ItemStack(holder.value()).getHoverName().getString();
            }
        }
        return Component.translatable("gui.trovegems.catalyst_generic").getString();
    }

    private void renderDeconstructInfo(GuiGraphics g) {
        ItemStack gem = menu.deconStack();
        int x = GemForgeMenu.DECON_X + 24;
        int y = GemForgeMenu.DECON_Y + 1;
        if (!(gem.getItem() instanceof GemItem item)) {
            g.drawString(font, font.plainSubstrByWidth(
                            Component.translatable("gui.trovegems.decon_hint").getString(), BTN_X - x - 4),
                    x, y + 4, 0x777788, false);
            return;
        }
        int yield = menu.deconstructYield();
        g.drawString(font, font.plainSubstrByWidth(
                        Component.translatable("gui.trovegems.decon_yield", yield).getString(), BTN_X - x - 4),
                x, y, GREEN, false);
        g.drawString(font, font.plainSubstrByWidth(
                        Component.translatable("item.trovegems." + item.getElement().getSerializedName() + "_dust")
                                .getString(), BTN_X - x - 4),
                x, y + 10, item.getElement().color() | 0xFF000000, false);
    }
}