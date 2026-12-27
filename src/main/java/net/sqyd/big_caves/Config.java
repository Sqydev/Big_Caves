package net.sqyd.big_caves;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue FEATURE_SCALE;
    public static final ModConfigSpec.DoubleValue PILLAR_STRETCH_Y;
    public static final ModConfigSpec.DoubleValue OPENNESS;
    public static final ModConfigSpec.DoubleValue PILLAR_THRESHOLD;
    public static final ModConfigSpec.DoubleValue PILLAR_AMOUNT;
    public static final ModConfigSpec.IntValue BOOST_START_Y;
    public static final ModConfigSpec.IntValue BOOST_FULL_Y;
    public static final ModConfigSpec.BooleanValue DISABLE_WCAVES;
    public static final ModConfigSpec.BooleanValue DISABLE_LAKES;
    public static final ModConfigSpec.BooleanValue REQUIRE_ON_CLIENT;
    public static final ModConfigSpec.BooleanValue BASAL_OPTS_THINGS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment(
                "=== BIG caves config(the basal add-on) ==="
        );

        builder.push("caves");
        builder.comment("How many times larger than vanilla the cave chambers and pillars are.");
        FEATURE_SCALE = builder.defineInRange("featureScale", 16.0D, 1.0D, 200.0D);

        builder.comment("Extra vertical stretch of cave noise.");
        PILLAR_STRETCH_Y = builder.defineInRange("pillarStretchY", 2.0D, 0.25D, 10.0D);

        builder.comment("How open the caverns are.");
        OPENNESS = builder.defineInRange("openness", 0.4D, -1.0D, 2.0D);

        builder.comment("Pillar noise cutoff. Lower = more pillars.");
        PILLAR_THRESHOLD = builder.defineInRange("pillarThreshold", 0.25D, -0.5D, 0.9D);

        builder.comment("Guessss.");
        PILLAR_AMOUNT = builder.defineInRange("pillarAmount", 1.0D, 0.0D, 4.0D);
        builder.pop();

        builder.push("depth");
        builder.comment("Y level where the giant cave starts blending in. Above this stays vanilla.");
        BOOST_START_Y = builder.defineInRange("boostStartY", 220, -30000000, 30000000);

        builder.comment("Y level where the giant cave reaches full strength. Below this stays full strength.");
        BOOST_FULL_Y = builder.defineInRange("boostFullY", 100, -30000000, 30000000);
        builder.pop();

        builder.push("liquids");
        builder.comment("Disable water caves.");
        DISABLE_WCAVES = builder.define("disableWcaves", true);

        builder.comment("Disable lakes bellow \"boostStartY\". HUGE performance boost if true");
        DISABLE_LAKES = builder.define("disableLakes", true);
        builder.pop();

<<<<<<< HEAD
        builder.comment("Vertical half-window (in 16-block sections) around the player for deep tile streaming and rendering.");
        DEEP_VIEW_MARGIN_SECTIONS = builder.defineInRange("deepViewMarginSections", 48, 12, 200);
=======
        builder.comment("Require this mod on client SIDE(adds all black skybox underground)");
        REQUIRE_ON_CLIENT = builder.define("requireOnClient", false);

        builder.comment("Adds some basal options and stuff like that, enable if your server has skill issues");
        BASAL_OPTS_THINGS = builder.define("fastBasal", false);
>>>>>>> 8b8f7a1 (Custom skybox, opts, config, and all!)

        SPEC = builder.build();
    }
}