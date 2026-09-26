package com.kasch_x.easyapothcompat;

import net.minecraft.world.entity.player.Player;

public final class ExperienceUtil {

    private ExperienceUtil() {
    }

    public static int getTotalXp(Player player) {
        int level = player.experienceLevel;
        int fromLevels = level < 17 ? level * level + 6 * level
                : level < 32 ? (int) (2.5F * level * level - 40.5F * level + 360)
                : (int) (4.5F * level * level - 162.5F * level + 2220);
        return fromLevels + (int) (player.getXpNeededForNextLevel() * player.experienceProgress);
    }
}
