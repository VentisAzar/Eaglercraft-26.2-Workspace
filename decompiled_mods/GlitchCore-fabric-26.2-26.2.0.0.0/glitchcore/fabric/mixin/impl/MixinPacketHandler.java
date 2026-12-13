package glitchcore.fabric.mixin.impl;

import glitchcore.fabric.network.GCPayloadFactory;
import glitchcore.fabric.network.ICustomPayloadPacketHandler;
import glitchcore.network.CustomPacket;
import glitchcore.network.PacketHandler;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.jodah.typetools.TypeResolver;
import net.jodah.typetools.TypeResolver.Unknown;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = PacketHandler.class, remap = false, priority = 0)
public abstract class MixinPacketHandler implements ICustomPayloadPacketHandler {
   @Shadow
   @Final
   private Identifier channelName;
   @Unique
   private Map<Class<?>, GCPayloadFactory> factories = new HashMap<>();

   @Overwrite
   public <T extends CustomPacket<T>> void register(Identifier name, CustomPacket<T> packet) {
      this.factories.put(getPacketDataType(packet), this.createPayloadFactory(name, packet));
   }

   @Overwrite
   public <T extends CustomPacket<T>> void sendToPlayer(T packet, ServerPlayer player) {
      CustomPacketPayload payload = this.createCustomPacketPayload(packet);
      switch (packet.getPhase()) {
         case PLAY:
            ServerPlayNetworking.send(player, payload);
            return;
         default:
            throw new UnsupportedOperationException("Attempted to send packet with unsupported phase " + packet.getPhase());
      }
   }

   @Overwrite
   public <T extends CustomPacket<T>> void sendToAll(T packet, MinecraftServer server) {
      CustomPacketPayload payload = this.createCustomPacketPayload(packet);
      switch (packet.getPhase()) {
         case PLAY:
            server.getPlayerList().broadcastAll(ServerPlayNetworking.createClientboundPacket(payload));
            return;
         default:
            throw new UnsupportedOperationException("Attempted to send packet with unsupported phase " + packet.getPhase());
      }
   }

   @Overwrite
   public <T extends CustomPacket<T>> void sendToHandler(T packet, ServerConfigurationPacketListenerImpl handler) {
      CustomPacketPayload payload = this.createCustomPacketPayload(packet);
      switch (packet.getPhase()) {
         case CONFIGURATION:
            ServerConfigurationNetworking.send(handler, payload);
            return;
         default:
            throw new UnsupportedOperationException("Attempted to send packet with unsupported phase " + packet.getPhase());
      }
   }

   @Overwrite
   public <T extends CustomPacket<T>> void sendToServer(T packet) {
      throw new UnsupportedOperationException("Attempted to call sendToServer from server");
   }

   @Overwrite
   private void init() {
   }

   @Override
   public <T extends CustomPacket<T>> CustomPacketPayload createCustomPacketPayload(T packet) {
      Class<?> dataType = getPacketDataType(packet);
      if (!this.factories.containsKey(dataType)) {
         throw new RuntimeException("Unregistered packet of type " + dataType);
      } else {
         return this.factories.get(dataType).createPayload(packet);
      }
   }

   private static <T extends CustomPacket<T>> Class<?> getPacketDataType(CustomPacket<T> packet) {
      Class<T> dataType = TypeResolver.resolveRawArgument(CustomPacket.class, packet.getClass());
      if (dataType == Unknown.class) {
         throw new IllegalStateException("Failed to resolve packet data type: " + packet);
      } else {
         return dataType;
      }
   }
}
