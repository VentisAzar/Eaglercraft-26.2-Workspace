package net.caffeinemc.mods.sodium.client.render.model;

import com.google.common.base.Suppliers;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.caffeinemc.mods.sodium.client.model.light.LightMode;
import net.caffeinemc.mods.sodium.client.model.light.LightPipeline;
import net.caffeinemc.mods.sodium.client.model.light.LightPipelineProvider;
import net.caffeinemc.mods.sodium.client.model.light.data.QuadLightData;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.ShapeComparisonCache;
import net.caffeinemc.mods.sodium.client.render.helper.ColorHelper;
import net.caffeinemc.mods.sodium.client.render.helper.ModelHelper;
import net.caffeinemc.mods.sodium.client.services.PlatformBlockAccess;
import net.caffeinemc.mods.sodium.client.services.PlatformModelAccess;
import net.caffeinemc.mods.sodium.client.util.DirectionUtil;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public abstract class AbstractBlockRenderContext extends AbstractRenderContext {
   private final AbstractBlockRenderContext.BlockEmitter editorQuad = new AbstractBlockRenderContext.BlockEmitter();
   protected BlockAndTintGetter level;
   protected LevelSlice slice;
   protected BlockState state;
   protected BlockPos pos;
   private final Supplier<ShapeComparisonCache> occlusionCache = Suppliers.memoize(ShapeComparisonCache::new);
   private final MutableBlockPos cachedPositionObject = new MutableBlockPos();
   protected boolean enableCulling = true;
   private int cullCompletionFlags;
   private int cullResultFlags;
   protected RandomSource random;
   protected boolean forceOpaque;
   protected LightPipelineProvider lighters;
   protected final QuadLightData quadLightData = new QuadLightData();
   protected boolean useAmbientOcclusion;
   protected LightMode defaultLightMode = LightMode.FLAT;

   @Override
   public MutableQuadViewImpl getForEmitting() {
      this.editorQuad.clear();
      return this.editorQuad;
   }

   public boolean shouldDrawSide(Direction facing) {
      MutableBlockPos neighborPos = this.cachedPositionObject;
      neighborPos.setWithOffset(this.pos, facing);
      BlockState neighborBlockState = this.level.getBlockState(neighborPos);
      VoxelShape neighborShape = neighborBlockState.getFaceOcclusionShape(DirectionUtil.getOpposite(facing));
      if (ShapeComparisonCache.isFullShape(neighborShape)) {
         return false;
      } else if (this.state.skipRendering(neighborBlockState, facing)) {
         return false;
      } else if (PlatformBlockAccess.getInstance().shouldSkipRender(this.level, this.state, neighborBlockState, this.pos, neighborPos, facing)) {
         return false;
      } else if (!ShapeComparisonCache.isEmptyShape(neighborShape) && neighborBlockState.canOcclude()) {
         VoxelShape selfShape = this.state.getFaceOcclusionShape(facing);
         return ShapeComparisonCache.isEmptyShape(selfShape) ? true : this.occlusionCache.get().lookup(selfShape, neighborShape);
      } else {
         return true;
      }
   }

   public boolean isFaceCulled(@Nullable Direction face) {
      if (face != null && this.enableCulling) {
         int mask = 1 << face.get3DDataValue();
         if ((this.cullCompletionFlags & mask) == 0) {
            this.cullCompletionFlags |= mask;
            if (this.shouldDrawSide(face)) {
               this.cullResultFlags |= mask;
               return false;
            } else {
               return true;
            }
         } else {
            return (this.cullResultFlags & mask) == 0;
         }
      } else {
         return false;
      }
   }

   protected void renderQuad(MutableQuadViewImpl quad) {
      if (!this.isFaceCulled(quad.getCullFace())) {
         this.processQuad(quad);
      }
   }

   protected abstract void processQuad(MutableQuadViewImpl var1);

   protected void prepareCulling(boolean enableCulling) {
      this.enableCulling = enableCulling;
      this.cullCompletionFlags = 0;
      this.cullResultFlags = 0;
   }

   protected void prepareAoInfo(boolean modelAo) {
      this.useAmbientOcclusion = this.slice.useAmbientOcclusion();
      this.defaultLightMode = this.useAmbientOcclusion
            && modelAo
            && this.state != null
            && PlatformBlockAccess.getInstance().getLightEmission(this.state, this.level, this.pos) == 0
         ? LightMode.SMOOTH
         : LightMode.FLAT;
   }

   protected void shadeQuad(MutableQuadViewImpl quad, LightMode lightMode, boolean emissive, SodiumShadeMode shadeMode) {
      LightPipeline lighter = this.lighters.getLighter(lightMode);
      QuadLightData data = this.quadLightData;
      lighter.calculate(quad, this.pos, data, quad.getCullFace(), quad.getLightFace(), quad.hasShade(), shadeMode == SodiumShadeMode.ENHANCED);
      if (emissive) {
         for (int i = 0; i < 4; i++) {
            quad.setLight(i, 15728880);
         }
      } else {
         int[] lightmaps = data.lm;

         for (int i = 0; i < 4; i++) {
            quad.setLight(i, ColorHelper.maxBrightness(quad.getLight(i), lightmaps[i]));
         }
      }
   }

   public void bufferDefaultModel(BlockStateModelPart part, Predicate<Direction> cullTest, Consumer<MutableQuadViewImpl> emitter) {
      MutableQuadViewImpl editorQuad = this.editorQuad;
      this.prepareAoInfo(part.useAmbientOcclusion());

      for (int i = 0; i <= 6; i++) {
         Direction cullFace = ModelHelper.faceFromIndex(i);
         if (!cullTest.test(cullFace)) {
            List<BakedQuad> quads = PlatformModelAccess.getInstance().getQuads(this.level, this.pos, part, this.state, cullFace, this.random);
            int count = quads.size();
            AmbientOcclusionMode ao = PlatformBlockAccess.getInstance().usesAmbientOcclusion(part, this.state, null, this.slice, this.pos);

            for (int j = 0; j < count; j++) {
               BakedQuad q = quads.get(j);
               editorQuad.fromBakedQuad(q);
               editorQuad.setCullFace(cullFace);
               editorQuad.setAmbientOcclusion(ao.toTriState());
               editorQuad.setShadeMode(SodiumShadeMode.ENHANCED);
               emitter.accept(editorQuad);
            }
         }
      }

      editorQuad.clear();
   }

   public class BlockEmitter extends MutableQuadViewImpl {
      public BlockEmitter() {
         this.data = new int[EncodingFormat.TOTAL_STRIDE];
         this.clear();
      }

      @Override
      public void emitDirectly() {
         AbstractBlockRenderContext.this.renderQuad(this);
      }

      public void emitPart(BlockStateModelPart part, Predicate<@Nullable Direction> cullTest, Consumer<MutableQuadViewImpl> emitter) {
         AbstractBlockRenderContext.this.bufferDefaultModel(part, cullTest, emitter);
      }
   }
}
