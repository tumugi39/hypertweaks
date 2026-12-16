package com.tumugi.util;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class XpUtils {

    private XpUtils() {
    }

    public static int xpForLevel(int level) {
        if (level <= 0) {
            return 0;
        }
        if (level <= 16) {
            return level * level + 6 * level;
        }
        if (level <= 31) {
            return (int) Math.round(2.5 * level * level - 40.5 * level + 360.0);
        }
        return (int) Math.min(Integer.MAX_VALUE, Math.round(4.5 * level * level - 162.5 * level + 2220.0));
    }

    public static int xpNeededForLevel(int level) {
        if (level >= 30) {
            return 112 + (level - 30) * 9;
        }
        if (level >= 15) {
            return 37 + (level - 15) * 5;
        }
        return 7 + level * 2;
    }

    public static int levelForTotalXp(int totalXp) {
        if (totalXp <= 0) {
            return 0;
        }
        int low = 0;
        int high = 21863;
        while (low < high) {
            int mid = (low + high + 1) >>> 1;
            if (xpForLevel(mid) <= totalXp) {
                low = mid;
            } else {
                high = mid - 1;
            }
        }
        return low;
    }

    public static int getPlayerTotalXp(Player player) {
        int base = xpForLevel(player.experienceLevel);
        int progress = Math.round(player.experienceProgress * player.getXpNeededForNextLevel());
        return Math.max(0, base + progress);
    }

    public static void setPlayerTotalXp(ServerPlayer player, int totalXp) {
        int clamped = Math.max(0, totalXp);
        int level = levelForTotalXp(clamped);
        int rem = Math.max(0, clamped - xpForLevel(level));
        player.setExperienceLevels(level);
        player.setExperiencePoints(rem);
        player.totalExperience = clamped;
    }
}
