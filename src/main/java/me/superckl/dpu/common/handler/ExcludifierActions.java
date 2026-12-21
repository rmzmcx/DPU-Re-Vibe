package me.superckl.dpu.common.handler;

import java.util.TreeSet;

import me.superckl.dpu.DPUConfig;
import me.superckl.dpu.DPURegistries;
import me.superckl.dpu.common.data.ExclusionEntry;
import me.superckl.dpu.common.data.ExcludifierData;
import me.superckl.dpu.common.menu.ExcludifierMenu;
import me.superckl.dpu.common.network.DPUPayloads;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ExcludifierActions {

    private ExcludifierActions() {}

    public static void handleAdd(final DPUPayloads.AddExclusion payload, final IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !canEdit(player))
            return;
        if (payload.fromSearch() && DPUConfig.noCreativeSearch())
            return;
        final ItemStack held = player.getMainHandItem();
        final ExcludifierData data = ExcludifierData.get(held);
        final boolean delete = payload.delete() && DPUConfig.allowDelete();
        final ExcludifierData updated = data.add(ExclusionEntry.of(payload.stack(), delete));
        commit(player, held, updated, data);
    }

    public static void handleRemoveAll(final DPUPayloads.RemoveExclusions payload, final IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !canEdit(player))
            return;
        final ItemStack held = player.getMainHandItem();
        final ExcludifierData data = ExcludifierData.get(held);
        ExcludifierData updated = data;
        for (final int index : new TreeSet<>(payload.indices()).descendingSet())
            updated = updated.remove(index);
        commit(player, held, updated, data);
    }

    public static void handleSetDeletion(final DPUPayloads.SetDeletion payload, final IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !canEdit(player) || !DPUConfig.allowDelete())
            return;
        final ItemStack held = player.getMainHandItem();
        final ExcludifierData data = ExcludifierData.get(held);
        commit(player, held, data.withDelete(payload.index(), payload.delete()), data);
    }

    public static void handleToggleDisabled(final DPUPayloads.ToggleDisabled payload, final IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player))
            return;
        final ItemStack held = player.getMainHandItem();
        if (!held.is(DPURegistries.EXCLUDIFIER.get()))
            return;
        final ExcludifierData data = ExcludifierData.get(held);
        commit(player, held, data.withDisabled(!data.disabled()), data);
    }

    private static boolean canEdit(final ServerPlayer player) {
        return player.containerMenu instanceof ExcludifierMenu
                && player.getMainHandItem().is(DPURegistries.EXCLUDIFIER.get());
    }

    private static void commit(final ServerPlayer player, final ItemStack held, final ExcludifierData updated,
            final ExcludifierData previous) {
        if (updated == previous)
            return;
        ExcludifierData.set(held, updated);
        player.inventoryMenu.broadcastChanges();
        if (player.containerMenu instanceof ExcludifierMenu menu)
            menu.broadcastChanges();
    }
}
