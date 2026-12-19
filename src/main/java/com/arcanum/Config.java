package com.arcanum;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue MAX_MANA = BUILDER
            .comment("Maximum mana a player can store")
            .defineInRange("maxMana", 100, 10, 10000);

    public static final ForgeConfigSpec.DoubleValue MANA_REGEN = BUILDER
            .comment("Mana regenerated per second")
            .defineInRange("manaRegenPerSecond", 2.0D, 0.0D, 1000.0D);

    public static final ForgeConfigSpec.DoubleValue SPELL_POWER = BUILDER
            .comment("Global spell damage/healing multiplier")
            .defineInRange("spellPower", 1.0D, 0.1D, 10.0D);

    public static final ForgeConfigSpec.BooleanValue TUTORIAL = BUILDER
            .comment("Enable the built-in chat tutorial")
            .define("tutorial", true);

    public static final ForgeConfigSpec.IntValue RITUAL_TIME = BUILDER
            .comment("Ritual duration in ticks")
            .defineInRange("ritualTicks", 80, 10, 600);

    public static final ForgeConfigSpec.BooleanValue MANA_RAIN_ENABLED = BUILDER
            .comment("Allow Mana Rain: random storms in the Aether Rift and the Mana Storm Totem")
            .define("manaRainEnabled", true);

    public static final ForgeConfigSpec.DoubleValue MANA_RAIN_REGEN_BONUS = BUILDER
            .comment("Extra mana regenerated per second while Mana Rain is falling")
            .defineInRange("manaRainRegenBonus", 2.0D, 0.0D, 1000.0D);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private Config() {
    }
}
