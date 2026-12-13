package com.seibel.distanthorizons.common.render.openGl.glObject;

import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiTerrainBufferContainer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiTerrainContainerUniformBufferWrapper;

public class GlDummyUniformData implements IDhApiTerrainContainerUniformBufferWrapper {
   @Override
   public void tryUpload(IDhApiTerrainBufferContainer bufferContainer) {
   }

   @Override
   public void close() {
   }
}
