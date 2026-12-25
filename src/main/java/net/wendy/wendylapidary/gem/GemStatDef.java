package net.wendy.wendylapidary.gem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public record GemStatDef(
        ResourceLocation id,
        Map<GemRarity, Range> ranges,
        AttributeModifier.Operation operation,
        Optional<Holder<Attribute>> attributeHolder,
        Format format,
        Rounding rounding
) {

    public record Range(double min, double max) {
        public static final Codec<Range> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.DOUBLE.fieldOf("min").forGetter(Range::min),
                Codec.DOUBLE.fieldOf("max").forGetter(Range::max)
        ).apply(instance, Range::new));

        public double lerp(double t) {
            return min + t * (max - min);
        }

        public double inverseLerp(double value) {
            double width = max - min;
            if (width <= 0.0) return 0.5;
            return Math.max(0.0, Math.min(1.0, (value - min) / width));
        }
    }

    public enum Format implements StringRepresentable {
        FLAT, PERCENT;

        public static final Codec<Format> CODEC = StringRepresentable.fromEnum(Format::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public enum Rounding implements StringRepresentable {
        NONE, FLOOR, CEIL, ROUND;

        public static final Codec<Rounding> CODEC = StringRepresentable.fromEnum(Rounding::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public double apply(double value) {
            return switch (this) {
                case NONE -> value;
                case FLOOR -> Math.floor(value);
                case CEIL -> Math.ceil(value);
                case ROUND -> (double) Math.round(value);
            };
        }
    }

    public static final Codec<GemStatDef> INNER_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(GemRarity.CODEC, Range.CODEC)
                    .optionalFieldOf("rarity_ranges", Map.of()).forGetter(GemStatDef::ranges),
            Codec.DOUBLE.optionalFieldOf("min").forGetter(def -> Optional.empty()),
            Codec.DOUBLE.optionalFieldOf("max").forGetter(def -> Optional.empty()),
            AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(GemStatDef::operation),
            ResourceLocation.CODEC.fieldOf("attribute").forGetter(def ->
                    def.attributeHolder()
                            .map(h -> BuiltInRegistries.ATTRIBUTE.getKey(h.value()))
                            .orElse(ResourceLocation.fromNamespaceAndPath("minecraft", "generic.attack_damage"))),
            Format.CODEC.optionalFieldOf("format", Format.FLAT).forGetter(GemStatDef::format),
            Rounding.CODEC.optionalFieldOf("rounding", Rounding.NONE).forGetter(GemStatDef::rounding)
    ).apply(instance, (rangeMap, legacyMin, legacyMax, op, attrId, fmt, rnd) -> {
        Map<GemRarity, Range> ranges = new EnumMap<>(GemRarity.class);
        ranges.putAll(rangeMap);
        if (ranges.isEmpty() && legacyMin.isPresent() && legacyMax.isPresent()) {
            ranges.put(GemRarity.RADIANT, new Range(legacyMin.get(), legacyMax.get()));
        }
        if (ranges.isEmpty()) {
            throw new IllegalArgumentException("Atributo sem 'rarity_ranges' (nem min/max)");
        }
        Optional<Holder<Attribute>> attrHolder = BuiltInRegistries.ATTRIBUTE
                .getHolder(attrId)
                .map(ref -> (Holder<Attribute>) ref);
        return new GemStatDef(null, ranges, op, attrHolder, fmt, rnd);
    }));

    public Holder<Attribute> attribute() {
        return attributeHolder.orElse(null);
    }

    public GemStatDef withId(ResourceLocation id) {
        return new GemStatDef(id, ranges, operation, attributeHolder, format, rounding);
    }

    public double roundValue(double value) {
        return rounding == null ? value : rounding.apply(value);
    }

    public Range range(GemRarity rarity) {
        Range exact = ranges.get(rarity);
        if (exact != null) return exact;
        GemRarity[] all = GemRarity.values();
        for (int i = rarity.ordinal() - 1; i >= 0; i--) {
            Range r = ranges.get(all[i]);
            if (r != null) return r;
        }
        for (int i = rarity.ordinal() + 1; i < all.length; i++) {
            Range r = ranges.get(all[i]);
            if (r != null) return r;
        }
        return new Range(0.0, 0.0);
    }

    public Component displayName() {
        return Component.translatableWithFallback(
                "stat.wendylapidary." + id.getPath(),
                prettify(id.getPath()));
    }

    public String format(double value) {
        double rounded = roundValue(value);
        if (format == Format.PERCENT) {
            if (rounding != null && rounding != Rounding.NONE) {
                return String.format(Locale.ROOT, "+%.0f%%", rounded * 100.0);
            }
            return String.format(Locale.ROOT, "+%.1f%%", rounded * 100.0);
        }
        if (rounding != null && rounding != Rounding.NONE) {
            return String.format(Locale.ROOT, "+%.0f", rounded);
        }
        return String.format(Locale.ROOT, "+%.1f", rounded);
    }

    private static String prettify(String path) {
        String[] parts = path.split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return sb.toString();
    }
}