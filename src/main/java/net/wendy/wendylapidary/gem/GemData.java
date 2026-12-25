package net.wendy.wendylapidary.gem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

public record GemData(GemRarity rarity, int level, List<StatEntry> stats) {

    public static final GemData DEFAULT = new GemData(GemBalance.DEFAULT_RARITY, 1, List.of());

    public static final Codec<GemData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            GemRarity.CODEC.optionalFieldOf("rarity", GemBalance.DEFAULT_RARITY).forGetter(GemData::rarity),
            Codec.INT.fieldOf("level").forGetter(GemData::level),
            StatEntry.CODEC.listOf().fieldOf("stats").forGetter(GemData::stats)
    ).apply(instance, GemData::new));

    public static final StreamCodec<ByteBuf, GemData> STREAM_CODEC = StreamCodec.composite(
            GemRarity.STREAM_CODEC, GemData::rarity,
            ByteBufCodecs.VAR_INT, GemData::level,
            StatEntry.STREAM_CODEC.apply(ByteBufCodecs.list()), GemData::stats,
            GemData::new);

    public int maxLevel() {
        return GemBalance.maxLevel(rarity);
    }

    public boolean isMaxLevel() {
        return level >= maxLevel();
    }

    public static GemData roll(GemElement element, GemSize size, GemRarity rarity, RandomSource random) {
        List<StatEntry> stats = new ArrayList<>();
        ResourceLocation primary = element.primaryStatId();
        if (GemStatRules.isAllowed(element, primary) && GemStatCatalog.contains(primary)) {
            StatEntry entry = rollEntry(primary, size, rarity, 1, random);
            if (entry != null) stats.add(entry);
        }
        while (stats.size() < GemBalance.STARTING_STATS) {
            ResourceLocation extra = pickNewStat(element, stats, random);
            if (extra == null) break;
            StatEntry entry = rollEntry(extra, size, rarity, 1, random);
            if (entry != null) stats.add(entry);
        }
        return new GemData(rarity, 1, List.copyOf(stats));
    }

    public static GemData atLevel(GemElement element, GemSize size, GemRarity rarity, int level,
                                  RandomSource random) {
        GemData data = roll(element, size, rarity, random);
        return data.raiseTo(element, level, size, random);
    }

    public static GemData maxed(GemElement element, GemSize size, GemRarity rarity, RandomSource random) {
        return atLevel(element, size, rarity, rarity.maxLevel(), random);
    }

    public GemData levelUp(GemElement element, GemSize size, RandomSource random) {
        int newLevel = Math.min(level + 1, maxLevel());
        List<StatEntry> newStats = new ArrayList<>(stats);

        if (newLevel > level && GemBalance.isUnlockLevel(newLevel)) {
            if (newStats.size() < GemBalance.MAX_STATS) {
                ResourceLocation extra = pickNewStat(element, newStats, random);
                if (extra != null) {
                    StatEntry entry = rollEntry(extra, size, rarity, newLevel, random);
                    if (entry != null) newStats.add(entry);
                }
            } else if (!newStats.isEmpty()) {
                int idx = random.nextInt(newStats.size());
                newStats.set(idx, newStats.get(idx).withPearl());
            }
        }

        return new GemData(rarity, newLevel, List.copyOf(newStats));
    }

    public GemData raiseTo(GemElement element, int target, GemSize size, RandomSource random) {
        int goal = Math.max(1, Math.min(target, maxLevel()));
        GemData data = this;
        while (data.level < goal) {
            data = data.levelUp(element, size, random);
        }
        return data;
    }

    public GemData reroll(GemElement element, GemSize size, RandomSource random) {
        return atLevel(element, size, rarity, level, random);
    }

    public GemData withLevel(GemElement element, GemSize size, int newLevel, RandomSource random) {
        int target = Math.max(1, Math.min(newLevel, maxLevel()));
        if (target >= level) return raiseTo(element, target, size, random);
        return atLevel(element, size, rarity, target, random);
    }

    public GemData withRarity(GemRarity newRarity, GemSize size) {
        List<StatEntry> remapped = new ArrayList<>(stats.size());
        for (StatEntry entry : stats) {
            GemStatDef def = GemStatCatalog.get(entry.statId());
            if (def == null) {
                remapped.add(entry);
                continue;
            }
            double unit = entry.base() / size.statMultiplier();
            double t = def.range(rarity).inverseLerp(unit);
            double newUnit = def.range(newRarity).lerp(t);
            double newBase = Math.round(newUnit * size.statMultiplier() * 1000.0) / 1000.0;
            remapped.add(new StatEntry(entry.statId(), newBase, entry.unlockLevel(), entry.pearls()));
        }
        int newLevel = Math.min(level, GemBalance.maxLevel(newRarity));
        return new GemData(newRarity, newLevel, List.copyOf(remapped));
    }

    private static StatEntry rollEntry(ResourceLocation id, GemSize size, GemRarity rarity, int unlockLevel,
                                       RandomSource random) {
        GemStatDef def = GemStatCatalog.get(id);
        if (def == null) return null;
        GemStatDef.Range range = def.range(rarity);
        double raw = range.lerp(random.nextDouble());
        double base = Math.round(raw * size.statMultiplier() * 1000.0) / 1000.0;
        return new StatEntry(id, base, unlockLevel, 0);
    }

    private static ResourceLocation pickNewStat(GemElement element, List<StatEntry> existing, RandomSource random) {
        List<ResourceLocation> candidates = new ArrayList<>();
        for (ResourceLocation id : GemStatCatalog.all().keySet()) {
            if (element != null && !GemStatRules.isAllowed(element, id)) continue;
            if (existing.stream().anyMatch(e -> e.statId().equals(id))) continue;
            candidates.add(id);
        }
        if (candidates.isEmpty()) return null;
        return candidates.get(random.nextInt(candidates.size()));
    }
}