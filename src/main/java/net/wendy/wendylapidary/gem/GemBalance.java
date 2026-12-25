package net.wendy.wendylapidary.gem;

public final class GemBalance {
    private GemBalance() {}

    public static final GemRarity DEFAULT_RARITY = GemRarity.COMMON;
    public static final int ABSOLUTE_MAX_LEVEL = 35;

    public static final double LEVEL_SCALING = 0.20;
    public static final int[] UNLOCK_LEVELS = {5, 10, 15};
    public static final int STARTING_STATS = 2;
    public static final int MAX_STATS = 3;
    public static final double PEARL_BONUS_PER_STACK = 0.50;
    public static final double BOOSTER_BONUS = 0.25;

    public static int maxLevel(GemRarity rarity) { return rarity.maxLevel(); }

    
    private static final double[] POWER_RANK_RARITY_MULT = {
            0.60, 0.70, 0.80, 0.90, 1.00, 1.10, 1.20, 1.35, 1.50, 1.70, 1.85, 2.00
    };

    public static int powerRank(GemSize size, GemRarity rarity, int level) {
        double base = size.basePowerRank() + (Math.max(level, 1) - 1) * size.powerRankPerLevel();
        return (int) Math.round(base * POWER_RANK_RARITY_MULT[rarity.ordinal()]);
    }


    public static final int DUST_STACK_CAP = 64;
    private static final double[] DUST_PER_LEVEL = {
            0.8, 0.9, 1.0, 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 1.8, 2.0
    };

    public static int dustCost(GemSize size, GemRarity rarity, int level) {
        int base = size == GemSize.LESSER ? 2 : 4;
        int cost = base + (int) Math.round(level * DUST_PER_LEVEL[rarity.ordinal()]);
        return Math.min(DUST_STACK_CAP, cost);
    }

    public static final int XP_PER_LEVEL = 5;
    private static final double[] XP_RARITY_MULT = {
            0.6, 0.8, 1.0, 1.2, 1.5, 1.8, 2.1, 2.5, 3.0, 3.5, 4.5, 6.0
    };

    public static int xpCost(GemSize size, GemRarity rarity, int level) {
        int base = size == GemSize.LESSER ? 40 : 100;
        return (int) Math.round((base + level * XP_PER_LEVEL) * XP_RARITY_MULT[rarity.ordinal()]);
    }

    public static double baseSuccessChance(int level) {
        if (level < 5) return 1.00;
        if (level < 10) return 0.85;
        if (level < 15) return 0.70;
        if (level < 20) return 0.55;
        if (level < 25) return 0.40;
        if (level < 30) return 0.30;
        return 0.20;
    }

    public static double successChance(int level, boolean booster) {
        return Math.min(1.0, baseSuccessChance(level) + (booster ? BOOSTER_BONUS : 0.0));
    }

    public static boolean isUnlockLevel(int level) {
        for (int l : UNLOCK_LEVELS) if (l == level) return true;
        return false;
    }

    public static final double DECONSTRUCT_REFUND = 0.50;

    public static int deconstructYield(GemSize size, GemRarity rarity, int level) {
        int spent = 0;
        for (int l = 1; l < level; l++) spent += dustCost(size, rarity, l);
        int baseYield = (size == GemSize.LESSER ? 3 : 8) * (1 + rarity.ordinal() / 3);
        return baseYield + (int) Math.floor(spent * DECONSTRUCT_REFUND);
    }

    private static final int[] CONVERT_DUST_LESSER = {
            0, 12, 18, 24, 30, 36, 44, 52, 64, 64, 64, 64
    };
    private static final int[] CONVERT_DUST_EMPOWERED = {
            0, 20, 28, 36, 44, 52, 60, 64, 64, 64, 64, 64
    };
    private static final int[] CONVERT_XP = {
            0, 200, 350, 500, 700, 900, 1150, 1400, 1700, 2100, 2600, 3200
    };
    private static final int[] CONVERT_CATALYST = {
            0, 1, 1, 2, 2, 3, 3, 4, 4, 6, 8, 12
    };

    public static int convertDust(GemSize size, GemRarity target) {
        int[] table = size == GemSize.LESSER ? CONVERT_DUST_LESSER : CONVERT_DUST_EMPOWERED;
        return table[target.ordinal()];
    }

    public static int convertXp(GemSize size, GemRarity target) {
        double mult = size == GemSize.EMPOWERED ? 1.5 : 1.0;
        return (int) Math.round(CONVERT_XP[target.ordinal()] * mult);
    }

    public static int catalystCount(GemRarity target) {
        return CONVERT_CATALYST[target.ordinal()];
    }

    
    
    public static int dustDropMultiplier(GemRarity rarity) {
        int[] table = {1, 1, 2, 2, 3, 3, 4, 4, 6, 8, 12, 16};
        return table[rarity.ordinal()];
    }
}