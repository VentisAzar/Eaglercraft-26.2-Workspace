package com.ishland.c2me.rewrites.chunksystem.mixin.async_serialization;

import com.ishland.c2me.rewrites.chunksystem.common.async_chunkio.AsyncSerializationUtil;
import com.ishland.c2me.rewrites.chunksystem.common.async_chunkio.ChunkIoMainThreadTaskUtils;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SerializableChunkData.class)
public class MixinChunkSerializer {
   @Shadow
   @Final
   private static Logger LOGGER;

   @WrapOperation(
      method = "read",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/ai/village/poi/PoiManager;checkConsistencyWithBlocks(Lnet/minecraft/core/SectionPos;Lnet/minecraft/world/level/chunk/LevelChunkSection;)V"
      )
   )
   private void onPoiStorageInitForPalette(PoiManager instance, SectionPos sectionPos, LevelChunkSection chunkSection, Operation<Void> original) {
      ChunkIoMainThreadTaskUtils.executeMain(() -> original.call(new Object[]{instance, sectionPos, chunkSection}));
   }

   @WrapOperation(
      method = "copyOf",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;copy()Lnet/minecraft/world/level/chunk/LevelChunkSection;")
   )
   private static LevelChunkSection avoidSectionCopyOnUnload(LevelChunkSection instance, Operation<LevelChunkSection> original) {
      return AsyncSerializationUtil.duringUnloadSerialization.isBound() ? instance : (LevelChunkSection)original.call(new Object[]{instance});
   }
}
