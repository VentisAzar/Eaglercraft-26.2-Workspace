package net.mezzdev.config.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.mezzdev.config.server.ServerConfigRuntime;

public final class ConfigFabricClient implements ClientModInitializer {
   public void onInitializeClient() {
      ConfigFabricClientNetwork.register();
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> ServerConfigRuntime.onClientTick());
      ClientPlayConnectionEvents.JOIN.register((Join)(handler, sender, client) -> ServerConfigRuntime.onClientWorldStarted());
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> ServerConfigRuntime.onClientDisconnect());
   }
}
