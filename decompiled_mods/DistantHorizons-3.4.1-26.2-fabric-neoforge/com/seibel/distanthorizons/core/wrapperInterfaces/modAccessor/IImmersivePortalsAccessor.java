package com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor;

import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos;
import com.seibel.distanthorizons.core.util.math.DhVec3d;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import org.jetbrains.annotations.Nullable;

public interface IImmersivePortalsAccessor extends IModAccessor {
   String[] MOD_ID_ARRAY = new String[]{"imm_ptl_core", "immersive_portals", "immersive_portals_core"};
   String INJECTION_CLASS_1_16 = "com.qouteall.immersive_portals.render.context_management.RenderStates";
   String INJECTION_CLASS = "qouteall.imm_ptl.core.render.context_management.RenderStates";

   boolean isRenderingPortal();

   @Nullable
   DhBlockPos getActualPlayerBlockPos();

   @Nullable
   DhChunkPos getActualPlayerChunkPos();

   @Nullable
   IClientLevelWrapper getActualClientLevelWrapper();

   @Nullable
   DhVec3d getActualCameraPos();

   void logWarningIfMixinNotRunRecently();
}
