package net.fabricmc.fabric.mixin.client.rendering;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.PolygonMode;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderPipeline;
import net.fabricmc.fabric.impl.client.rendering.FabricRenderPipelineImpl;
import net.fabricmc.fabric.impl.client.rendering.FabricRenderPipelineInternals;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Builder.class)
class RenderPipelineBuilderMixin implements FabricRenderPipeline.Builder {
   @Unique
   private Optional<Boolean> usePipelineDrawModeForGui = Optional.empty();

   @Override
   public Builder withUsePipelineDrawModeForGui(boolean usePipelineDrawMode) {
      this.usePipelineDrawModeForGui = Optional.of(usePipelineDrawMode);
      return (Builder)this;
   }

   @Override
   public Builder withoutUsePipelineDrawModeForGui() {
      this.usePipelineDrawModeForGui = Optional.empty();
      return (Builder)this;
   }

   @Inject(method = "withSnippet", at = @At("TAIL"))
   private void copyUsePipelineDrawModeForGuiFromSnippet(Snippet snippet, CallbackInfo ci) {
      snippet.usePipelineDrawModeForGui().ifPresent(value -> this.usePipelineDrawModeForGui = Optional.of(value));
   }

   @WrapOperation(method = "buildSnippet", at = @At(value = "NEW", target = "Lcom/mojang/blaze3d/pipeline/RenderPipeline$Snippet;"))
   private Snippet copyUsePipelineDrawModeForGuiToSnippet(
      Optional<Identifier> vertexShader,
      Optional<Identifier> fragmentShader,
      Optional<ShaderDefines> shaderDefines,
      Optional<List<BindGroupLayout>> bindGroupLayouts,
      @Nullable ColorTargetState[] colorTargetStates,
      int activeColorTargetStateCount,
      Optional<DepthStencilState> depthStencilState,
      Optional<PolygonMode> polygonMode,
      Optional<Boolean> cull,
      @Nullable VertexFormat[] vertexFormatPerBuffer,
      Optional<PrimitiveTopology> vertexFormatMode,
      Operation<Snippet> original
   ) {
      return FabricRenderPipelineInternals.withSnippetUsePipelineVertexFormatForGui(
         () -> (Snippet)original.call(
            new Object[]{
               vertexShader,
               fragmentShader,
               shaderDefines,
               bindGroupLayouts,
               colorTargetStates,
               activeColorTargetStateCount,
               depthStencilState,
               polygonMode,
               cull,
               vertexFormatPerBuffer,
               vertexFormatMode
            }
         ),
         this.usePipelineDrawModeForGui
      );
   }

   @ModifyReturnValue(method = "build", at = @At("RETURN"))
   private RenderPipeline copyUsePipelineDrawModeForGuiToPipeline(RenderPipeline original) {
      ((FabricRenderPipelineImpl)original).fabric$setUsePipelineDrawModeForGuiSetter(this.usePipelineDrawModeForGui.orElse(false));
      return original;
   }
}
