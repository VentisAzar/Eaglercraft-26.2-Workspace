package net.fabricmc.fabric.mixin.client.rendering;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.impl.client.rendering.level.LevelRenderContextImpl;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
   @Shadow
   @Final
   private RenderBuffers renderBuffers;
   @Shadow
   @Final
   private LevelRenderState levelRenderState;
   @Shadow
   @Final
   private SubmitNodeStorage submitNodeStorage;
   @Unique
   private final LevelRenderContextImpl renderContext = new LevelRenderContextImpl();

   @Inject(method = "render", at = @At("HEAD"))
   private void beforeRender(
      GraphicsResourceAllocator resourceAllocator,
      DeltaTracker deltaTracker,
      boolean renderOutline,
      CameraRenderState cameraState,
      Matrix4fc modelViewMatrix,
      GpuBufferSlice terrainFog,
      Vector4f fogColor,
      boolean shouldRenderSky,
      CallbackInfo ci
   ) {
      this.renderContext.prepare(Minecraft.getInstance().gameRenderer, (LevelRenderer)this, this.levelRenderState, this.submitNodeStorage);
   }

   @Inject(method = "prepareChunkRenders", at = @At("RETURN"))
   private void prepareChunkRenders(CallbackInfoReturnable<ChunkSectionsToRender> cir) {
      this.renderContext.setSectionsToRender((ChunkSectionsToRender)cir.getReturnValue());
   }

   @WrapOperation(
      method = "lambda$addMainPass$0",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;renderGroup(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;Lcom/mojang/blaze3d/textures/GpuSampler;)V",
         ordinal = 0
      )
   )
   private void wrapRenderOpaqueTerrain(ChunkSectionsToRender chunkSectionsToRender, ChunkSectionLayerGroup group, GpuSampler sampler, Operation<Void> original) {
      ((LevelRenderEvents.StartMain)LevelRenderEvents.START_MAIN.invoker()).startMain(this.renderContext);
      original.call(new Object[]{chunkSectionsToRender, group, sampler});
      ((LevelRenderEvents.AfterOpaqueTerrain)LevelRenderEvents.AFTER_OPAQUE_TERRAIN.invoker()).afterOpaqueTerrain(this.renderContext);
   }

   @ModifyExpressionValue(method = "submitFeatures", at = @At(value = "NEW", target = "Lcom/mojang/blaze3d/vertex/PoseStack;"))
   private PoseStack onCreatePoseStack(PoseStack poseStack) {
      this.renderContext.setPoseStack(poseStack);
      return poseStack;
   }

   @Inject(method = "submitFeatures", at = @At("RETURN"))
   private void afterCollectSubmits(CallbackInfo ci) {
      ((LevelRenderEvents.CollectSubmits)LevelRenderEvents.COLLECT_SUBMITS.invoker()).collectSubmits(this.renderContext);
   }

   @Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;pop()V", ordinal = 0))
   private void afterRenderSolidFeatures(CallbackInfo ci) {
      ((LevelRenderEvents.AfterSolidFeatures)LevelRenderEvents.AFTER_SOLID_FEATURES.invoker()).afterSolidFeatures(this.renderContext);
   }

   @Inject(
      method = "lambda$addMainPass$0",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeTranslucent()V",
         shift = Shift.AFTER
      )
   )
   private void afterRenderTranslucentFeatures(CallbackInfo ci) {
      ((LevelRenderEvents.AfterTranslucentFeatures)LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.invoker()).afterTranslucentFeatures(this.renderContext);
   }

   @Inject(
      method = "submitBlockOutline",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/CameraRenderState;pos:Lnet/minecraft/world/phys/Vec3;", opcode = 180),
      cancellable = true
   )
   private void beforeRenderBlockOutline(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LevelRenderState levelRenderState, CallbackInfo ci) {
      if (!((LevelRenderEvents.BeforeBlockOutline)LevelRenderEvents.BEFORE_BLOCK_OUTLINE.invoker())
         .beforeBlockOutline(this.renderContext, this.renderContext.levelState().blockOutlineRenderState)) {
         ci.cancel();
      }
   }

   @Inject(method = "submitFeatures", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;finalizeGizmoCollection()V"))
   private void beforeCollectGizmos(CallbackInfo ci) {
      ((LevelRenderEvents.BeforeGizmos)LevelRenderEvents.BEFORE_GIZMOS.invoker()).beforeGizmos(this.renderContext);
   }

   @WrapOperation(
      method = "lambda$addMainPass$0",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;renderGroup(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;Lcom/mojang/blaze3d/textures/GpuSampler;)V",
         ordinal = 1
      )
   )
   private void wrapRenderTranslucentTerrain(
      ChunkSectionsToRender chunkSectionsToRender, ChunkSectionLayerGroup group, GpuSampler sampler, Operation<Void> original
   ) {
      ((LevelRenderEvents.BeforeTranslucentTerrain)LevelRenderEvents.BEFORE_TRANSLUCENT_TERRAIN.invoker()).beforeTranslucentTerrain(this.renderContext);
      original.call(new Object[]{chunkSectionsToRender, group, sampler});
      ((LevelRenderEvents.AfterTranslucentTerrain)LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.invoker()).afterTranslucentTerrain(this.renderContext);
   }

   @Inject(method = "lambda$addMainPass$0", at = @At("RETURN"))
   private void endMainRender(CallbackInfo ci) {
      ((LevelRenderEvents.EndMain)LevelRenderEvents.END_MAIN.invoker()).endMain(this.renderContext);
   }
}
