package com.seibel.distanthorizons.common.render.openGl.test;

import com.seibel.distanthorizons.api.enums.config.EDhApiGpuUploadMethod;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiTestTriangleRenderer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.common.render.openGl.glObject.buffer.GLVertexBuffer;
import com.seibel.distanthorizons.common.render.openGl.glObject.shader.GlShaderProgram;
import com.seibel.distanthorizons.common.render.openGl.glObject.vertexAttribute.GlAbstractVertexAttribute;
import com.seibel.distanthorizons.common.render.openGl.glObject.vertexAttribute.GlVertexPointer;
import com.seibel.distanthorizons.common.render.openGl.postProcessing.copy.GlDhCopyShader;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class GlTestTriangleRenderer implements IDhApiTestTriangleRenderer {
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   public static final GlTestTriangleRenderer INSTANCE = new GlTestTriangleRenderer();
   private static final float[] VERTICES = new float[]{
      -0.5F, -0.5F, 1.0F, 0.0F, 0.0F, 1.0F, 0.5F, -0.5F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F, 0.5F, 0.0F, 0.0F, 1.0F, 1.0F
   };
   private GlShaderProgram basicShader;
   private GLVertexBuffer vbo;
   private GlAbstractVertexAttribute va;
   private boolean init = false;

   private GlTestTriangleRenderer() {
   }

   public void init() {
      if (!this.init) {
         LOGGER.info("init");
         this.init = true;
         this.va = GlAbstractVertexAttribute.create();
         this.va.bind();
         this.va.setVertexAttribute(0, 0, GlVertexPointer.addVec2Pointer(false));
         this.va.setVertexAttribute(0, 1, GlVertexPointer.addVec4Pointer(false));
         this.va.completeAndCheck(24);
         this.basicShader = new GlShaderProgram(
            "assets/distanthorizons/shaders/test/gl/vert.vert", "assets/distanthorizons/shaders/test/gl/frag.frag", new String[]{"vPosition", "color"}
         );
         this.createBuffer();
      }
   }

   private void createBuffer() {
      ByteBuffer buffer = ByteBuffer.allocateDirect(VERTICES.length * 4);
      buffer.order(ByteOrder.nativeOrder());
      buffer.asFloatBuffer().put(VERTICES);
      buffer.rewind();
      this.vbo = new GLVertexBuffer(false);
      this.vbo.bind();
      this.vbo.uploadBuffer(buffer, 3, EDhApiGpuUploadMethod.DATA, VERTICES.length * 4);
   }

   @Override
   public void render(DhApiRenderParam renderParams) {
      this.init();
      this.basicShader.bind();
      this.va.bind();
      GLMC.disableBlend();
      GLMC.disableDepthTest();
      this.vbo.bind();
      this.va.bindBufferToAllBindingPoints(this.vbo.getId());
      LWJGLServiceProvider.LWJGL.glDrawArrays(4, 0, 3);
      GlDhCopyShader.INSTANCE.render((RenderParam)renderParams);
   }
}
