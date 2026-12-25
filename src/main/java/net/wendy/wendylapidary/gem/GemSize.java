package net.wendy.wendylapidary.gem;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum GemSize implements StringRepresentable {
    
    LESSER("lesser", 50, 35, 1.0, 2),
    
    EMPOWERED("empowered", 200, 80, 2.5, 1);

    private final String name;
    private final int basePowerRank;
    private final int powerRankPerLevel;
    private final double statMultiplier;
    private final int slotsPerElement;

    GemSize(String name, int basePowerRank, int powerRankPerLevel, double statMultiplier, int slotsPerElement) {
        this.name = name;
        this.basePowerRank = basePowerRank;
        this.powerRankPerLevel = powerRankPerLevel;
        this.statMultiplier = statMultiplier;
        this.slotsPerElement = slotsPerElement;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public int basePowerRank() {
        return basePowerRank;
    }

    public int powerRankPerLevel() {
        return powerRankPerLevel;
    }

    public double statMultiplier() {
        return statMultiplier;
    }

    public int slotsPerElement() {
        return slotsPerElement;
    }

    public Component displayName() {
        return Component.translatable("size.wendylapidary." + name);
    }
}
