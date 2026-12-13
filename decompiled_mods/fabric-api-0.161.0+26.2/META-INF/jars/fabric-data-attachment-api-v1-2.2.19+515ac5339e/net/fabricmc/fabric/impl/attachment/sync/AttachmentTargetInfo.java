package net.fabricmc.fabric.impl.attachment.sync;

import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.bytes.Byte2ObjectArrayMap;
import it.unimi.dsi.fastutil.bytes.Byte2ObjectMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.GlobalAttachments;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jspecify.annotations.Nullable;

public sealed interface AttachmentTargetInfo<T>
   permits AttachmentTargetInfo.BlockEntityTarget,
   AttachmentTargetInfo.EntityTarget,
   AttachmentTargetInfo.ChunkTarget,
   AttachmentTargetInfo.LevelTarget,
   AttachmentTargetInfo.GlobalTarget {
   int MAX_SIZE_IN_BYTES = 9;
   StreamCodec<ByteBuf, AttachmentTargetInfo<?>> PACKET_CODEC = ByteBufCodecs.BYTE
      .dispatch(AttachmentTargetInfo::getId, AttachmentTargetInfo.Type::streamCodecFromId);

   AttachmentTargetInfo.Type<T> getType();

   default byte getId() {
      return this.getType().id;
   }

   @Nullable AttachmentTarget getTarget(Level var1);

   void appendDebugInformation(MutableComponent var1);

   record BlockEntityTarget(BlockPos pos) implements AttachmentTargetInfo<BlockEntity> {
      static final StreamCodec<ByteBuf, AttachmentTargetInfo.BlockEntityTarget> PACKET_CODEC = StreamCodec.composite(
         BlockPos.STREAM_CODEC, AttachmentTargetInfo.BlockEntityTarget::pos, AttachmentTargetInfo.BlockEntityTarget::new
      );

      @Override
      public AttachmentTargetInfo.Type<BlockEntity> getType() {
         return AttachmentTargetInfo.Type.BLOCK_ENTITY;
      }

      @Override
      public AttachmentTarget getTarget(Level level) {
         return level.getBlockEntity(this.pos);
      }

      @Override
      public void appendDebugInformation(MutableComponent component) {
         component.append(
               Component.translatable(
                  "fabric-data-attachment-api-v1.unknown-target.target-type",
                  new Object[]{
                     Component.translatable("fabric-data-attachment-api-v1.unknown-target.target-type.block-entity").withStyle(ChatFormatting.YELLOW)
                  }
               )
            )
            .append(CommonComponents.NEW_LINE);
         component.append(
               Component.translatable(
                  "fabric-data-attachment-api-v1.unknown-target.block-entity-position",
                  new Object[]{Component.literal(this.pos.toShortString()).withStyle(ChatFormatting.YELLOW)}
               )
            )
            .append(CommonComponents.NEW_LINE);
      }
   }

   record ChunkTarget(ChunkPos pos) implements AttachmentTargetInfo<ChunkAccess> {
      static final StreamCodec<ByteBuf, AttachmentTargetInfo.ChunkTarget> PACKET_CODEC = ByteBufCodecs.VAR_LONG
         .map(ChunkPos::unpack, ChunkPos::pack)
         .map(AttachmentTargetInfo.ChunkTarget::new, AttachmentTargetInfo.ChunkTarget::pos);

      @Override
      public AttachmentTargetInfo.Type<ChunkAccess> getType() {
         return AttachmentTargetInfo.Type.CHUNK;
      }

      @Override
      public AttachmentTarget getTarget(Level level) {
         return level.getChunk(this.pos.x(), this.pos.z(), ChunkStatus.FULL, false);
      }

      @Override
      public void appendDebugInformation(MutableComponent component) {
         component.append(
               Component.translatable(
                  "fabric-data-attachment-api-v1.unknown-target.target-type",
                  new Object[]{Component.translatable("fabric-data-attachment-api-v1.unknown-target.target-type.chunk").withStyle(ChatFormatting.YELLOW)}
               )
            )
            .append(CommonComponents.NEW_LINE);
         component.append(
               Component.translatable(
                  "fabric-data-attachment-api-v1.unknown-target.chunk-position",
                  new Object[]{Component.literal(this.pos.x() + ", " + this.pos.z()).withStyle(ChatFormatting.YELLOW)}
               )
            )
            .append(CommonComponents.NEW_LINE);
      }
   }

   record EntityTarget(int networkId) implements AttachmentTargetInfo<Entity> {
      static final StreamCodec<ByteBuf, AttachmentTargetInfo.EntityTarget> PACKET_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, AttachmentTargetInfo.EntityTarget::networkId, AttachmentTargetInfo.EntityTarget::new
      );

      @Override
      public AttachmentTargetInfo.Type<Entity> getType() {
         return AttachmentTargetInfo.Type.ENTITY;
      }

      @Override
      public AttachmentTarget getTarget(Level level) {
         return level.getEntity(this.networkId);
      }

      @Override
      public void appendDebugInformation(MutableComponent component) {
         component.append(
               Component.translatable(
                  "fabric-data-attachment-api-v1.unknown-target.target-type",
                  new Object[]{Component.translatable("fabric-data-attachment-api-v1.unknown-target.target-type.entity").withStyle(ChatFormatting.YELLOW)}
               )
            )
            .append(CommonComponents.NEW_LINE);
         component.append(
               Component.translatable(
                  "fabric-data-attachment-api-v1.unknown-target.entity-network-id",
                  new Object[]{Component.literal(String.valueOf(this.networkId)).withStyle(ChatFormatting.YELLOW)}
               )
            )
            .append(CommonComponents.NEW_LINE);
      }
   }

   final class GlobalTarget implements AttachmentTargetInfo<GlobalAttachments> {
      public static final AttachmentTargetInfo.GlobalTarget INSTANCE = new AttachmentTargetInfo.GlobalTarget();
      static final StreamCodec<ByteBuf, AttachmentTargetInfo.GlobalTarget> PACKET_CODEC = StreamCodec.unit(INSTANCE);

      private GlobalTarget() {
      }

      @Override
      public AttachmentTargetInfo.Type<GlobalAttachments> getType() {
         return AttachmentTargetInfo.Type.GLOBAL;
      }

      @Override
      public AttachmentTarget getTarget(Level level) {
         return level.globalAttachments();
      }

      @Override
      public void appendDebugInformation(MutableComponent component) {
         component.append(
               Component.translatable(
                  "fabric-data-attachment-api-v1.unknown-target.target-type",
                  new Object[]{Component.translatable("fabric-data-attachment-api-v1.unknown-target.target-type.global").withStyle(ChatFormatting.YELLOW)}
               )
            )
            .append(CommonComponents.NEW_LINE);
      }
   }

   final class LevelTarget implements AttachmentTargetInfo<Level> {
      public static final AttachmentTargetInfo.LevelTarget INSTANCE = new AttachmentTargetInfo.LevelTarget();
      static final StreamCodec<ByteBuf, AttachmentTargetInfo.LevelTarget> PACKET_CODEC = StreamCodec.unit(INSTANCE);

      private LevelTarget() {
      }

      @Override
      public AttachmentTargetInfo.Type<Level> getType() {
         return AttachmentTargetInfo.Type.WORLD;
      }

      @Override
      public AttachmentTarget getTarget(Level level) {
         return level;
      }

      @Override
      public void appendDebugInformation(MutableComponent component) {
         component.append(
               Component.translatable(
                  "fabric-data-attachment-api-v1.unknown-target.target-type",
                  new Object[]{Component.translatable("fabric-data-attachment-api-v1.unknown-target.target-type.level").withStyle(ChatFormatting.YELLOW)}
               )
            )
            .append(CommonComponents.NEW_LINE);
      }
   }

   record Type<T>(byte id, StreamCodec<ByteBuf, ? extends AttachmentTargetInfo<T>> streamCodec) {
      static Byte2ObjectMap<AttachmentTargetInfo.Type<?>> TYPES = new Byte2ObjectArrayMap();
      static AttachmentTargetInfo.Type<BlockEntity> BLOCK_ENTITY = new AttachmentTargetInfo.Type<>((byte)0, AttachmentTargetInfo.BlockEntityTarget.PACKET_CODEC);
      static AttachmentTargetInfo.Type<Entity> ENTITY = new AttachmentTargetInfo.Type<>((byte)1, AttachmentTargetInfo.EntityTarget.PACKET_CODEC);
      static AttachmentTargetInfo.Type<ChunkAccess> CHUNK = new AttachmentTargetInfo.Type<>((byte)2, AttachmentTargetInfo.ChunkTarget.PACKET_CODEC);
      static AttachmentTargetInfo.Type<Level> WORLD = new AttachmentTargetInfo.Type<>((byte)3, AttachmentTargetInfo.LevelTarget.PACKET_CODEC);
      static AttachmentTargetInfo.Type<GlobalAttachments> GLOBAL = new AttachmentTargetInfo.Type<>((byte)4, AttachmentTargetInfo.GlobalTarget.PACKET_CODEC);

      public Type {
         TYPES.put(id, this);
      }

      static StreamCodec<ByteBuf, ? extends AttachmentTargetInfo<?>> streamCodecFromId(byte id) {
         return ((AttachmentTargetInfo.Type)TYPES.get(id)).streamCodec;
      }
   }
}
