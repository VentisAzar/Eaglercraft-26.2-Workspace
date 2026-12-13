package net.fabricmc.fabric.impl.networking;

import net.minecraft.network.FriendlyByteBuf;

public interface FabricCustomPayloadStreamCodec<B extends FriendlyByteBuf> {
   void fabric_setCustomPayloadTypeProvider(CustomPayloadTypeProvider<B> var1);
}
