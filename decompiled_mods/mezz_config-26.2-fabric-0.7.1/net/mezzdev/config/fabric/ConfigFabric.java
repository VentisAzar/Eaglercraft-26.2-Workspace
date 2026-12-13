package net.mezzdev.config.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.mezzdev.config.minecraft.MinecraftConfigRuntime;
import net.mezzdev.config.server.ServerConfigRuntime;

public final class ConfigFabric implements ModInitializer {
   public void onInitialize() {
      registerCommonServerSupport();
   }

   public static void registerCommonServerSupport() {
      ConfigFabricNetwork.register();
      ServerLifecycleEvents.SERVER_STARTED.register(MinecraftConfigRuntime::onServerStarted);
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)server -> ServerConfigRuntime.onServerStopped());
      ServerPlayConnectionEvents.JOIN.register((Join)(handler, sender, server) -> MinecraftConfigRuntime.onPlayerJoin(handler.player));
   }
}
