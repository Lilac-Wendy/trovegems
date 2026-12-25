package net.wendy.wendylapidary.gem;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;


public enum GemRarity implements StringRepresentable {
    COMMON      ("common",      10, 0xFFFFFF),
    UNCOMMON    ("uncommon",    15, 0x55FF55),
    RARE        ("rare",        18, 0x5555FF),
    EPIC        ("epic",        20, 0xAA00AA),
    LEGENDARY   ("legendary",   22, 0xFE8125),
    RELIC       ("relic",       23, 0xFF5555),
    RESPLENDENT ("resplendent", 24, 0xFF55FF),
    SHADOW      ("shadow",      25, 0x303030),
    RADIANT     ("radiant",     26, 0xFFFFFF),
    STELLAR     ("stellar",     28, 0xFFFF55),
    CRYSTAL     ("crystal",     30, 0x55FFFF),
    MYSTIC      ("mystic",      35, 0xB45CFF);

    public static final Codec<GemRarity> CODEC = StringRepresentable.fromEnum(GemRarity::values);
    public static final StreamCodec<ByteBuf, GemRarity> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(GemRarity::byName, GemRarity::getSerializedName);

    private final String name;
    private final int maxLevel;
    private final int color;

    private final TagKey<Item> itemTag;
    private final TagKey<EntityType<?>> entityTag;
    private final TagKey<Item> catalystTag;

    GemRarity(String name, int maxLevel, int color) {
        this.name = name;
        this.maxLevel = maxLevel;
        this.color = color;
        this.itemTag = TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath("wendylapidary", "rarity/" + name));
        this.entityTag = TagKey.create(Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath("wendylapidary", "rarity/" + name));
        this.catalystTag = TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath("wendylapidary", "rarity_catalyst/" + name));
    }

    @Override public String getSerializedName() { return name; }
    public int maxLevel() { return maxLevel; }
    public int color() { return color; }
    public TagKey<Item> itemTag() { return itemTag; }
    public TagKey<EntityType<?>> entityTag() { return entityTag; }
    public TagKey<Item> catalystTag() { return catalystTag; }

    public Component displayName() {
        return Component.translatable("rarity.wendylapidary." + name).withStyle(s -> s.withColor(color));
    }

    public GemRarity next() {
        GemRarity[] all = values();
        return ordinal() + 1 < all.length ? all[ordinal() + 1] : null;
    }

    public boolean isMax() { return next() == null; }

    public static GemRarity find(String name) {
        for (GemRarity r : values()) if (r.name.equals(name)) return r;
        return null;
    }

    public static GemRarity byName(String name) {
        GemRarity r = find(name);
        return r != null ? r : COMMON;
    }
}