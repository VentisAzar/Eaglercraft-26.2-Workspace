package com.seibel.distanthorizons.api.interfaces.render.renderDef.objects;

import com.seibel.distanthorizons.api.objects.render.DhApiRenderableBox;
import java.util.List;

public interface IDhApiGenericObjectVertexBufferContainer extends AutoCloseable {
   void uploadDataToGpu();

   void updateCpuSideVertexData(List<DhApiRenderableBox> var1);

   IDhApiGenericObjectVertexBufferContainer.EState getState();

   void setState(IDhApiGenericObjectVertexBufferContainer.EState var1);

   @Override
   void close();

   enum EState {
      NEW,
      UPDATING_DATA,
      READY_FOR_GPU_UPLOAD,
      RENDER,
      ERROR;
   }
}
