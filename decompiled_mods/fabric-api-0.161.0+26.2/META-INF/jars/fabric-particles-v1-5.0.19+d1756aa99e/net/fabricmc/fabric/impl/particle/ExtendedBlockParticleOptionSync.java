package net.fabricmc.fabric.impl.particle;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents.Configure;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext.Key;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public class ExtendedBlockParticleOptionSync implements ModInitializer {
   private static final Key<Boolean> ENCODE_FALLBACK = PacketContext.key(Identifier.fromNamespaceAndPath("fabric", "extended_block_particle_fallback"));
   private static final Identifier PACKET_ID = Identifier.fromNamespaceAndPath("fabric", "extended_block_particle_option_sync");

   public void onInitialize() {
      PayloadTypeRegistry.clientboundConfiguration()
         .register(ExtendedBlockParticleOptionSync.DummyPayload.ID, ExtendedBlockParticleOptionSync.DummyPayload.CODEC);
      ServerConfigurationConnectionEvents.CONFIGURE
         .register((Configure)(listener, var1) -> listener.getPacketContext().set(ENCODE_FALLBACK, !ServerConfigurationNetworking.canSend(listener, PACKET_ID)));
   }

   public static boolean shouldEncodeFallback() {
      PacketContext context = PacketContext.get();
      return context == null ? true : (Boolean)context.orElse(ENCODE_FALLBACK, true);
   }

   public record DummyPayload() implements CustomPacketPayload {
      public static final ExtendedBlockParticleOptionSync.DummyPayload INSTANCE = new ExtendedBlockParticleOptionSync.DummyPayload();
      public static final StreamCodec<FriendlyByteBuf, ExtendedBlockParticleOptionSync.DummyPayload> CODEC = StreamCodec.unit(INSTANCE);
      public static final Type<ExtendedBlockParticleOptionSync.DummyPayload> ID = new Type(ExtendedBlockParticleOptionSync.PACKET_ID);

      public Type<? extends CustomPacketPayload> type() {
         return ID;
      }
   }
}
