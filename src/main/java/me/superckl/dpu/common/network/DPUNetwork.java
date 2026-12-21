package me.superckl.dpu.common.network;

import me.superckl.dpu.client.ClientPayloadHandlers;
import me.superckl.dpu.common.handler.ExcludifierActions;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class DPUNetwork {

    private DPUNetwork() {}

    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("4");
        registrar.playToServer(DPUPayloads.AddExclusion.TYPE, DPUPayloads.AddExclusion.STREAM_CODEC,
                ExcludifierActions::handleAdd);
        registrar.playToServer(DPUPayloads.RemoveExclusions.TYPE, DPUPayloads.RemoveExclusions.STREAM_CODEC,
                ExcludifierActions::handleRemoveAll);
        registrar.playToServer(DPUPayloads.SetDeletion.TYPE, DPUPayloads.SetDeletion.STREAM_CODEC,
                ExcludifierActions::handleSetDeletion);
        registrar.playToServer(DPUPayloads.ToggleDisabled.TYPE, DPUPayloads.ToggleDisabled.STREAM_CODEC,
                ExcludifierActions::handleToggleDisabled);
        registrar.playToClient(DPUPayloads.ConfigSync.TYPE, DPUPayloads.ConfigSync.STREAM_CODEC,
                ClientPayloadHandlers::handleConfigSync);
    }
}
