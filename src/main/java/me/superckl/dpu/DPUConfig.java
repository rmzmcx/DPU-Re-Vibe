package me.superckl.dpu;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class DPUConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ALLOW_DELETE = BUILDER
            .comment("Whether excludifiers may delete matching dropped items when a player tries to pick them up.")
            .define("allowDelete", true);

    public static final ModConfigSpec.BooleanValue NO_CREATIVE_SEARCH = BUILDER
            .comment("Hide the item search list in the excludifier screen.")
            .define("noCreativeSearch", false);

    public static final ModConfigSpec.BooleanValue EASY_RECIPE = BUILDER
            .comment("Use stone around a stone button and a stone slab instead of iron, an ender pearl and redstone.")
            .define("easyRecipe", false);

    public static final ModConfigSpec.BooleanValue HOTBAR_ONLY = BUILDER
            .comment("Only look for excludifiers in the hotbar.")
            .define("hotbarOnly", false);

    public static final ModConfigSpec.BooleanValue ALLOW_NBT_CLEARING = BUILDER
            .comment("Allow crafting an excludifier to clear its exclusions.")
            .define("allowNbtClearing", true);

    public static final ModConfigSpec.BooleanValue ALLOW_NBT_COPYING = BUILDER
            .comment("Allow combining excludifiers to copy their exclusions.")
            .define("allowNbtCopying", true);

    public static final ModConfigSpec.IntValue TRACK_TIMER = BUILDER
            .comment("Ticks to remember a blocked pickup before scanning the inventory again. Zero disables the cache.")
            .defineInRange("itemTrackTimer", 20, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.BooleanValue SHORTEN_LIFE = BUILDER
            .comment("Shorten the remaining lifetime of blocked item entities.")
            .define("shortenLife", false);

    public static final ModConfigSpec.IntValue SHORTEN_LIFE_TO = BUILDER
            .comment("Remaining lifetime in ticks for blocked item entities when shortenLife is enabled.")
            .defineInRange("shortenLifeTo", 600, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private DPUConfig() {}

    public static boolean allowDelete() {
        return ALLOW_DELETE.get();
    }

    public static boolean noCreativeSearch() {
        return NO_CREATIVE_SEARCH.get();
    }

    public static boolean easyRecipe() {
        return EASY_RECIPE.get();
    }

    public static boolean hotbarOnly() {
        return HOTBAR_ONLY.get();
    }

    public static boolean allowNbtClearing() {
        return ALLOW_NBT_CLEARING.get();
    }

    public static boolean allowNbtCopying() {
        return ALLOW_NBT_COPYING.get();
    }

    public static int trackTimer() {
        return TRACK_TIMER.get();
    }

    public static boolean shortenLife() {
        return SHORTEN_LIFE.get();
    }

    public static int shortenLifeTo() {
        return SHORTEN_LIFE_TO.get();
    }
}
