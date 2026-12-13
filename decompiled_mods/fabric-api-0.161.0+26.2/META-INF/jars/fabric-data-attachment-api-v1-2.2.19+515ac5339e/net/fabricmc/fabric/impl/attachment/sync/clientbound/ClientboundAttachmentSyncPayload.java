package net.fabricmc.fabric.impl.attachment.sync.clientbound;

import net.fabricmc.fabric.impl.attachment.sync.AttachmentChange;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public record ClientboundAttachmentSyncPayload(AttachmentChange attachment) implements CustomPacketPayload {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundAttachmentSyncPayload> CODEC = StreamCodec.composite(
      AttachmentChange.PACKET_CODEC, ClientboundAttachmentSyncPayload::attachment, ClientboundAttachmentSyncPayload::new
   );
   public static final Identifier PACKET_ID = Identifier.fromNamespaceAndPath("fabric", "attachment_sync_v1");
   public static final Type<ClientboundAttachmentSyncPayload> TYPE = new Type(PACKET_ID);

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
