package me.superckl.dpu.client;

import me.superckl.dpu.compat.jei.JeiCompat;
import me.superckl.dpu.common.network.DPUPayloads;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientPayloadHandlers {

    private ClientPayloadHandlers() {}

    public static void handleConfigSync(final DPUPayloads.ConfigSync payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            DPUClientState.update(payload.allowDelete(), payload.noCreativeSearch(), payload.easyRecipe(),
                    payload.allowNbtCopying(), payload.allowNbtClearing());
            JeiCompat.onServerConfigSynced();
        });
    }
}
