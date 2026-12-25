package net.wendy.wendylapidary.gem;

import com.mojang.serialization.Codec;
import net.wendy.wendylapidary.WendyLapidaryMod;
import net.wendy.wendylapidary.registry.ModAttributes;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.Locale;
import java.util.function.Supplier;


public enum GemStat implements StringRepresentable {
    PHYSICAL_DAMAGE("physical_damage", () -> Attributes.ATTACK_DAMAGE,
            AttributeModifier.Operation.ADD_VALUE, 1.0, Format.FLAT),
    MAX_HEALTH("max_health", () -> Attributes.MAX_HEALTH,
            AttributeModifier.Operation.ADD_VALUE, 2.0, Format.FLAT),
    DEFENSE("defense", () -> Attributes.ARMOR,
            AttributeModifier.Operation.ADD_VALUE, 1.0, Format.FLAT),
    MOVE_SPEED("move_speed", () -> Attributes.MOVEMENT_SPEED,
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE, 0.01, Format.PERCENT),
    CRITICAL_HIT("critical_hit", () -> ModAttributes.CRITICAL_HIT,
            AttributeModifier.Operation.ADD_VALUE, 0.02, Format.PERCENT),
    CRITICAL_DAMAGE("critical_damage", () -> ModAttributes.CRITICAL_DAMAGE,
            AttributeModifier.Operation.ADD_VALUE, 0.10, Format.PERCENT);

    public static final Codec<GemStat> CODEC = StringRepresentable.fromEnum(GemStat::values);
    public static final StreamCodec<ByteBuf, GemStat> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(GemStat::byName, GemStat::getSerializedName);

    public enum Format {
        FLAT,
        PERCENT
    }

    private final String name;
    private final Supplier<Holder<Attribute>> attribute;
    private final AttributeModifier.Operation operation;
    private final double unitValue;
    private final Format format;
    private final ResourceLocation modifierId;

    GemStat(String name, Supplier<Holder<Attribute>> attribute, AttributeModifier.Operation operation,
            double unitValue, Format format) {
        this.name = name;
        this.attribute = attribute;
        this.operation = operation;
        this.unitValue = unitValue;
        this.format = format;
        this.modifierId = ResourceLocation.fromNamespaceAndPath(WendyLapidaryMod.MODID, "gem_" + name);
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public Holder<Attribute> attribute() {
        return attribute.get();
    }

    public AttributeModifier.Operation operation() {
        return operation;
    }

    public double unitValue() {
        return unitValue;
    }

    public ResourceLocation modifierId() {
        return modifierId;
    }

    public Component displayName() {
        return Component.translatable("stat.wendylapidary." + name);
    }

    
    public String format(double value) {
        if (format == Format.PERCENT) {
            return String.format(Locale.ROOT, "+%.1f%%", value * 100.0);
        }
        return String.format(Locale.ROOT, "+%.1f", value);
    }

    public static GemStat byName(String name) {
        for (GemStat stat : values()) {
            if (stat.name.equals(name)) return stat;
        }
        return PHYSICAL_DAMAGE;
    }
}
