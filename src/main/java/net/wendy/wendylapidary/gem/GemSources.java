package net.wendy.wendylapidary.gem;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.registries.Registries;


public final class GemSources {
    private GemSources() {}

    private static final TagKey<EntityType<?>>[] ELEMENT_TAGS = buildElementTags();

    @SuppressWarnings("unchecked")
    private static TagKey<EntityType<?>>[] buildElementTags() {
        GemElement[] elements = GemElement.values();
        TagKey<EntityType<?>>[] tags = new TagKey[elements.length];
        for (GemElement e : elements) {
            tags[e.ordinal()] = TagKey.create(Registries.ENTITY_TYPE,
                    ResourceLocation.fromNamespaceAndPath("wendylapidary", "element/" + e.getSerializedName()));
        }
        return tags;
    }

    
    
    public static GemRarity rarityFromItem(Item item) {
        ItemStack probe = new ItemStack(item);
        GemRarity[] all = GemRarity.values();
        for (int i = all.length - 1; i >= 0; i--) {
            if (probe.is(all[i].itemTag())) return all[i];
        }
        return null;
    }

    
    public static GemRarity rarityFromEntity(Entity entity) {
        if (entity == null) return null;
        GemRarity[] all = GemRarity.values();
        for (int i = all.length - 1; i >= 0; i--) {
            if (entity.getType().is(all[i].entityTag())) return all[i];
        }
        return null;
    }

    
    public static GemRarity resolveRarity(Item gemItem, GemRarity explicit, Entity source) {
        if (explicit != null) return explicit;
        GemRarity fromItem = rarityFromItem(gemItem);
        if (fromItem != null) return fromItem;
        GemRarity fromEntity = rarityFromEntity(source);
        if (fromEntity != null) return fromEntity;
        return GemBalance.DEFAULT_RARITY;
    }

    
    
    public static GemElement elementFor(Entity entity, RandomSource random) {
        for (GemElement e : GemElement.values()) {
            if (entity.getType().is(ELEMENT_TAGS[e.ordinal()])) return e;
        }
        if (entity.level().dimension() == Level.NETHER) return GemElement.FIRE;
        if (entity.level().dimension() == Level.END) return GemElement.END;
        if (entity.isInWaterOrBubble()) return GemElement.WATER;
        if (entity instanceof FlyingMob || entity instanceof FlyingAnimal) return GemElement.AIR;
        GemElement[] natural = {GemElement.FIRE, GemElement.WATER, GemElement.AIR};
        return natural[random.nextInt(natural.length)];
    }
}
