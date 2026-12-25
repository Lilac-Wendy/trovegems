package net.wendy.wendylapidary.registry;

import net.wendy.wendylapidary.WendyLapidaryMod;
import net.wendy.wendylapidary.gem.GemElement;
import net.wendy.wendylapidary.gem.GemSize;
import net.wendy.wendylapidary.item.ElementDustItem;
import net.wendy.wendylapidary.item.GemItem;
import net.wendy.wendylapidary.item.TooltipItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems {
    private ModItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(WendyLapidaryMod.MODID);

    private static final Map<GemElement, Map<GemSize, DeferredItem<GemItem>>> GEMS = new EnumMap<>(GemElement.class);
    private static final Map<GemElement, DeferredItem<ElementDustItem>> DUSTS = new EnumMap<>(GemElement.class);

    static {
        for (GemElement element : GemElement.values()) {
            Map<GemSize, DeferredItem<GemItem>> bySize = new EnumMap<>(GemSize.class);
            for (GemSize size : GemSize.values()) {
                String name = element.getSerializedName() + "_" + size.getSerializedName() + "_gem";
                bySize.put(size, ITEMS.register(name,
                        () -> new GemItem(new Item.Properties().stacksTo(1), element, size)));
            }
            GEMS.put(element, bySize);

                        DUSTS.put(element, ITEMS.register(element.getSerializedName() + "_dust",
                    () -> new ElementDustItem(new Item.Properties(), element)));
        }
    }

    public static final DeferredItem<Item> GEM_BOOSTER = ITEMS.register("gem_booster",
            () -> new TooltipItem(new Item.Properties(), "tooltip.wendylapidary.gem_booster"));

    public static final DeferredItem<BlockItem> GEM_FORGE = ITEMS.register("gem_forge",
            () -> new BlockItem(ModBlocks.GEM_FORGE.get(), new Item.Properties()));

    public static DeferredItem<GemItem> gem(GemElement element, GemSize size) {
        return GEMS.get(element).get(size);
    }

    public static DeferredItem<ElementDustItem> dust(GemElement element) {
        return DUSTS.get(element);
    }
}
