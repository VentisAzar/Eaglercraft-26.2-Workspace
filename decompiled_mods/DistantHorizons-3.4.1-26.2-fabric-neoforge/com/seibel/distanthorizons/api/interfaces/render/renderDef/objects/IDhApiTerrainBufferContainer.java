package com.seibel.distanthorizons.api.interfaces.render.renderDef.objects;

import com.seibel.distanthorizons.api.objects.math.DhApiVec3i;

public interface IDhApiTerrainBufferContainer {
   IDhApiVertexBufferWrapper[] getVboOpaqueWrappers();

   IDhApiVertexBufferWrapper[] getVboTransparentWrappers();

   IDhApiVertexBufferWrapper[] getVboWithoutSsaoWrappers();

   IDhApiTerrainContainerUniformBufferWrapper getUniformContainer();

   byte getDetailLevel();

   int getLodPosX();

   int getLodPosZ();

   DhApiVec3i getMinCornerBlockPos();
}
