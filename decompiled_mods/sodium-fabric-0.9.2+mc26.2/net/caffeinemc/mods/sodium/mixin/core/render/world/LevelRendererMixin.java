package net.caffeinemc.mods.sodium.mixin.core.render.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass.Draw;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.EnumMap;
import java.util.List;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.util.GameRendererStorage;
import net.caffeinemc.mods.sodium.client.util.IgnoringSectionRenderDispatcher;
import net.caffeinemc.mods.sodium.client.util.IgnoringViewArea;
import net.caffeinemc.mods.sodium.client.util.SodiumChunkSection;
import net.caffeinemc.mods.sodium.client.world.LevelRendererExtension;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.CloudRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.SectionOcclusionGraph;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin implements LevelRendererExtension {
   @Unique
   private static final EnumMap<ChunkSectionLayer, Int2ObjectOpenHashMap<List<Draw<GpuBufferSlice[]>>>> STATIC_MAP = new EnumMap<>(ChunkSectionLayer.class);
   @Shadow
   @Final
   private RenderBuffers renderBuffers;
   @Shadow
   @Final
   private LevelRenderState levelRenderState;
   @Shadow
   @Final
   private CloudRenderer cloudRenderer;
   @Shadow
   private @Nullable ViewArea viewArea;
   @Shadow
   private @Nullable SectionRenderDispatcher sectionRenderDispatcher;
   @Shadow
   @Final
   private SectionOcclusionGraph sectionOcclusionGraph;
   @Unique
   private SodiumWorldRenderer renderer;
   @Unique
   private ChunkRenderMatrices matrices;

   @Shadow
   public abstract void clearVisibleSections();

   @Override
   public SodiumWorldRenderer sodium$getWorldRenderer() {
      return this.renderer;
   }

   @Redirect(
      method = "invalidateCompiledGeometry",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getEffectiveRenderDistance()I", ordinal = 0)
   )
   private int nullifyBuiltChunkStorage(Options options) {
      return 0;
   }

   @Inject(method = "<init>", at = @At("RETURN"))
   private void init(
      EntityRenderDispatcher entityRenderDispatcher,
      BlockEntityRenderDispatcher blockEntityRenderDispatcher,
      ModelManager modelManager,
      TextureManager textureManager,
      AtlasManager atlasManager,
      ShaderManager shaderManager,
      GameRenderer gameRenderer,
      int width,
      int height,
      CallbackInfo ci
   ) {
      this.renderer = new SodiumWorldRenderer(Minecraft.getInstance());
   }

   @Overwrite
   public boolean hasRenderedAllSections() {
      return this.renderer.isTerrainRenderComplete();
   }

   @Inject(method = "resetLevelRenderData", at = @At("RETURN"))
   private void onTerrainUpdateScheduled(CallbackInfo ci) {
      this.renderer.scheduleTerrainUpdate();
   }

   @Inject(method = "endFrame", at = @At("RETURN"))
   private void sodium$endFrame(CallbackInfo ci) {
      this.renderer.endFrame();
   }

   @Overwrite
   public ChunkSectionsToRender prepareChunkRenders(Matrix4fc matrix4fc) {
      GpuTextureView texture = Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getTextureView();
      return new ChunkSectionsToRender(texture, STATIC_MAP, -1, new GpuBufferSlice[0]);
   }

   @WrapOperation(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;prepareChunkRenders(Lorg/joml/Matrix4fc;)Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;"
      )
   )
   private ChunkSectionsToRender getRenderState(
      LevelRenderer instance, Matrix4fc modelViewMatrix, Operation<ChunkSectionsToRender> original, @Local Vector4f fogColor
   ) {
      Matrix4fc projectionMatrix = ((GameRendererStorage)Minecraft.getInstance().gameRenderer).sodium$getProjectionMatrix();
      this.matrices = new ChunkRenderMatrices(projectionMatrix, modelViewMatrix);
      Vec3 pos = this.levelRenderState.cameraRenderState.pos;
      ChunkSectionsToRender chunkSectionsToRender = (ChunkSectionsToRender)original.call(new Object[]{instance, modelViewMatrix});
      ((SodiumChunkSection)chunkSectionsToRender).sodium$setRendering(this.renderer, this.matrices, pos.x, pos.y, pos.z);
      this.renderer.updateFogColor(fogColor);
      return chunkSectionsToRender;
   }

   @Overwrite
   public boolean isSectionCompiledAndVisible(BlockPos pos) {
      return this.renderer.isSectionReady(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4);
   }

   @Inject(method = "invalidateCompiledGeometry", at = @At("HEAD"), cancellable = true)
   private void sodium$replace(ClientLevel level, Options options, Camera camera, BlockColors blockColors, CallbackInfo ci) {
      ci.cancel();
      this.cloudRenderer.markForRebuild();
      LeavesBlock.setCutoutLeaves((Boolean)options.cutoutLeaves().get());
      this.renderer.reload();
      this.sectionRenderDispatcher = new IgnoringSectionRenderDispatcher(
         Util.backgroundExecutor(), this.renderBuffers, null, this.sectionOcclusionGraph::schedulePropagationFrom
      );
      this.viewArea = new IgnoringViewArea(this.sectionRenderDispatcher);
      this.sectionOcclusionGraph.waitAndReset(this.viewArea);
      this.clearVisibleSections();
   }

   @Redirect(
      method = "lambda$addMainPass$0",
      at = @At(value = "FIELD", target = "Lcom/mojang/blaze3d/textures/FilterMode;LINEAR:Lcom/mojang/blaze3d/textures/FilterMode;", opcode = 178)
   )
   private FilterMode setFilterMode() {
      return SodiumClientMod.options().quality.pixelFilteringMode;
   }

   @Override
   public void sodium$setMatrices(ChunkRenderMatrices matrices) {
      this.matrices = matrices;
   }

   @Override
   public ChunkRenderMatrices sodium$getMatrices() {
      return this.matrices;
   }
}
