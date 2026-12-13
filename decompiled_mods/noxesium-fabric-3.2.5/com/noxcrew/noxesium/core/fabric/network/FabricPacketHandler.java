package com.noxcrew.noxesium.core.fabric.network;

import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.PlayPayloadHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class FabricPacketHandler<T extends CustomPacketPayload> implements PlayPayloadHandler<T> {
   public void receive(T payload, Context context) {
      if (payload instanceof NoxesiumPayload<?> noxesiumPayload) {
         if (NoxesiumMod.getInstance().getConfig().dumpIncomingPackets) {
            NoxesiumMod.getInstance()
               .ensureMain(
                  () -> Minecraft.getInstance()
                     .gui
                     .hud
                     .getChat()
                     .addClientSystemMessage(
                        Component.empty()
                           .append(Component.literal("[NOXESIUM] ").withStyle(Style.EMPTY.withBold(true).withColor(ChatFormatting.RED)))
                           .append(Component.literal("[INCOMING] ").withStyle(Style.EMPTY.withBold(true).withColor(ChatFormatting.YELLOW)))
                           .append(Component.literal(noxesiumPayload.value().toString()).withStyle(Style.EMPTY.withBold(false).withColor(ChatFormatting.WHITE)))
                     )
               );
         }

         if (noxesiumPayload.noxesiumType().getGroup().hasListeners()) {
            noxesiumPayload.noxesiumType().getGroup().handle(context.player().getUUID(), noxesiumPayload.value());
         }
      }
   }
}
