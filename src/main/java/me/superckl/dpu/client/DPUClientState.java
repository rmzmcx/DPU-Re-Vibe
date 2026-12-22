package me.superckl.dpu.client;

import me.superckl.dpu.DPUConfig;

public final class DPUClientState {

    private static boolean synced;
    private static boolean allowDelete;
    private static boolean noCreativeSearch;
    private static boolean easyRecipe;
    private static boolean allowNbtCopying;
    private static boolean allowNbtClearing;

    private DPUClientState() {}

    public static void update(final boolean serverAllowDelete, final boolean serverNoCreativeSearch,
            final boolean serverEasyRecipe, final boolean serverAllowNbtCopying,
            final boolean serverAllowNbtClearing) {
        synced = true;
        allowDelete = serverAllowDelete;
        noCreativeSearch = serverNoCreativeSearch;
        easyRecipe = serverEasyRecipe;
        allowNbtCopying = serverAllowNbtCopying;
        allowNbtClearing = serverAllowNbtClearing;
    }

    public static void reset() {
        synced = false;
    }

    public static boolean allowDelete() {
        return synced ? allowDelete : DPUConfig.allowDelete();
    }

    public static boolean noCreativeSearch() {
        return synced ? noCreativeSearch : DPUConfig.noCreativeSearch();
    }

    /**
     * Whether the server-authoritative configuration has been received for the current connection.
     */
    public static boolean synced() {
        return synced;
    }

    public static boolean easyRecipe() {
        return synced && easyRecipe;
    }

    public static boolean allowNbtCopying() {
        return synced && allowNbtCopying;
    }

    public static boolean allowNbtClearing() {
        return synced && allowNbtClearing;
    }
}
