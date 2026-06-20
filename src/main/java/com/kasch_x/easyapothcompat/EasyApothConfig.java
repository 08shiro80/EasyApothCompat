package com.kasch_x.easyapothcompat;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class EasyApothConfig {

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue ENABLE_REROLL;
    public static final ModConfigSpec.IntValue REROLL_LAPIS_COST;
    public static final ModConfigSpec.IntValue REROLL_XP_COST;
    public static final ModConfigSpec.BooleanValue REROLL_TAKES_LEVELS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("reroll");
        ENABLE_REROLL = builder
                .comment("Enable the reroll button in Apothic's enchanting table GUI.")
                .define("enableReroll", true);
        REROLL_LAPIS_COST = builder
                .comment("Lapis lazuli consumed per reroll. 0 = free.")
                .defineInRange("lapisCost", 1, 0, 64);
        REROLL_XP_COST = builder
                .comment("Experience consumed per reroll (points, or levels if takesEnchantmentLevels is true). 0 = free.")
                .defineInRange("experienceCost", 5, 0, 10000);
        REROLL_TAKES_LEVELS = builder
                .comment("If true, the experience cost is paid in enchantment levels instead of experience points.")
                .define("takesEnchantmentLevels", false);
        builder.pop();

        SPEC = builder.build();
    }

    private EasyApothConfig() {}
}
