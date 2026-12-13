package mezz.jei.fabric.network;

import java.util.function.BiConsumer;
import mezz.jei.common.network.ClientPacketContext;
import mezz.jei.common.network.IConnectionToServer;
import mezz.jei.common.network.packets.PacketCheatPermission;
import mezz.jei.common.network.packets.PacketRecipeTransferResult;
import mezz.jei.common.network.packets.PlayToClientPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.PlayPayloadHandler;

public final class ClientNetworkHandler {
   private ClientNetworkHandler() {
   }

   public static void registerClientPacketHandler(IConnectionToServer connection) {
      ClientPlayNetworking.registerGlobalReceiver(PacketCheatPermission.TYPE, wrapClientHandler(connection, PacketCheatPermission::process));
      ClientPlayNetworking.registerGlobalReceiver(PacketRecipeTransferResult.TYPE, wrapClientHandler(connection, PacketRecipeTransferResult::process));
   }

   private static <T extends PlayToClientPacket<T>> PlayPayloadHandler<T> wrapClientHandler(
      IConnectionToServer connection, BiConsumer<T, ClientPacketContext> consumer
   ) {
      return (t, payloadContext) -> {
         ClientPacketContext clientPacketContext = new ClientPacketContext(payloadContext.player(), connection);
         consumer.accept((T)t, clientPacketContext);
      };
   }
}
