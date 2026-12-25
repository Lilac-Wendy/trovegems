package net.wendy.wendylapidary.menu;

import net.wendy.wendylapidary.gem.GemElement;
import net.wendy.wendylapidary.gem.GemSize;
import net.wendy.wendylapidary.item.GemItem;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;


public class GemSlot extends Slot {
    private final GemElement element;
    private final GemSize size;

    public GemSlot(Container container, int index, int x, int y, GemElement element, GemSize size) {
        super(container, index, x, y);
        this.element = element;
        this.size = size;
    }

    public GemElement element() {
        return element;
    }

    public GemSize size() {
        return size;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return stack.getItem() instanceof GemItem gem && gem.getElement() == element && gem.getSize() == size;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}
