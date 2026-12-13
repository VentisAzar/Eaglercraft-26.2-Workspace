package dev.architectury.networking.client.fabric;

import com.mojang.logging.LogUtils;
import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.fabric.NetworkManagerImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.PlayPayloadHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientNetworkManagerImpl {
   private static final Logger LOGGER = LogUtils.getLogger();

   public static <T extends CustomPacketPayload> void registerS2C(
      Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, NetworkManager.NetworkReceiver<T> receiver
   ) {
      LOGGER.info("Registering S2C receiver with id {}", type.id());
      ClientPlayNetworking.registerGlobalReceiver(type, new ClientNetworkManagerImpl.ClientPlayPayloadHandler<>(receiver));
   }

   @Environment(EnvType.CLIENT)
   static class ClientPlayPayloadHandler<T extends CustomPacketPayload> implements PlayPayloadHandler<T> {
      private final NetworkManager.NetworkReceiver<T> receiver;

      ClientPlayPayloadHandler(NetworkManager.NetworkReceiver<T> receiver) {
         this.receiver = receiver;
      }

      public void receive(T payload, Context fabricContext) {
         NetworkManager.PacketContext context = NetworkManagerImpl.context(fabricContext.player(), fabricContext.client(), true);
         this.receiver.receive(payload, context);
      }
   }
}
