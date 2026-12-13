package com.ishland.c2me.client.uncapvd.common;

import com.ishland.c2me.base.common.network.ExtRenderDistance;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ServerboundPlayChannelEvents;
import net.fabricmc.fabric.api.client.networking.v1.ServerboundPlayChannelEvents.Register;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClientExtNetworking {
   public static final Logger LOGGER = LoggerFactory.getLogger("C2ME ClientExtNetworking");

   public static void sendViewDistance(int viewDistance) {
      if (!Minecraft.getInstance().isSameThread()) {
         new IllegalStateException("Tried to send packet not on client thread!").printStackTrace();
      } else if (catchExceptions(() -> ClientPlayNetworking.canSend(ExtRenderDistance.ID))) {
         LOGGER.info("Changing view distance to {} (play stage)", viewDistance);
         ClientPlayNetworking.send(new ExtRenderDistance(viewDistance));
      } else if (catchExceptions(() -> ClientConfigurationNetworking.canSend(ExtRenderDistance.ID))) {
         LOGGER.info("Changing view distance to {} (config stage)", viewDistance);
         ClientConfigurationNetworking.send(new ExtRenderDistance(viewDistance));
      }
   }

   private static boolean catchExceptions(BooleanSupplier supplier) {
      try {
         return supplier.getAsBoolean();
      } catch (IllegalStateException e) {
         return false;
      }
   }

   public static void registerListeners() {
      ExtRenderDistance.init();
      ServerboundPlayChannelEvents.REGISTER.register((Register)(handler, sender, client, channels) -> {
         if (channels.contains(ExtRenderDistance.ID.id())) {
            if (Config.enableExtRenderDistanceProtocol) {
               LOGGER.info("Joined server with {} support", ExtRenderDistance.ID.id());
               Minecraft.getInstance().execute(() -> Minecraft.getInstance().options.broadcastOptions());
            } else {
               LOGGER.info("Server supports {} but it is disabled in config", ExtRenderDistance.ID.id());
            }
         }
      });
   }
}
