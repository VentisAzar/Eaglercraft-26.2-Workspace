package net.raphimc.immediatelyfast.feature.sign_text_buffering;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalCause;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.time.Duration;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.block.entity.SignText;

public class SignTextCache implements ResourceManagerReloadListener {
   public final SignAtlasRenderTarget signAtlasRenderTarget;
   public final RenderType renderType;
   public final GpuBufferSlice signProjectionMatrix;
   public final Cache<SignText, SignAtlasRenderTarget.Slot> slotCache = CacheBuilder.newBuilder()
      .expireAfterAccess(Duration.ofSeconds(5L))
      .removalListener(notification -> {
         if (!notification.getCause().equals(RemovalCause.EXPLICIT)) {
            SignAtlasRenderTarget.Slot slot = (SignAtlasRenderTarget.Slot)notification.getValue();
            if (slot != null) {
               slot.markFree();
            }
         }
      })
      .build();

   public SignTextCache() {
      RenderSystem.assertOnRenderThread();
      this.signAtlasRenderTarget = new SignAtlasRenderTarget(0);
      this.renderType = RenderTypes.text(this.signAtlasRenderTarget.getTextureId());
      Projection projection = new Projection();
      projection.setupOrtho(-1000.0F, 1000.0F, SignAtlasRenderTarget.ATLAS_SIZE, SignAtlasRenderTarget.ATLAS_SIZE, true);
      ProjectionMatrixBuffer projectionMatrixBuffer = new ProjectionMatrixBuffer("ImmediatelyFast Sign Atlas");
      this.signProjectionMatrix = projectionMatrixBuffer.getBuffer(projection);
   }

   public void clearCache() {
      RenderSystem.assertOnRenderThread();
      this.slotCache.invalidateAll();
      this.signAtlasRenderTarget.clear();
   }

   public void onResourceManagerReload(ResourceManager manager) {
      this.clearCache();
   }
}
