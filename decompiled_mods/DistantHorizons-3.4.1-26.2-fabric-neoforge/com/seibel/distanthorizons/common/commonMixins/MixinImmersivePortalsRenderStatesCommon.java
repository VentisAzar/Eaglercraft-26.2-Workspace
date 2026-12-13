package com.seibel.distanthorizons.common.commonMixins;

import com.seibel.distanthorizons.common.wrappers.McObjectConverter;
import com.seibel.distanthorizons.common.wrappers.modAccessor.AbstractImmersivePortalsAccessorCommon;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos;
import com.seibel.distanthorizons.core.util.math.DhVec3d;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

public class MixinImmersivePortalsRenderStatesCommon {
   public static void saveVolatileOriginals() {
      AbstractImmersivePortalsAccessorCommon.lastUpdatedMsTime = System.currentTimeMillis();
      Minecraft mc = Minecraft.getInstance();
      AbstractImmersivePortalsAccessorCommon.actualLevel = mc.level;
      if (mc.player == null) {
         AbstractImmersivePortalsAccessorCommon.actualBlockPos = null;
         AbstractImmersivePortalsAccessorCommon.actualChunkPos = null;
         AbstractImmersivePortalsAccessorCommon.actualCameraPos = null;
      } else {
         BlockPos playerBlockPos = mc.player.blockPosition();
         AbstractImmersivePortalsAccessorCommon.actualBlockPos = new DhBlockPos(playerBlockPos.getX(), playerBlockPos.getY(), playerBlockPos.getZ());
         ChunkPos playerChunkPos = mc.player.chunkPosition();
         AbstractImmersivePortalsAccessorCommon.actualChunkPos = McObjectConverter.convert(playerChunkPos);
         Vec3 cameraPos = mc.gameRenderer.mainCamera().position();
         AbstractImmersivePortalsAccessorCommon.actualCameraPos = new DhVec3d(cameraPos.x(), cameraPos.y(), cameraPos.z());
      }
   }
}
