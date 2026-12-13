package com.seibel.distanthorizons.api.interfaces.render.renderDef.objects;

public interface IDhApiTerrainContainerUniformBufferWrapper extends AutoCloseable {
   void tryUpload(IDhApiTerrainBufferContainer var1);

   @Override
   void close();
}
