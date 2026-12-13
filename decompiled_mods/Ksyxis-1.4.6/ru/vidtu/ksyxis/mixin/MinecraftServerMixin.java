package ru.vidtu.ksyxis.mixin;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.vidtu.ksyxis.CompatHacks;

@Mixin(targets = {"net.minecraft.server.MinecraftServer", "net.minecraft.src.C_4977_"}, remap = false)
@Pseudo
public final class MinecraftServerMixin {
   @Unique
   private static final Logger KSYXIS_LOGGER = LogManager.getLogger("Ksyxis/MinecraftServerMixin");

   private MinecraftServerMixin() {
   }

   @ModifyVariable(
      method = {
            "prepareLevels(Lnet/minecraft/server/level/progress/ChunkProgressListener;)V",
            "prepareStartRegion(Lnet/minecraft/server/WorldGenerationProgressListener;)V",
            "method_3774(Lnet/minecraft/class_3949;)V"
      },
      at = @At("STORE"),
      remap = false,
      require = 0,
      expect = 0,
      index = 5
   )
   private int ksyxis_prepareLevels_spawnChunkRadius_getInt(int spawnChunks) {
      return 0;
   }

   @Inject(
      method = {
            "prepareLevels()V",
            "prepareLevels(Lnet/minecraft/server/level/progress/ChunkProgressListener;)V",
            "prepareStartRegion()V",
            "prepareStartRegion(Lnet/minecraft/server/WorldGenerationProgressListener;)V",
            "loadInitialChunks(Lnet/minecraft/world/chunk/listener/IChunkStatusListener;)V",
            "initialWorldChunkLoad(Lnet/minecraft/world/storage/WorldSavedDataStorage;)V",
            "initialWorldChunkLoad()V",
            "prepareWorlds()V",
            "prepareWorlds(Lnet/minecraft/world/storage/DimensionDataStorage;)V",
            "method_3774()V",
            "method_3774(Lnet/minecraft/class_3949;)V",
            "func_213186_a(Lnet/minecraft/world/chunk/listener/IChunkStatusListener;)V",
            "m_129940_(Lnet/minecraft/src/C_21_;)V",
            "m_129940_(Lnet/minecraft/server/level/progress/ChunkProgressListener;)V",
            "m_wcdfzsgy(Lnet/minecraft/unmapped/C_jnfclwgd;)V",
            "m_4020281(Lnet/minecraft/unmapped/C_8054043;)V",
            "m_4020281()V",
            "method_20317(Lnet/minecraft/class_4070;)V",
            "method_3019()V",
            "func_71222_d(Lnet/minecraft/world/storage/WorldSavedDataStorage;)V",
            "func_71222_d()V"
      },
      at = @At("HEAD"),
      remap = false,
      require = 0,
      expect = 0
   )
   private void ksyxis_prepareLevels_head(CallbackInfo ci) {
      KSYXIS_LOGGER.info(
         "Ksyxis: Speeding up the world loading... Delete the mod, if it got stuck after this message. ({} {})",
         new Object[]{this.getClass().getName(), ci.getId()}
      );
   }

   @ModifyConstant(
      method = {
            "prepareLevels(Lnet/minecraft/server/level/progress/ChunkProgressListener;)V",
            "prepareStartRegion(Lnet/minecraft/server/WorldGenerationProgressListener;)V",
            "loadInitialChunks(Lnet/minecraft/world/chunk/listener/IChunkStatusListener;)V",
            "method_3774(Lnet/minecraft/class_3949;)V",
            "func_213186_a(Lnet/minecraft/world/chunk/listener/IChunkStatusListener;)V",
            "m_129940_(Lnet/minecraft/src/C_21_;)V",
            "m_129940_(Lnet/minecraft/server/level/progress/ChunkProgressListener;)V",
            "m_wcdfzsgy(Lnet/minecraft/unmapped/C_jnfclwgd;)V",
            "m_4020281(Lnet/minecraft/unmapped/C_9126287;)V"
      },
      constant = @Constant(intValue = 11),
      remap = false,
      require = 0,
      expect = 0
   )
   private int ksyxis_prepareLevels_addRegionTicket(int ticket) {
      return 0;
   }

   @ModifyConstant(
      method = {
            "prepareLevels(Lnet/minecraft/server/level/progress/ChunkProgressListener;)V",
            "prepareStartRegion(Lnet/minecraft/server/WorldGenerationProgressListener;)V",
            "loadInitialChunks(Lnet/minecraft/world/chunk/listener/IChunkStatusListener;)V",
            "method_3774(Lnet/minecraft/class_3949;)V",
            "func_213186_a(Lnet/minecraft/world/chunk/listener/IChunkStatusListener;)V",
            "m_129940_(Lnet/minecraft/src/C_21_;)V",
            "m_129940_(Lnet/minecraft/server/level/progress/ChunkProgressListener;)V",
            "m_wcdfzsgy(Lnet/minecraft/unmapped/C_jnfclwgd;)V",
            "m_4020281(Lnet/minecraft/unmapped/C_9126287;)V"
      },
      constant = @Constant(intValue = 441),
      remap = false,
      require = 0,
      expect = 0
   )
   private int ksyxis_prepareLevels_getTickingGenerated(int oldChunks) {
      return CompatHacks.REPORT_CHUNKS;
   }

   @ModifyConstant(
      method = {
            "initialWorldChunkLoad(Lnet/minecraft/world/storage/WorldSavedDataStorage;)V",
            "initialWorldChunkLoad()V",
            "prepareWorlds()V",
            "prepareWorlds(Lnet/minecraft/world/storage/DimensionDataStorage;)V",
            "method_20317(Lnet/minecraft/class_4070;)V",
            "method_3019()V",
            "func_71222_d(Lnet/minecraft/world/storage/WorldSavedDataStorage;)V",
            "func_71222_d()V",
            "m_4020281(Lnet/minecraft/unmapped/C_8054043;)V",
            "m_4020281()V"
      },
      constant = {@Constant(intValue = -192), @Constant(intValue = 192)},
      remap = false,
      require = 0,
      expect = 0
   )
   private int ksyxis_initialWorldChunkLoad_loop(int oldLoop) {
      return oldLoop < 0 ? 1 : -1;
   }
}
