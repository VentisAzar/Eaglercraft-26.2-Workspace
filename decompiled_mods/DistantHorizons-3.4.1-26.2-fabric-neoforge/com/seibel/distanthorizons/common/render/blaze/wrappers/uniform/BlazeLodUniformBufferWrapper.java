package com.seibel.distanthorizons.common.render.blaze.wrappers.uniform;

import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiTerrainBufferContainer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiTerrainContainerUniformBufferWrapper;
import com.seibel.distanthorizons.api.objects.math.DhApiVec3i;

public class BlazeLodUniformBufferWrapper extends BlazeUniformBufferWrapper implements IDhApiTerrainContainerUniformBufferWrapper {
   private boolean uploaded = false;

   public BlazeLodUniformBufferWrapper() {
      super(BlazeLodUniformBufferWrapper.class.getName());
   }

   @Override
   public void tryUpload(IDhApiTerrainBufferContainer apiBufferContainer) {
      if (!this.uploaded) {
         DhApiVec3i minCornerBlockPos = apiBufferContainer.getMinCornerBlockPos();
         this.putVec3i(minCornerBlockPos.x, minCornerBlockPos.y, minCornerBlockPos.z).finishAndUpload();
         this.uploaded = true;
      }
   }
}
