package net.wendy.wendylapidary.menu;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.wendy.wendylapidary.gem.GemBalance;
import net.wendy.wendylapidary.gem.GemData;
import net.wendy.wendylapidary.gem.GemElement;
import net.wendy.wendylapidary.gem.GemRarity;
import net.wendy.wendylapidary.gem.GemXp;
import net.wendy.wendylapidary.item.ElementDustItem;
import net.wendy.wendylapidary.item.GemItem;
import net.wendy.wendylapidary.registry.ModBlocks;
import net.wendy.wendylapidary.registry.ModItems;
import net.wendy.wendylapidary.registry.ModMenus;

public class GemForgeMenu extends AbstractContainerMenu {

    public static final int GEM_SLOT = 0;
    public static final int DUST_SLOT = 1;
    public static final int BOOSTER_SLOT = 2;
    public static final int CATALYST_SLOT = 3;
    public static final int DECON_SLOT = 4;
    private static final int INPUT_SLOTS = 5;

    public static final int BTN_UPGRADE = 0;
    public static final int BTN_DECONSTRUCT = 1;
    public static final int BTN_CONVERT = 2;

    public static final int IMAGE_WIDTH = 200;
    public static final int IMAGE_HEIGHT = 262;

    public static final int GEM_X = 14;
    public static final int DUST_X = 80;
    public static final int BOOSTER_X = 14;
    public static final int CATALYST_X = 80;

    public static final int SLOT_Y = 26;
    public static final int SLOT_Y2 = 54;

    public static final int DECON_X = 14;
    public static final int DECON_Y = 142;

    public static final int INV_X0 = 19;
    public static final int INV_Y = 176;
    public static final int HOTBAR_Y = 234;

    public enum Status {
        OK,
        NO_GEM,
        MAX_LEVEL,
        MAX_RARITY,
        WRONG_DUST,
        NOT_ENOUGH_DUST,
        NOT_ENOUGH_XP,
        NO_CATALYST,
        NOT_ENOUGH_CATALYST
    }

    private final Container input = new SimpleContainer(INPUT_SLOTS);
    private final ContainerLevelAccess access;
    private final Player player;

    public GemForgeMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public GemForgeMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.GEM_FORGE.get(), containerId);
        this.access = access;
        this.player = inventory.player;

        addSlot(new Slot(input, GEM_SLOT, GEM_X, SLOT_Y) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.getItem() instanceof GemItem; }
            @Override public int getMaxStackSize() { return 1; }
        });
        addSlot(new Slot(input, DUST_SLOT, DUST_X, SLOT_Y) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.getItem() instanceof ElementDustItem; }
        });
        addSlot(new Slot(input, BOOSTER_SLOT, BOOSTER_X, SLOT_Y2) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(ModItems.GEM_BOOSTER.get()); }
        });
        addSlot(new Slot(input, CATALYST_SLOT, CATALYST_X, SLOT_Y2) {
            @Override public boolean mayPlace(ItemStack stack) { return isCatalyst(stack); }
        });
        addSlot(new Slot(input, DECON_SLOT, DECON_X, DECON_Y) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.getItem() instanceof GemItem; }
            @Override public int getMaxStackSize() { return 1; }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, INV_X0 + col * 18, INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, INV_X0 + col * 18, HOTBAR_Y));
        }
    }

    public static boolean isCatalyst(ItemStack stack) {
        for (GemRarity rarity : GemRarity.values()) {
            if (stack.is(rarity.catalystTag())) return true;
        }
        return false;
    }

    public ItemStack gemStack() { return slots.get(GEM_SLOT).getItem(); }
    public ItemStack dustStack() { return slots.get(DUST_SLOT).getItem(); }
    public ItemStack catalystStack() { return slots.get(CATALYST_SLOT).getItem(); }
    public ItemStack deconStack() { return slots.get(DECON_SLOT).getItem(); }
    public int dustCount() { return dustStack().getCount(); }
    public boolean hasBooster() { return !slots.get(BOOSTER_SLOT).getItem().isEmpty(); }

    public GemElement dustElement() {
        return dustStack().getItem() instanceof ElementDustItem dust ? dust.getElement() : null;
    }

    public GemItem gemItem() {
        return gemStack().getItem() instanceof GemItem item ? item : null;
    }

    public GemData gemData() { return GemItem.getData(gemStack()); }
    public int playerXp() { return GemXp.totalPoints(player); }

    public int upgradeDustCost() {
        GemItem item = gemItem();
        if (item == null) return 0;
        GemData data = gemData();
        if (data.isMaxLevel()) return 0;
        return GemBalance.dustCost(item.getSize(), data.rarity(), data.level());
    }

    public int upgradeXpCost() {
        GemItem item = gemItem();
        if (item == null) return 0;
        GemData data = gemData();
        if (data.isMaxLevel()) return 0;
        return GemBalance.xpCost(item.getSize(), data.rarity(), data.level());
    }

    public double upgradeChance() {
        if (gemItem() == null) return 0.0;
        return GemBalance.successChance(gemData().level(), hasBooster());
    }

    public Status upgradeStatus() {
        GemItem item = gemItem();
        if (item == null) return Status.NO_GEM;
        if (gemData().isMaxLevel()) return Status.MAX_LEVEL;
        if (dustElement() != item.getElement()) {
            return dustStack().isEmpty() ? Status.NOT_ENOUGH_DUST : Status.WRONG_DUST;
        }
        if (dustCount() < upgradeDustCost()) return Status.NOT_ENOUGH_DUST;
        if (!GemXp.has(player, upgradeXpCost())) return Status.NOT_ENOUGH_XP;
        return Status.OK;
    }

    public GemRarity convertTarget() {
        if (gemItem() == null) return null;
        return gemData().rarity().next();
    }

    public int convertDustCost() {
        GemRarity target = convertTarget();
        return target == null ? 0 : GemBalance.convertDust(gemItem().getSize(), target);
    }

    public int convertXpCost() {
        GemRarity target = convertTarget();
        return target == null ? 0 : GemBalance.convertXp(gemItem().getSize(), target);
    }

    public int convertCatalystCost() {
        GemRarity target = convertTarget();
        return target == null ? 0 : GemBalance.catalystCount(target);
    }

    public Status convertStatus() {
        GemItem item = gemItem();
        if (item == null) return Status.NO_GEM;
        GemRarity target = convertTarget();
        if (target == null) return Status.MAX_RARITY;
        if (dustElement() != item.getElement()) {
            return dustStack().isEmpty() ? Status.NOT_ENOUGH_DUST : Status.WRONG_DUST;
        }
        if (dustCount() < convertDustCost()) return Status.NOT_ENOUGH_DUST;
        if (!GemXp.has(player, convertXpCost())) return Status.NOT_ENOUGH_XP;
        ItemStack catalyst = catalystStack();
        if (catalyst.isEmpty() || !catalyst.is(target.catalystTag())) return Status.NO_CATALYST;
        if (catalyst.getCount() < convertCatalystCost()) return Status.NOT_ENOUGH_CATALYST;
        return Status.OK;
    }

    public GemItem deconItem() {
        return deconStack().getItem() instanceof GemItem item ? item : null;
    }

    public int deconstructYield() {
        GemItem item = deconItem();
        if (item == null) return 0;
        GemData data = GemItem.getData(deconStack());
        return GemBalance.deconstructYield(item.getSize(), data.rarity(), data.level());
    }

    public Status deconstructStatus() {
        return deconItem() == null ? Status.NO_GEM : Status.OK;
    }

    @Override
    public boolean clickMenuButton(Player clicker, int id) {
        boolean done = switch (id) {
            case BTN_UPGRADE -> doUpgrade(clicker);
            case BTN_DECONSTRUCT -> doDeconstruct(clicker);
            case BTN_CONVERT -> doConvert(clicker);
            default -> false;
        };
        if (done) {
            input.setChanged();
            broadcastChanges();
        }
        return done;
    }

    private boolean doUpgrade(Player clicker) {
        if (upgradeStatus() != Status.OK) return false;

        ItemStack gem = gemStack();
        GemItem item = (GemItem) gem.getItem();
        GemData data = GemItem.getData(gem);

        boolean boosted = hasBooster();
        double chance = GemBalance.successChance(data.level(), boosted);

        input.removeItem(DUST_SLOT, upgradeDustCost());
        if (boosted) input.removeItem(BOOSTER_SLOT, 1);
        GemXp.spend(clicker, upgradeXpCost());

        boolean success = clicker.getRandom().nextDouble() < chance;
        if (success) {
            GemData upgraded = data.levelUp(item.getElement(), item.getSize(), clicker.getRandom());
            GemItem.applyData(gem, upgraded);
            clicker.displayClientMessage(
                    Component.translatable("message.wendylapidary.upgrade_success", upgraded.level()), true);
        } else {
            clicker.displayClientMessage(Component.translatable("message.wendylapidary.upgrade_fail"), true);
        }
        playSound(success);
        return true;
    }

    private boolean doDeconstruct(Player clicker) {
        GemItem item = deconItem();
        if (item == null) return false;

        int yield = deconstructYield();
        input.setItem(DECON_SLOT, ItemStack.EMPTY);

        Item dustItem = ModItems.dust(item.getElement()).get();
        int perStack = new ItemStack(dustItem).getMaxStackSize();
        int remaining = yield;
        while (remaining > 0) {
            int n = Math.min(remaining, perStack);
            clicker.getInventory().placeItemBackInInventory(new ItemStack(dustItem, n));
            remaining -= n;
        }

        clicker.displayClientMessage(Component.translatable("message.wendylapidary.deconstructed",
                yield, item.getElement().displayName()), true);
        playSound(true);
        return true;
    }

    private boolean doConvert(Player clicker) {
        if (convertStatus() != Status.OK) return false;

        ItemStack gem = gemStack();
        GemItem item = (GemItem) gem.getItem();
        GemData data = GemItem.getData(gem);
        GemRarity target = data.rarity().next();

        input.removeItem(DUST_SLOT, convertDustCost());
        input.removeItem(CATALYST_SLOT, convertCatalystCost());
        GemXp.spend(clicker, convertXpCost());

        GemItem.applyData(gem, data.withRarity(target, item.getSize()));
        clicker.displayClientMessage(
                Component.translatable("message.wendylapidary.converted", target.displayName()), true);
        playSound(true);
        return true;
    }

    private void playSound(boolean success) {
        access.execute((level, pos) -> level.playSound(null, pos,
                success ? SoundEvents.PLAYER_LEVELUP : SoundEvents.ANVIL_LAND,
                SoundSource.BLOCKS, 0.8F, success ? 1.2F : 0.8F));
    }

    @Override
    public ItemStack quickMoveStack(Player clicker, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            int total = slots.size();
            int invEnd = INPUT_SLOTS + 27;
            if (index < INPUT_SLOTS) {
                if (!moveItemStackTo(stack, INPUT_SLOTS, total, true)) return ItemStack.EMPTY;
            } else if (stack.getItem() instanceof GemItem) {
                if (!moveItemStackTo(stack, GEM_SLOT, GEM_SLOT + 1, false)
                        && !moveItemStackTo(stack, DECON_SLOT, DECON_SLOT + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (stack.getItem() instanceof ElementDustItem) {
                if (!moveItemStackTo(stack, DUST_SLOT, DUST_SLOT + 1, false)) return ItemStack.EMPTY;
            } else if (stack.is(ModItems.GEM_BOOSTER.get())) {
                if (!moveItemStackTo(stack, BOOSTER_SLOT, BOOSTER_SLOT + 1, false)) return ItemStack.EMPTY;
            } else if (isCatalyst(stack)) {
                if (!moveItemStackTo(stack, CATALYST_SLOT, CATALYST_SLOT + 1, false)) return ItemStack.EMPTY;
            } else if (index < invEnd) {
                if (!moveItemStackTo(stack, invEnd, total, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, INPUT_SLOTS, invEnd, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return copy;
    }

    @Override
    public void removed(Player closer) {
        super.removed(closer);
        access.execute((level, pos) -> clearContainer(closer, input));
    }

    @Override
    public boolean stillValid(Player checker) {
        return stillValid(access, checker, ModBlocks.GEM_FORGE.get());
    }
}