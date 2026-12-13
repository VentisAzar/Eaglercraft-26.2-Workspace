package net.fabricmc.fabric.mixin.client.renderer.block.render;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.render.AltModelBlockRenderer;
import net.fabricmc.fabric.api.client.renderer.v1.render.ChunkSectionLayerHelper;
import net.fabricmc.fabric.impl.client.renderer.MovingBlockQuadConsumer;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.MovingBlockFeatureRenderer;
import net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer;
import net.minecraft.client.renderer.feature.MovingBlockFeatureRenderer.Submit;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MovingBlockFeatureRenderer.class)
abstract class MovingBlockFeatureRendererMixin extends RenderTypeFeatureRenderer<Submit> {
   @Shadow
   @Final
   private PoseStack poseStack;

   @Inject(
      method = "buildGroup",
      at = @At(value = "INVOKE", target = "net/minecraft/client/renderer/block/ModelBlockRenderer.<init>(ZZLnet/minecraft/client/color/block/BlockColors;)V")
   )
   private void beforeInitBlockRenderer(
      FeatureFrameContext context,
      List<Submit> submits,
      CallbackInfo ci,
      @Share("altBlockRenderer") LocalRef<AltModelBlockRenderer> altBlockRenderer,
      @Share("altQuadOutput") LocalRef<QuadEmitter> altQuadOutput,
      @Share("quadConsumer") LocalRef<MovingBlockQuadConsumer> quadConsumerRef
   ) {
      altBlockRenderer.set(Renderer.get().altModelBlockRenderer(context.options().ambientOcclusion, false, context.blockColors()));
      MovingBlockQuadConsumer quadConsumer = new MovingBlockQuadConsumer() {
         public void accept(MutableQuadView quad) {
            RenderType renderType = ChunkSectionLayerHelper.getMovingBlockRenderType(quad.chunkLayer());
            VertexConsumer buffer;
            if (this.outlineColor != 0 && renderType.outline().isPresent()) {
               quad.color(this.outlineColor, this.outlineColor, this.outlineColor, this.outlineColor);
               buffer = MovingBlockFeatureRendererMixin.this.getVertexBuilder((RenderType)renderType.outline().get());
            } else {
               buffer = MovingBlockFeatureRendererMixin.this.getVertexBuilder(renderType);
            }

            quad.buffer(OverlayTexture.NO_OVERLAY, MovingBlockFeatureRendererMixin.this.poseStack.last(), buffer);
         }
      };
      altQuadOutput.set(Renderer.get().quadEmitter(quadConsumer));
      quadConsumerRef.set(quadConsumer);
   }

   @Redirect(
      method = "buildGroup",
      at = @At(
         value = "INVOKE",
         target = "net/minecraft/client/renderer/block/ModelBlockRenderer.tesselateBlock(Lnet/minecraft/client/renderer/block/BlockQuadOutput;FFFLnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;J)V"
      )
   )
   private void tesselateBlockProxy(
      ModelBlockRenderer blockRenderer,
      BlockQuadOutput output,
      float x,
      float y,
      float z,
      BlockAndTintGetter level,
      BlockPos pos,
      BlockState blockState,
      BlockStateModel model,
      long seed,
      @Local(name = "submit") Submit submit,
      @Share("altBlockRenderer") LocalRef<AltModelBlockRenderer> altBlockRenderer,
      @Share("altQuadOutput") LocalRef<QuadEmitter> altQuadOutput,
      @Share("quadConsumer") LocalRef<MovingBlockQuadConsumer> quadConsumer
   ) {
      ((MovingBlockQuadConsumer)quadConsumer.get()).outlineColor(submit.outlineColor());
      ((AltModelBlockRenderer)altBlockRenderer.get()).tesselateBlock((QuadEmitter)altQuadOutput.get(), x, y, z, level, pos, blockState, model, seed);
   }
}
