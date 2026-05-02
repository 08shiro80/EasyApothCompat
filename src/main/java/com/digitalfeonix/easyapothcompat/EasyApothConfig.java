package com.digitalfeonix.easyapothcompat;

import net.minecraftforge.common.ForgeConfigSpec;

public class EasyApothConfig {

    public static final ForgeConfigSpec CONFIG_SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_REROLL;
    public static final ForgeConfigSpec.IntValue REROLL_LAPIS_COST;
    public static final ForgeConfigSpec.IntValue REROLL_XP_COST;
    public static final ForgeConfigSpec.BooleanValue SHOW_ALL_ENCHANTMENTS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("reroll");
        ENABLE_REROLL = builder
                .comment("Enable the reroll button in Apotheosis' enchanting table GUI.")
                .define("enableReroll", true);
        REROLL_LAPIS_COST = builder
                .comment("Number of lapis lazuli consumed per reroll. 0 = free.")
                .defineInRange("lapisCost", 1, 0, 64);
        REROLL_XP_COST = builder
                .comment("Experience points consumed per reroll. 0 = free.")
                .defineInRange("xpCost", 0, 0, 10000);
        builder.pop();

        builder.push("previews");
        SHOW_ALL_ENCHANTMENTS = builder
                .comment("Show all possible enchantments in slot tooltips (ignoring clue count from shelves).")
                .define("showAllEnchantments", false);
        builder.pop();

        CONFIG_SPEC = builder.build();
    }
}
