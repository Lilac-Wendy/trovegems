package net.wendy.trovegems.registry;

import net.wendy.trovegems.TroveGemsMod;
import net.wendy.trovegems.gem.GemElement;
import net.wendy.trovegems.gem.GemSize;
import net.wendy.trovegems.item.ElementDustItem;
import net.wendy.trovegems.item.GemItem;
import net.wendy.trovegems.item.TooltipItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems {
    private ModItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TroveGemsMod.MODID);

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
            () -> new TooltipItem(new Item.Properties(), "tooltip.trovegems.gem_booster"));

    public static final DeferredItem<BlockItem> GEM_FORGE = ITEMS.register("gem_forge",
            () -> new BlockItem(ModBlocks.GEM_FORGE.get(), new Item.Properties()));

    public static DeferredItem<GemItem> gem(GemElement element, GemSize size) {
        return GEMS.get(element).get(size);
    }

    public static DeferredItem<ElementDustItem> dust(GemElement element) {
        return DUSTS.get(element);
    }
}
