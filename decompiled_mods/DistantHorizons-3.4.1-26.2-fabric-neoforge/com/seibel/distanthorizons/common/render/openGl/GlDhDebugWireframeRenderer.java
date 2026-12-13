package com.seibel.distanthorizons.common.render.openGl;

import com.seibel.distanthorizons.api.enums.config.EDhApiGpuUploadMethod;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.api.objects.math.DhApiVec3f;
import com.seibel.distanthorizons.api.objects.render.IDebugBox;
import com.seibel.distanthorizons.common.render.openGl.glObject.buffer.GLIndexBuffer;
import com.seibel.distanthorizons.common.render.openGl.glObject.buffer.GLVertexBuffer;
import com.seibel.distanthorizons.common.render.openGl.glObject.shader.GlShaderProgram;
import com.seibel.distanthorizons.common.render.openGl.glObject.vertexAttribute.GlAbstractVertexAttribute;
import com.seibel.distanthorizons.common.render.openGl.glObject.vertexAttribute.GlVertexPointer;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.renderer.AbstractDebugWireframeRenderer;
import com.seibel.distanthorizons.core.util.math.DhMat4f;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class GlDhDebugWireframeRenderer extends AbstractDebugWireframeRenderer {
   public static GlDhDebugWireframeRenderer INSTANCE = new GlDhDebugWireframeRenderer();
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   private GlShaderProgram basicShader;
   private GLVertexBuffer vertexBuffer;
   private GLIndexBuffer indexBuffer;
   private GlAbstractVertexAttribute va;
   private boolean init = false;

   private GlDhDebugWireframeRenderer() {
   }

   public void init() {
      if (!this.init) {
         this.init = true;
         this.va = GlAbstractVertexAttribute.create();
         this.va.bind();
         this.va.setVertexAttribute(0, 0, GlVertexPointer.addVec3Pointer(false));
         this.va.completeAndCheck(12);
         this.basicShader = new GlShaderProgram(
            "assets/distanthorizons/shaders/debug/gl/vert.vert", "assets/distanthorizons/shaders/debug/gl/frag.frag", "vPosition"
         );
         this.createBuffer();
      }
   }

   private void createBuffer() {
      ByteBuffer boxVerticesBuffer = ByteBuffer.allocateDirect(BOX_VERTICES.length * 4);
      boxVerticesBuffer.order(ByteOrder.nativeOrder());
      boxVerticesBuffer.asFloatBuffer().put(BOX_VERTICES);
      boxVerticesBuffer.rewind();
      this.vertexBuffer = new GLVertexBuffer(false);
      this.vertexBuffer.bind();
      this.vertexBuffer.uploadBuffer(boxVerticesBuffer, 8, EDhApiGpuUploadMethod.DATA, BOX_VERTICES.length * 4);
      ByteBuffer boxOutlineBuffer = ByteBuffer.allocateDirect(BOX_OUTLINE_INDICES.length * 4);
      boxOutlineBuffer.order(ByteOrder.nativeOrder());
      boxOutlineBuffer.asIntBuffer().put(BOX_OUTLINE_INDICES);
      boxOutlineBuffer.rewind();
      this.indexBuffer = new GLIndexBuffer(false);
      this.indexBuffer.uploadBuffer(boxOutlineBuffer, EDhApiGpuUploadMethod.DATA, BOX_OUTLINE_INDICES.length * 4, 35044);
   }

   @Override
   public void beginRenderBatch(DhApiRenderParam apiRenderParams) {
      super.beginRenderBatch(apiRenderParams);
      this.init();
      LWJGLServiceProvider.LWJGL.glPolygonMode(1032, 6913);
      GLMC.enableDepthTest();
      this.basicShader.bind();
      this.va.bind();
      this.va.bindBufferToAllBindingPoints(this.vertexBuffer.getId());
      this.indexBuffer.bind();
   }

   @Override
   public void renderBox(IDebugBox box) {
      DhApiVec3f minPos = box.getMinPos();
      DhApiVec3f maxPos = box.getMaxPos();
      Color color = box.getColor();
      DhMat4f boxTransform = DhMat4f.createTranslateMatrix(
         minPos.x - this.camPosFloatThisFrame.x, minPos.y - this.camPosFloatThisFrame.y, minPos.z - this.camPosFloatThisFrame.z
      );
      boxTransform.multiply(DhMat4f.createScaleMatrix(maxPos.x - minPos.x, maxPos.y - minPos.y, maxPos.z - minPos.z));
      DhMat4f transformMatrix = this.dhMvmProjMatrixThisFrame.copy();
      transformMatrix.multiply(boxTransform);
      this.basicShader.setUniform(this.basicShader.getUniformLocation("uTransform"), transformMatrix);
      this.basicShader.setUniform(this.basicShader.getUniformLocation("uColor"), color);
      LWJGLServiceProvider.LWJGL.glDrawElements(1, BOX_OUTLINE_INDICES.length, 5125, 0);
   }

   @Override
   public void endRenderBatch(DhApiRenderParam apiRenderParams) {
      LWJGLServiceProvider.LWJGL.glPolygonMode(1032, 6914);
   }
}
