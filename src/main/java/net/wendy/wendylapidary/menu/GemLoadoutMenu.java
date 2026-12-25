package net.wendy.wendylapidary.menu;

import net.wendy.wendylapidary.gem.GemElement;
import net.wendy.wendylapidary.gem.GemLoadout;
import net.wendy.wendylapidary.gem.GemSize;
import net.wendy.wendylapidary.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;


public class GemLoadoutMenu extends AbstractContainerMenu {

    public static final int GEM_SLOTS = GemLoadout.SIZE;

        public static final int COLUMN_X0 = 17;
    public static final int COLUMN_STEP = 40;
    public static final int ROW_Y0 = 34;
    public static final int ROW_STEP = 20;
    public static final int EMPOWERED_Y = 78;
    public static final int INV_Y = 128;
    public static final int HOTBAR_Y = 186;

    private final Container gems;

    
    public GemLoadoutMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(GEM_SLOTS));
    }

    
    public GemLoadoutMenu(int containerId, Inventory inventory, Container gems) {
        super(ModMenus.GEM_LOADOUT.get(), containerId);
        checkContainerSize(gems, GEM_SLOTS);
        this.gems = gems;

        for (GemElement element : GemElement.values()) {
            int x = COLUMN_X0 + element.ordinal() * COLUMN_STEP;
            for (int n = 0; n < 2; n++) {
                addSlot(new GemSlot(gems, GemLoadout.slotIndex(element, GemSize.LESSER, n),
                        x, ROW_Y0 + n * ROW_STEP, element, GemSize.LESSER));
            }
            addSlot(new GemSlot(gems, GemLoadout.slotIndex(element, GemSize.EMPOWERED, 0),
                    x, EMPOWERED_Y, element, GemSize.EMPOWERED));
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, HOTBAR_Y));
        }
    }

    
    public List<ItemStack> gemStacks() {
        List<ItemStack> list = new ArrayList<>(GEM_SLOTS);
        for (int i = 0; i < GEM_SLOTS; i++) {
            list.add(slots.get(i).getItem());
        }
        return list;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index < GEM_SLOTS) {
                if (!moveItemStackTo(stack, GEM_SLOTS, slots.size(), true)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, GEM_SLOTS, false)) {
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
    public boolean stillValid(Player player) {
        return true;
    }
}