package dev.tr7zw.entityculling.mixin;

import dev.tr7zw.entityculling.EntityCullingModBase;
import dev.tr7zw.entityculling.access.Cullable;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
   @Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true)
   public void tryExtractRenderState(
      BlockEntity blockEntity,
      float partialTicks,
      CrumblingOverlay crumblingOverlay,
      boolean isGloballyRendered,
      CallbackInfoReturnable<BlockEntityRenderState> info
   ) {
      if (blockEntity == null
         || EntityCullingModBase.instance.config.skipBlockEntityCulling
         || EntityCullingModBase.instance.blockEntityWhitelist.contains(blockEntity.getType())) {
         EntityCullingModBase.instance.renderedBlockEntities++;
      } else if (isGloballyRendered) {
         EntityCullingModBase.instance.renderedBlockEntities++;
      } else {
         BlockEntityRenderer blockEntityRenderer = this.getRenderer(blockEntity);
         if (blockEntityRenderer != null) {
            Frustum frustum = EntityCullingModBase.instance.frustum;
            if (blockEntityRenderer.shouldRenderOffScreen()) {
               EntityCullingModBase.instance.renderedBlockEntities++;
            } else if (EntityCullingModBase.instance.config.blockEntityFrustumCulling
               && frustum != null
               && !frustum.isVisible(EntityCullingModBase.instance.setupAABB(blockEntity, blockEntity.getBlockPos()).inflate(1.0))) {
               EntityCullingModBase.instance.skippedBlockEntities++;
               info.setReturnValue(null);
               if (EntityCullingModBase.instance.debugCollector.isRunning()) {
                  EntityCullingModBase.instance.debugCollector.addBlockEntity(blockEntity, false);
               }
            } else {
               if (blockEntity instanceof Cullable cullable) {
                  if (cullable.isCulled() && !cullable.isForcedVisible()) {
                     EntityCullingModBase.instance.skippedBlockEntities++;
                     info.setReturnValue(null);
                     if (EntityCullingModBase.instance.debugCollector.isRunning()) {
                        EntityCullingModBase.instance.debugCollector.addBlockEntity(blockEntity, false);
                     }

                     return;
                  }

                  EntityCullingModBase.instance.renderedBlockEntities++;
                  cullable.setOutOfCamera(false);
                  if (EntityCullingModBase.instance.debugCollector.isRunning()) {
                     EntityCullingModBase.instance.debugCollector.addBlockEntity(blockEntity, true);
                  }
               }
            }
         }
      }
   }

   @Shadow
   public abstract <E extends BlockEntity> BlockEntityRenderer getRenderer(E var1);
}
