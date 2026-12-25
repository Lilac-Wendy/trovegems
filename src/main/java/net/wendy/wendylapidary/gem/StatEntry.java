package net.wendy.wendylapidary.gem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

public record StatEntry(ResourceLocation statId, double base, int unlockLevel, int pearls) {

    private static final Codec<ResourceLocation> LENIENT_ID = Codec.STRING.xmap(
            s -> s.contains(":") ? ResourceLocation.parse(s)
                    : ResourceLocation.fromNamespaceAndPath("wendylapidary", s),
            ResourceLocation::toString
    );

    public static final Codec<StatEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            LENIENT_ID.fieldOf("stat").forGetter(StatEntry::statId),
            Codec.DOUBLE.fieldOf("base").forGetter(StatEntry::base),
            Codec.INT.fieldOf("unlock").forGetter(StatEntry::unlockLevel),
            Codec.INT.optionalFieldOf("pearls", 0).forGetter(StatEntry::pearls)
    ).apply(instance, StatEntry::new));

    public static final StreamCodec<ByteBuf, StatEntry> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, StatEntry::statId,
            ByteBufCodecs.DOUBLE, StatEntry::base,
            ByteBufCodecs.VAR_INT, StatEntry::unlockLevel,
            ByteBufCodecs.VAR_INT, StatEntry::pearls,
            StatEntry::new);

    
    public StatEntry(ResourceLocation statId, double base, int unlockLevel) {
        this(statId, base, unlockLevel, 0);
    }

    public StatEntry withPearl() {
        return new StatEntry(statId, base, unlockLevel, pearls + 1);
    }

    public double valueAt(int level) {
        if (level < unlockLevel) return 0.0;
        double scaling = 1.0 + GemBalance.LEVEL_SCALING * (level - unlockLevel);
        double pearlBonus = pearls * GemBalance.PEARL_BONUS_PER_STACK;
        return base * (scaling + pearlBonus);
    }
}