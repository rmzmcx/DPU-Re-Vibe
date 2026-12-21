package me.superckl.dpu.client;

import me.superckl.dpu.DPUConfig;

public final class DPUClientState {

    private static boolean synced;
    private static boolean allowDelete;
    private static boolean noCreativeSearch;

    private DPUClientState() {}

    public static void update(final boolean serverAllowDelete, final boolean serverNoCreativeSearch) {
        synced = true;
        allowDelete = serverAllowDelete;
        noCreativeSearch = serverNoCreativeSearch;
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
}
