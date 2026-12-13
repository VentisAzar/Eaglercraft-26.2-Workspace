package net.fabricmc.fabric.impl.attachment.sync;

import java.util.Objects;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.FriendlyByteBufs;
import net.fabricmc.fabric.impl.attachment.AttachmentRegistryImpl;
import net.fabricmc.fabric.impl.attachment.AttachmentTypeImpl;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public record AttachmentChange(AttachmentTargetInfo<?> targetInfo, AttachmentType<?> type, @Nullable Object value) {
   public static final StreamCodec<RegistryFriendlyByteBuf, AttachmentChange> PACKET_CODEC = StreamCodec.ofMember(
      AttachmentChange::encodePacket, AttachmentChange::decodePacket
   );
   private static final boolean DISCONNECT_ON_UNKNOWN_TARGETS = System.getProperty("fabric.attachment.disconnect_on_unknown_targets") != null;
   private static final Logger LOGGER = LoggerFactory.getLogger(AttachmentChange.class);

   private void encodePacket(RegistryFriendlyByteBuf buf) {
      AttachmentTypeImpl<?> type = (AttachmentTypeImpl<?>)this.type;
      AttachmentTargetInfo.PACKET_CODEC.encode(buf, this.targetInfo());
      Identifier.STREAM_CODEC.encode(buf, Objects.requireNonNull(this.type.identifier()));
      if (this.value == null) {
         buf.writeVarInt(1);
         buf.writeBoolean(false);
      } else {
         StreamCodec<? super RegistryFriendlyByteBuf, Object> codec = (StreamCodec<? super RegistryFriendlyByteBuf, Object>)type.streamCodec();
         Objects.requireNonNull(codec, "attachment stream codec cannot be null");
         RegistryFriendlyByteBuf buf2 = new RegistryFriendlyByteBuf(FriendlyByteBufs.create(), buf.registryAccess());
         buf2.writeBoolean(true);
         codec.encode(buf2, this.value);
         validateMaxPayloadSize(type, buf2.readableBytes());
         buf.writeVarInt(buf2.readableBytes());
         buf.writeBytes(buf2);
      }
   }

   private static AttachmentChange decodePacket(RegistryFriendlyByteBuf buf) {
      AttachmentTargetInfo<?> target = (AttachmentTargetInfo<?>)AttachmentTargetInfo.PACKET_CODEC.decode(buf);
      AttachmentTypeImpl<?> type = (AttachmentTypeImpl<?>)AttachmentRegistryImpl.get((Identifier)Identifier.STREAM_CODEC.decode(buf));
      Objects.requireNonNull(type, "attachment type cannot be null");
      int size = buf.readVarInt();
      validateMaxPayloadSize(type, size);
      if (!buf.readBoolean()) {
         return new AttachmentChange(target, type, null);
      }

      StreamCodec<? super RegistryFriendlyByteBuf, Object> codec = (StreamCodec<? super RegistryFriendlyByteBuf, Object>)type.streamCodec();
      Objects.requireNonNull(codec, "attachment stream codec cannot be null");
      return new AttachmentChange(target, type, codec.decode(buf));
   }

   private static void validateMaxPayloadSize(AttachmentTypeImpl<?> type, int length) {
      int maxDataSize = type.maxSyncSize();
      if (length > maxDataSize) {
         throw new IllegalArgumentException(
            "Data for attachment '%s' was too big (%d bytes, over maximum %d)".formatted(type.identifier(), length, maxDataSize)
         );
      }
   }

   public void tryApply(Level level) throws AttachmentSyncException {
      AttachmentTarget target = this.targetInfo.getTarget(level);
      if (target == null) {
         MutableComponent errorMessageComponent = Component.empty();
         errorMessageComponent.append(Component.translatable("fabric-data-attachment-api-v1.unknown-target.title").withStyle(ChatFormatting.RED))
            .append(CommonComponents.NEW_LINE);
         errorMessageComponent.append(CommonComponents.NEW_LINE);
         errorMessageComponent.append(
               Component.translatable(
                  "fabric-data-attachment-api-v1.unknown-target.attachment-identifier",
                  new Object[]{Component.literal(String.valueOf(this.type.identifier())).withStyle(ChatFormatting.YELLOW)}
               )
            )
            .append(CommonComponents.NEW_LINE);
         errorMessageComponent.append(
               Component.translatable(
                  "fabric-data-attachment-api-v1.unknown-target.level",
                  new Object[]{Component.literal(String.valueOf(level.dimension().identifier())).withStyle(ChatFormatting.YELLOW)}
               )
            )
            .append(CommonComponents.NEW_LINE);
         this.targetInfo.appendDebugInformation(errorMessageComponent);
         if (DISCONNECT_ON_UNKNOWN_TARGETS) {
            throw new AttachmentSyncException(errorMessageComponent);
         }

         LOGGER.warn(errorMessageComponent.getString().trim());
      } else {
         target.setAttached(this.type, this.value);
      }
   }

   public AttachmentChange withNewTarget(AttachmentTargetInfo<?> newTargetInfo) {
      return new AttachmentChange(newTargetInfo, this.type, this.value);
   }
}
