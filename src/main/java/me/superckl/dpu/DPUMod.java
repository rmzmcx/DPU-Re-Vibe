package me.superckl.dpu;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import me.superckl.dpu.common.network.DPUNetwork;
import me.superckl.dpu.common.network.DPUPayloads;
import me.superckl.dpu.server.PickupHandler;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

@Mod(DPUMod.MOD_ID)
public final class DPUMod {

    public static final String MOD_ID = "dpu";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DPUMod(final IEventBus modEventBus, final ModContainer modContainer) {
        DPURegistries.register(modEventBus);
        modEventBus.addListener(DPUNetwork::register);
        modEventBus.addListener(DPUMod::onConfigReloading);
        modContainer.registerConfig(ModConfig.Type.COMMON, DPUConfig.SPEC);

        NeoForge.EVENT_BUS.register(new PickupHandler());
        NeoForge.EVENT_BUS.addListener(DPUMod::onPlayerLogin);
    }

    private static void onPlayerLogin(final PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer)
            sendConfig();
    }

    private static void onConfigReloading(final ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == DPUConfig.SPEC)
            sendConfig();
    }

    private static void sendConfig() {
        if (ServerLifecycleHooks.getCurrentServer() != null)
            PacketDistributor.sendToAllPlayers(
                    new DPUPayloads.ConfigSync(DPUConfig.allowDelete(), DPUConfig.noCreativeSearch(),
                            DPUConfig.easyRecipe(), DPUConfig.allowNbtCopying(), DPUConfig.allowNbtClearing()));
    }
}
