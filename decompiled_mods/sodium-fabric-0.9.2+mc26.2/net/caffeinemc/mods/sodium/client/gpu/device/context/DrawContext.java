package net.caffeinemc.mods.sodium.client.gpu.device.context;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import net.caffeinemc.mods.sodium.client.gpu.device.backend.DrawBackend;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;

public abstract class DrawContext {
   protected RenderPass pass;
   public static final int PUSH_CONSTANT_RANGE = 20;

   public static DrawContext create() {
      if (DrawBackend.BACKEND == DrawBackend.OPENGL) {
         return new GLDrawContext();
      } else if (DrawBackend.BACKEND == DrawBackend.VK_MULTIDRAW) {
         return new VKMultiDrawContext();
      } else if (DrawBackend.BACKEND == DrawBackend.VK_INDIRECT) {
         return new VKIndirectContext();
      } else {
         throw new IllegalStateException("Unknown backend");
      }
   }

   protected static float getCameraTranslation(int chunkBlockPos, int cameraBlockPos, float cameraPos) {
      return chunkBlockPos - cameraBlockPos - cameraPos;
   }

   public RenderPass getPass() {
      return this.pass;
   }

   public abstract void updateData(RenderRegion var1, CameraTransform var2);

   public abstract void setContext(RenderPass var1, RenderPipeline var2);

   public abstract void rotate();

   public abstract void delete();

   public abstract void endDraw();
}
