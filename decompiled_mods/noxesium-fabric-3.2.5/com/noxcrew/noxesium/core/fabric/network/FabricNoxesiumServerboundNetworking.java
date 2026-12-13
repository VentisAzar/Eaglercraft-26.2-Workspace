package com.noxcrew.noxesium.core.fabric.network;

import com.noxcrew.noxesium.api.NoxesiumApi;
import com.noxcrew.noxesium.api.network.ConnectionProtocolType;
import com.noxcrew.noxesium.api.network.NoxesiumPacket;
import com.noxcrew.noxesium.api.network.NoxesiumServerboundNetworking;
import com.noxcrew.noxesium.api.network.handshake.HandshakeState;
import com.noxcrew.noxesium.api.network.handshake.serverbound.ServerboundLazyPacketsPacket;
import com.noxcrew.noxesium.api.network.payload.NoxesiumPayloadGroup;
import com.noxcrew.noxesium.api.network.payload.NoxesiumPayloadType;
import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import java.util.Set;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.impl.networking.PayloadTypeRegistryImpl;
import net.fabricmc.fabric.impl.networking.client.ClientNetworkingImpl;
import net.kyori.adventure.key.Key;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class FabricNoxesiumServerboundNetworking extends NoxesiumServerboundNetworking {
   public <T extends NoxesiumPacket> NoxesiumPayloadType<T> createPayloadType(
      @NotNull NoxesiumPayloadGroup group, @NotNull Key id, @NotNull Class<T> clazz, boolean clientToServer
   ) {
      return new FabricPayloadType<>(group, id, clazz, clientToServer);
   }

   @NotNull
   public ConnectionProtocolType getMinecraftProtocol() {
      if (ClientNetworkingImpl.getClientPlayAddon() != null) {
         return ConnectionProtocolType.PLAY;
      } else {
         return ClientNetworkingImpl.getClientConfigurationAddon() != null ? ConnectionProtocolType.CONFIGURATION : ConnectionProtocolType.NONE;
      }
   }

   public <T extends NoxesiumPacket> boolean canSend(@NotNull NoxesiumPayloadType<T> type) {
      Identifier identifier = Identifier.parse(type.id().asString());

      try {
         return this.getMinecraftProtocol() == ConnectionProtocolType.PLAY
            && ClientPlayNetworking.canSend(identifier)
            && ((PayloadTypeRegistryImpl)PayloadTypeRegistry.serverboundPlay()).get(identifier) != null;
      } catch (Exception e) {
         NoxesiumApi.getLogger().error("Failed to determine if packet of type '{}' can be sent", type);
         return false;
      }
   }

   public <T extends NoxesiumPacket> void send(@NotNull NoxesiumPayloadType<T> type, T payload) {
      if (NoxesiumMod.getInstance().getConfig().dumpOutgoingPackets && Minecraft.getInstance().player != null) {
         NoxesiumMod.getInstance()
            .ensureMain(
               () -> Minecraft.getInstance()
                  .gui
                  .hud
                  .getChat()
                  .addClientSystemMessage(
                     Component.empty()
                        .append(Component.literal("[NOXESIUM] ").withStyle(Style.EMPTY.withBold(true).withColor(ChatFormatting.RED)))
                        .append(Component.literal("[OUTGOING] ").withStyle(Style.EMPTY.withBold(true).withColor(ChatFormatting.AQUA)))
                        .append(Component.literal(payload.toString()).withStyle(Style.EMPTY.withBold(false).withColor(ChatFormatting.WHITE)))
                  )
            );
      }

      if (type instanceof FabricPayloadType) {
         NoxesiumPayload<? super T> fabricPayload = new NoxesiumPayload<>((FabricPayloadType<? super T>)type, payload);
         switch (this.getMinecraftProtocol()) {
            case CONFIGURATION:
               ClientConfigurationNetworking.send(fabricPayload);
               break;
            case PLAY:
               ClientPlayNetworking.send(fabricPayload);
               break;
            default:
               NoxesiumApi.getLogger().error("Cannot send payload when not in a configured protocol");
         }
      } else {
         throw new UnsupportedOperationException(
            "Attempted to send payload of type '" + type.getClass() + "' with Noxesium, which requires FabricPayloadType objects!"
         );
      }
   }

   public void markLazyActive(NoxesiumPayloadGroup payloadGroup) {
      FabricNoxesiumClientHandshaker handshaker = NoxesiumMod.getInstance().getHandshaker();
      if (handshaker != null && handshaker.getHandshakeState() != HandshakeState.NONE) {
         send(new ServerboundLazyPacketsPacket(Set.of(payloadGroup.groupId())));
      }
   }
}
