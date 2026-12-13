package com.geckolib;

import com.geckolib.cache.GeckoLibResources;
import com.geckolib.network.packet.MultiloaderPacket;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.packs.PackType;
import org.jetbrains.annotations.ApiStatus.Internal;

public class GeckoLibClient implements ClientModInitializer {
   public void onInitializeClient() {
      ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(GeckoLibResources.RELOAD_LISTENER_ID, new GeckoLibResources());
   }

   @Internal
   public static <P extends MultiloaderPacket> void registerPacket(Type<P> packetType) {
      ClientPlayNetworking.registerGlobalReceiver(packetType, (packet, context) -> packet.receiveMessage(context.player(), context.client()::execute));
   }
}
