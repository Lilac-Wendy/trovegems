package net.wendy.wendylapidary;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.wendy.wendylapidary.gem.GemRarity;


public final class GemConfig {
    private GemConfig() {}

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue DUST_DROP_CHANCE;
    public static final ModConfigSpec.DoubleValue GEM_DROP_CHANCE_BASE;
    public static final ModConfigSpec.DoubleValue GEM_DROP_CHANCE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue EMPOWERED_SHARE;

    public static final ModConfigSpec.DoubleValue LIGHT_DAMAGE_PER_POINT;

    public static final ModConfigSpec.BooleanValue RARITYCORE_SYNC;
    private static final ModConfigSpec.IntValue RC_BASE_LEVEL;
    private static final ModConfigSpec.IntValue RC_LEVEL_STEP;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Drops from hostile mobs killed by players.",
                        "RARITY comes from the #wendylapidary:rarity/* tags (item and entity type); ELEMENT comes from #wendylapidary:element/*")
                .push("drops");
        DUST_DROP_CHANCE = builder
                .comment("Chance (0..1) to drop dust of the mob's element (1-3, multiplied by the mob's rarity)")
                .defineInRange("dustDropChance", 0.0, 0.0, 1.0);
        GEM_DROP_CHANCE_BASE = builder
                .comment("Chance (0..1) to drop a gem of the lowest rarity (Common) from a mob WITH a rarity tag",
                        "Default 0.001 = 0.1% (about 1 gem per 1000 tagged mobs)")
                .defineInRange("gemDropChanceBase", 0.001, 0.0, 1.0);
        GEM_DROP_CHANCE_MULTIPLIER = builder
                .comment("Multiplicative factor of the gem drop chance per rarity tier (0..1)",
                        "e.g. 0.75 => Common 0.30, Uncommon 0.225, Rare 0.169, ...")
                .defineInRange("gemDropChanceMultiplier", 0.75, 0.01, 1.0);
        EMPOWERED_SHARE = builder
                .comment("Fraction (0..1) of dropped gems that come out Empowered (the rest come out Lesser)")
                .defineInRange("empoweredShare", 0.20, 0.0, 1.0);
        builder.pop();

        builder.comment("Combat").push("combat");
        LIGHT_DAMAGE_PER_POINT = builder
                .comment("Damage bonus per point of Light (0.0001 = +1% damage per 100 Light)")
                .defineInRange("lightDamagePerPoint", 0.0001, 0.0, 1.0);
        builder.pop();

        builder.comment("Optional RarityCore integration (requires enableComponentRarityControl=true",
                        "in config/raritycore/server.json)")
                .push("raritycore");
        RARITYCORE_SYNC = builder
                .comment("Writes the RarityCore rarity level onto each gem (CUSTOM_DATA.raritycore.Level)")
                .define("syncRarityCore", true);
        RC_BASE_LEVEL = builder
                .comment("RarityCore level for the lowest rarity (Common)")
                .defineInRange("baseLevel", 1, 1, 50);
        RC_LEVEL_STEP = builder
                .comment("How much the RarityCore level increases per rarity tier")
                .defineInRange("levelStep", 1, 0, 10);
        builder.pop();

        SPEC = builder.build();
    }


    public static double gemDropChance(GemRarity rarity) {
        return gemDropChance(rarity, true);
    }

    /**
     * Chance de drop para uma fonte de raridade {@code rarity}.
     * <ul>
     *   <li>Mob COM tag: {@code base * mult^ordinal}</li>
     *   <li>Mob SEM tag: metade da chance de Common, progredindo com o mesmo multiplicador</li>
     * </ul>
     */
    public static double gemDropChance(GemRarity rarity, boolean hasTag) {
        double base = GEM_DROP_CHANCE_BASE.get();
        if (!hasTag) {
            base *= 0.5;
        }
        double mult = GEM_DROP_CHANCE_MULTIPLIER.get();
        return Math.min(1.0, base * Math.pow(mult, rarity.ordinal()));
    }

    public static int rarityCoreLevel(GemRarity rarity) {
        return RC_BASE_LEVEL.get() + rarity.ordinal() * RC_LEVEL_STEP.get();
    }
}