package com.seibel.distanthorizons.common.commonMixins;

import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper;
import com.seibel.distanthorizons.common.wrappers.world.ServerLevelWrapper;
import com.seibel.distanthorizons.core.api.internal.ServerApi;
import com.seibel.distanthorizons.core.api.internal.SharedApi;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IServerLevelWrapper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class MixinChunkMapCommon {
   public static void onChunkSave(ServerLevel level, ChunkAccess chunk, CallbackInfoReturnable<Boolean> ci) {
      IServerLevelWrapper levelWrapper = ServerLevelWrapper.getWrapper(level);
      int chunkPosX = chunk.getPos().x();
      int chunkPosZ = chunk.getPos().z();
      if (!SharedApi.isChunkAtChunkPosAlreadyUpdating(levelWrapper, chunkPosX, chunkPosZ)) {
         boolean savingChunkToDisk = (Boolean)ci.getReturnValue();
         if (savingChunkToDisk) {
            if (!chunk.isUnsaved() && !chunk.isUpgrading() && chunk.isLightCorrect() && !(chunk instanceof ProtoChunk)) {
               try {
                  chunk.getNoiseBiome(0, 0, 0);
               } catch (Exception e) {
                  return;
               }

               ServerApi.INSTANCE.serverChunkSaveEvent(new ChunkWrapper(chunk, levelWrapper), levelWrapper);
            }
         }
      }
   }
}
