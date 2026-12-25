package net.wendy.wendylapidary.gem;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.Collections;
import java.util.List;


public class GemLoadout implements INBTSerializable<CompoundTag> {

    public static final int SLOTS_PER_ELEMENT = 3;
    public static final int SIZE = GemElement.values().length * SLOTS_PER_ELEMENT;

    private final NonNullList<ItemStack> stacks = NonNullList.withSize(SIZE, ItemStack.EMPTY);

    
    public static int slotIndex(GemElement element, GemSize size, int n) {
        int base = element.ordinal() * SLOTS_PER_ELEMENT;
        return size == GemSize.LESSER ? base + n : base + 2;
    }

    public List<ItemStack> stacks() {
        return Collections.unmodifiableList(stacks);
    }

    
    public void fill(SimpleContainer container) {
        for (int i = 0; i < SIZE; i++) {
            container.setItem(i, stacks.get(i).copy());
        }
    }

    
    public void readFrom(Container container) {
        for (int i = 0; i < SIZE; i++) {
            stacks.set(i, container.getItem(i).copy());
        }
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (ItemStack stack : stacks) {
            list.add(stack.saveOptional(provider));
        }
        tag.put("gems", list);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        for (int i = 0; i < SIZE; i++) {
            stacks.set(i, ItemStack.EMPTY);
        }
        ListTag list = nbt.getList("gems", Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(list.size(), SIZE); i++) {
            stacks.set(i, ItemStack.parseOptional(provider, list.getCompound(i)));
        }
    }
}
