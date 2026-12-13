package dev.imb11.mru.sync.client;

import dev.imb11.mru.sync.SyncedConfig;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.minecraft.client.Minecraft;

public final class SyncClientNetworking {
   private SyncClientNetworking() {
   }

   public static void init() {
      for (SyncedConfig<?> config : SyncedConfig.all()) {
         ClientPlayNetworking.registerGlobalReceiver(config.syncType(), (payload, context) -> receive(config, payload.json()));
      }

      ClientPlayConnectionEvents.JOIN
         .register(
            (Join)(handler, sender, client) -> SyncedConfig.all()
               .forEach(configx -> configx.setServerPresent(ClientPlayNetworking.canSend(configx.updateType())))
         );
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> SyncedConfig.all().forEach(SyncedConfig::clearRemote));
   }

   public static void receive(SyncedConfig<?> config, String json) {
      if (!Minecraft.getInstance().isLocalServer()) {
         config.receiveSync(json);
      }
   }

   public static <T> void requestUpdate(SyncedConfig<T> config, T value) {
      if (ClientPlayNetworking.canSend(config.updateType())) {
         ClientPlayNetworking.send(new SyncedConfig.Payload(config.updateType(), config.serialize(value)));
      }
   }

   public static boolean canEdit(SyncedConfig<?> config) {
      if (!config.isRemote()) {
         return true;
      }

      Minecraft minecraft = Minecraft.getInstance();
      return minecraft.player != null && minecraft.player.canUseGameMasterBlocks();
   }
}
