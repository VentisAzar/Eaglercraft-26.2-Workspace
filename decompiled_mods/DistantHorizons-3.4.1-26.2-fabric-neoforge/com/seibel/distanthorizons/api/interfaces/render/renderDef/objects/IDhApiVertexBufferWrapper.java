package com.seibel.distanthorizons.api.interfaces.render.renderDef.objects;

import com.seibel.distanthorizons.coreapi.interfaces.dependencyInjection.IBindable;
import java.nio.ByteBuffer;

public interface IDhApiVertexBufferWrapper extends IBindable, AutoCloseable {
   void uploadVertexBuffer(ByteBuffer var1, int var2);

   void uploadIndexBuffer(ByteBuffer var1, int var2);

   int getVertexCount();

   @Override
   void close();
}
