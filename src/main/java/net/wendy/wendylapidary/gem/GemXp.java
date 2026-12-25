package net.wendy.wendylapidary.gem;

import net.minecraft.world.entity.player.Player;


public final class GemXp {
    private GemXp() {}

    
    public static int pointsForLevel(int level) {
        if (level <= 16) return level * level + 6 * level;
        if (level <= 31) return (int) (2.5 * level * level - 40.5 * level + 360);
        return (int) (4.5 * level * level - 162.5 * level + 2220);
    }

    
    public static int totalPoints(Player player) {
        int inLevel = Math.round(player.experienceProgress * player.getXpNeededForNextLevel());
        return pointsForLevel(player.experienceLevel) + inLevel;
    }

    
    public static boolean has(Player player, int points) {
        return points <= 0 || player.getAbilities().instabuild || totalPoints(player) >= points;
    }

    public static void spend(Player player, int points) {
        if (points > 0 && !player.getAbilities().instabuild) {
            player.giveExperiencePoints(-points);
        }
    }
}
