package me.superckl.dpu.client;

import me.superckl.dpu.DPUMod;
import me.superckl.dpu.DPURegistries;
import me.superckl.dpu.common.network.DPUPayloads;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = DPUMod.MOD_ID, dist = Dist.CLIENT)
public final class DPUClient {

    public DPUClient(final IEventBus modEventBus, final ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(DPUClient::registerScreens);
        modEventBus.addListener(DPUClient::registerKeyMappings);
        NeoForge.EVENT_BUS.addListener(DPUClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(DPUClient::onLoggingOut);
    }

    private static void registerScreens(final RegisterMenuScreensEvent event) {
        event.register(DPURegistries.EXCLUDIFIER_MENU.get(), ExcludifierScreen::new);
    }

    private static void registerKeyMappings(final RegisterKeyMappingsEvent event) {
        event.register(DPUKeyMappings.DISABLE_EXCLUDE);
    }

    private static void onClientTick(final ClientTickEvent.Post event) {
        final Minecraft minecraft = Minecraft.getInstance();
        while (DPUKeyMappings.DISABLE_EXCLUDE.consumeClick()) {
            if (minecraft.screen != null || minecraft.player == null)
                continue;
            if (minecraft.player.getMainHandItem().is(DPURegistries.EXCLUDIFIER.get()))
                PacketDistributor.sendToServer(DPUPayloads.ToggleDisabled.INSTANCE);
        }
    }

    private static void onLoggingOut(final ClientPlayerNetworkEvent.LoggingOut event) {
        DPUClientState.reset();
    }
}
