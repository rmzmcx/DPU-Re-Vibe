package me.superckl.dpu.server;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import me.superckl.dpu.DPUConfig;
import me.superckl.dpu.DPURegistries;
import me.superckl.dpu.common.data.ExclusionEntry;
import me.superckl.dpu.common.data.ExcludifierData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class PickupHandler {

    private final Map<UUID, Map<UUID, Long>> blocked = new HashMap<>();
    private long serverTicks;

    @SubscribeEvent
    public void onPickup(final ItemEntityPickupEvent.Pre event) {
        final Player player = event.getPlayer();
        final ItemEntity entity = event.getItemEntity();
        // NeoForge fires the pre-event before the vanilla pickup-delay and target checks.
        // The original Forge 1.7.10 event was fired only after those checks, so wait here too.
        if (entity.hasPickUpDelay() || entity.getTarget() != null && !entity.getTarget().equals(player.getUUID()))
            return;
        final int delay = DPUConfig.trackTimer();
        if (delay > 0 && this.isBlocked(entity.getUUID(), player.getUUID())) {
            event.setCanPickup(TriState.FALSE);
            return;
        }

        final ItemStack picked = entity.getItem();
        if (picked.isEmpty())
            return;
        final int slots = DPUConfig.hotbarOnly() ? 9 : 36;
        for (int slot = 0; slot < slots; slot++) {
            final ItemStack held = player.getInventory().getItem(slot);
            if (!held.is(DPURegistries.EXCLUDIFIER.get()))
                continue;
            final ExcludifierData data = ExcludifierData.get(held);
            if (data.disabled())
                continue;
            for (final ExclusionEntry entry : data.entries()) {
                if (!ExcludifierData.matches(entry.stack(), picked))
                    continue;
                event.setCanPickup(TriState.FALSE);
                if (DPUConfig.shortenLife())
                    shortenLife(entity, DPUConfig.shortenLifeTo());
                if (DPUConfig.allowDelete() && entry.delete()) {
                    entity.discard();
                    if (player.level() instanceof ServerLevel level)
                        level.sendParticles(ParticleTypes.FLAME, entity.getX(), entity.getY(), entity.getZ(),
                                1 + level.random.nextInt(3), 0.125D, 0.15D, 0.125D, 0.0D);
                } else if (delay > 0) {
                    this.block(entity.getUUID(), player.getUUID(), delay);
                }
                return;
            }
        }
    }

    @SubscribeEvent
    public void onServerTick(final ServerTickEvent.Post event) {
        this.serverTicks++;
        final Iterator<Map.Entry<UUID, Map<UUID, Long>>> outer = this.blocked.entrySet().iterator();
        while (outer.hasNext()) {
            final Map<UUID, Long> players = outer.next().getValue();
            players.entrySet().removeIf(entry -> entry.getValue() <= this.serverTicks);
            if (players.isEmpty())
                outer.remove();
        }
    }

    private boolean isBlocked(final UUID item, final UUID player) {
        final Map<UUID, Long> players = this.blocked.get(item);
        if (players == null)
            return false;
        final Long expiry = players.get(player);
        return expiry != null && expiry > this.serverTicks;
    }

    private void block(final UUID item, final UUID player, final int delay) {
        this.blocked.computeIfAbsent(item, ignored -> new HashMap<>()).put(player, this.serverTicks + delay);
    }

    private static void shortenLife(final ItemEntity entity, final int ticks) {
        final long target = (long) entity.getAge() + ticks;
        if (target < entity.lifespan)
            entity.lifespan = (int) target;
    }
}
