package net.fabricmc.fabric.mixin.attachment;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.fabricmc.fabric.impl.attachment.AttachmentTargetImpl;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter.ScopedCollector;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SerializableChunkData.class)
abstract class SerializableChunkDataMixin {
   @Unique
   private static final Logger LOGGER = LoggerFactory.getLogger("SerializableChunkDataMixin");
   @Unique
   private @Nullable CompoundTag attachmentNbtData;

   @Inject(method = "parse", at = @At("RETURN"))
   private static void storeAttachmentNbtData(
      LevelHeightAccessor heightLimitView,
      PalettedContainerFactory arg,
      CompoundTag chunkData,
      CallbackInfoReturnable<SerializableChunkData> cir,
      @Share("attachmentDataNbt") LocalRef<CompoundTag> attachmentDataNbt
   ) {
      SerializableChunkData serializer = (SerializableChunkData)cir.getReturnValue();
      if (serializer != null) {
         CompoundTag attachmentNbtData = (CompoundTag)chunkData.getCompound("fabric:attachments").orElse(null);
         if (attachmentNbtData != null) {
            ((SerializableChunkDataMixin)serializer).attachmentNbtData = attachmentNbtData;
         }
      }
   }

   @Inject(method = "read", at = @At("RETURN"))
   private void setAttachmentDataInChunk(
      ServerLevel serverLevel, PoiManager pointOfInterestStorage, RegionStorageInfo storageKey, ChunkPos chunkPos, CallbackInfoReturnable<ProtoChunk> cir
   ) {
      ProtoChunk chunk = (ProtoChunk)cir.getReturnValue();
      if (chunk != null && this.attachmentNbtData != null) {
         CompoundTag attachmentNbtData = new CompoundTag();
         attachmentNbtData.put("fabric:attachments", this.attachmentNbtData);
         ScopedCollector reporter = new ScopedCollector(LOGGER);

         try {
            ValueInput input = TagValueInput.create(reporter, serverLevel.registryAccess(), attachmentNbtData);
            ((AttachmentTargetImpl)chunk).fabric_readAttachmentsFromNbt(input);
         } catch (Throwable var12) {
            try {
               reporter.close();
            } catch (Throwable var11) {
               var12.addSuppressed(var11);
            }

            throw var12;
         }

         reporter.close();
      }
   }

   @Inject(method = "copyOf", at = @At("RETURN"))
   private static void storeAttachmentNbtData(ServerLevel level, ChunkAccess chunk, CallbackInfoReturnable<SerializableChunkData> cir) {
      ScopedCollector reporter = new ScopedCollector(LOGGER);

      try {
         TagValueOutput output = TagValueOutput.createWithContext(reporter, level.registryAccess());
         ((AttachmentTargetImpl)chunk).fabric_writeAttachmentsToNbt(output);
         CompoundTag attachmentNbtData = (CompoundTag)output.buildResult().getCompound("fabric:attachments").orElse(null);
         if (attachmentNbtData != null) {
            ((SerializableChunkDataMixin)cir.getReturnValue()).attachmentNbtData = attachmentNbtData;
         }
      } catch (Throwable var7) {
         try {
            reporter.close();
         } catch (Throwable var6) {
            var7.addSuppressed(var6);
         }

         throw var7;
      }

      reporter.close();
   }

   @Inject(method = "write", at = @At("RETURN"))
   private void writeChunkAttachments(CallbackInfoReturnable<CompoundTag> cir) {
      if (this.attachmentNbtData != null) {
         ((CompoundTag)cir.getReturnValue()).put("fabric:attachments", this.attachmentNbtData);
      }
   }
}
