package com.minelittlepony.mson.impl;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraft.server.packs.resources.PreparableReloadListener;

@Mod("mson")
public final class MsonMod {
    public static final boolean DEBUG = Boolean.getBoolean("mson.debug");

    public MsonMod() {
        if (ModList.get().isLoaded("physicsmod")) {
            // Fabric entrypoints do not exist on NeoForge; keep detection for future integration.
            MsonImpl.LOGGER.debug("Detected physicsmod; optional NeoForge integration is not wired yet.");
        }

        if (DEBUG) {
            Test.init();
        }
    }

    @EventBusSubscriber(modid = "mson", value = Dist.CLIENT)
    public static final class ClientEvents {
        @SubscribeEvent
        public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
            // Auto-wire once MsonImpl is fully ported to NeoForge reload listener API.
            if (MsonImpl.INSTANCE instanceof PreparableReloadListener listener) {
                event.registerReloadListener(listener);
            }
        }
    }
}
