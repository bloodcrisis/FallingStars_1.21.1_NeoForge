package net.pantrymoth.fallingstarsredux;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue STARSTONE_MAX_CHARGES = BUILDER
            .comment("Maximum charges for Starstone (1 to 600). Set to -1 to disable charges entirely (infinite power).")
            .defineInRange("starstoneMaxCharges", 300, -1, 600);

    public static final ModConfigSpec.DoubleValue STARSTONE_DAMAGE = BUILDER
            .comment("Damage dealt per second to nearby hostile mobs.")
            .defineInRange("starstoneDamagePerSecond", 7.0, 0.0, 1000.0);

    public static final ModConfigSpec.BooleanValue STARSTONE_DROP_EXP = BUILDER
            .comment("Whether mobs killed by Starstone drop experience.")
            .define("starstoneDropExp", false);

    public static final ModConfigSpec.BooleanValue STARSTONE_DROP_LOOT = BUILDER
            .comment("Whether mobs killed by Starstone drop loot.")
            .define("starstoneDropLoot", false);

    public static final ModConfigSpec.DoubleValue MIN_RESPAWN_BONUS_DIST = BUILDER
            .comment("Minimum distance (in blocks) from a player's respawn point before star spawn chance begins increasing.")
            .defineInRange("minRespawnBonusDist", 100.0, 0.0, 100000.0);

    public static final ModConfigSpec.DoubleValue MAX_RESPAWN_BONUS_DIST = BUILDER
            .comment("Maximum distance (in blocks) from a player's respawn point where the star spawn bonus reaches its cap.")
            .defineInRange("maxRespawnBonusDist", 1000.0, 0.0, 100000.0);

    public static final ModConfigSpec.DoubleValue MAX_RESPAWN_BONUS_MULT = BUILDER
            .comment("Maximum bonus multiplier added to star spawn chance at max distance (e.g., 0.15 = +15% bonus).")
            .defineInRange("maxRespawnBonusMult", 0.15, 0.0, 100.0);

    public static final ModConfigSpec.IntValue STAR_DECAY_TIME = BUILDER
            .comment("Time in ticks before a landed star expires and breaks (20 ticks = 1 second). Default: 600 (30 seconds).")
            .defineInRange("starDecayTime", 600, 1, 72000);



    public static final ModConfigSpec SPEC = BUILDER.build();
}
