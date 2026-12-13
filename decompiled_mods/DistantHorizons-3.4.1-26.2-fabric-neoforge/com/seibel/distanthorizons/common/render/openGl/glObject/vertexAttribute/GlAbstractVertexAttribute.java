package com.seibel.distanthorizons.common.render.openGl.glObject.vertexAttribute;

import com.seibel.distanthorizons.common.render.openGl.glObject.GLProxy;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;

public abstract class GlAbstractVertexAttribute {
   public final int id = LWJGLServiceProvider.LWJGL.glGenVertexArrays();

   protected GlAbstractVertexAttribute() {
      LWJGLServiceProvider.LWJGL.glBindVertexArray(this.id);
   }

   public static GlAbstractVertexAttribute create() {
      return GLProxy.getInstance().vertexAttributeBufferBindingSupported ? new GlVertexAttributePostGL43() : new GlVertexAttributePreGL43();
   }

   public void bind() {
      LWJGLServiceProvider.LWJGL.glBindVertexArray(this.id);
   }

   public void unbind() {
      LWJGLServiceProvider.LWJGL.glBindVertexArray(0);
   }

   public void free() {
      LWJGLServiceProvider.LWJGL.glDeleteVertexArrays(this.id);
   }

   public abstract void bindBufferToAllBindingPoints(int var1);

   public abstract void bindBufferToBindingPoint(int var1, int var2);

   public abstract void unbindBuffersFromAllBindingPoint();

   public abstract void unbindBuffersFromBindingPoint(int var1);

   public abstract void setVertexAttribute(int var1, int var2, GlVertexPointer var3);

   public abstract void completeAndCheck(int var1);
}
