package me.superckl.dpu.client;

import me.superckl.dpu.common.network.DPUPayloads;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientPayloadHandlers {

    private ClientPayloadHandlers() {}

    public static void handleConfigSync(final DPUPayloads.ConfigSync payload, final IPayloadContext context) {
        DPUClientState.update(payload.allowDelete(), payload.noCreativeSearch());
    }
}
