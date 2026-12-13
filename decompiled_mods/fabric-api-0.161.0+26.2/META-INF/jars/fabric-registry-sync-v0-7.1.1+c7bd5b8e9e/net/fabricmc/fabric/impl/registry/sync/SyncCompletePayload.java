package net.fabricmc.fabric.impl.registry.sync;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public class SyncCompletePayload implements CustomPacketPayload {
   public static final SyncCompletePayload INSTANCE = new SyncCompletePayload();
   public static final Type<SyncCompletePayload> ID = new Type(Identifier.fromNamespaceAndPath("fabric", "registry/sync/complete"));
   public static final StreamCodec<FriendlyByteBuf, SyncCompletePayload> CODEC = StreamCodec.unit(INSTANCE);

   private SyncCompletePayload() {
   }

   public Type<? extends CustomPacketPayload> type() {
      return ID;
   }
}
