package me.superckl.dpu.compat.jei;

import net.neoforged.fml.ModList;

/**
 * Optional JEI hook. This class must not reference JEI types directly so it can load without JEI installed.
 */
public final class JeiCompat {

    private JeiCompat() {}

    public static void onServerConfigSynced() {
        if (ModList.get().isLoaded("jei"))
            DpuJeiRuntime.refresh();
    }
}
