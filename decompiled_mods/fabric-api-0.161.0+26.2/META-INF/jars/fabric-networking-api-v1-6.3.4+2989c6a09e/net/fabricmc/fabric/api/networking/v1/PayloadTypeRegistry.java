package net.fabricmc.fabric.api.networking.v1;

import java.util.function.IntSupplier;
import net.fabricmc.fabric.impl.networking.PayloadTypeRegistryImpl;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface PayloadTypeRegistry<B extends FriendlyByteBuf> {
   <T extends CustomPacketPayload> TypeAndCodec<? super B, T> register(Type<T> var1, StreamCodec<? super B, T> var2);

   <T extends CustomPacketPayload> TypeAndCodec<? super B, T> registerLarge(Type<T> var1, StreamCodec<? super B, T> var2, int var3);

   <T extends CustomPacketPayload> TypeAndCodec<? super B, T> registerLarge(Type<T> var1, StreamCodec<? super B, T> var2, IntSupplier var3);

   static PayloadTypeRegistry<FriendlyByteBuf> serverboundConfiguration() {
      return PayloadTypeRegistryImpl.SERVERBOUND_CONFIGURATION;
   }

   static PayloadTypeRegistry<FriendlyByteBuf> clientboundConfiguration() {
      return PayloadTypeRegistryImpl.CLIENTBOUND_CONFIGURATION;
   }

   static PayloadTypeRegistry<RegistryFriendlyByteBuf> serverboundPlay() {
      return PayloadTypeRegistryImpl.SERVERBOUND_PLAY;
   }

   static PayloadTypeRegistry<RegistryFriendlyByteBuf> clientboundPlay() {
      return PayloadTypeRegistryImpl.CLIENTBOUND_PLAY;
   }
}
