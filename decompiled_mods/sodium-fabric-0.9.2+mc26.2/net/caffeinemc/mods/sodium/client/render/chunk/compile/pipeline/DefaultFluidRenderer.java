package net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline;

import com.google.common.base.Suppliers;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.function.Supplier;
import net.caffeinemc.mods.sodium.api.util.ColorARGB;
import net.caffeinemc.mods.sodium.api.util.NormI8;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.model.color.ColorProvider;
import net.caffeinemc.mods.sodium.client.model.light.LightMode;
import net.caffeinemc.mods.sodium.client.model.light.LightPipeline;
import net.caffeinemc.mods.sodium.client.model.light.LightPipelineProvider;
import net.caffeinemc.mods.sodium.client.model.light.data.QuadLightData;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuad;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadViewMutable;
import net.caffeinemc.mods.sodium.client.model.quad.properties.ModelQuadFacing;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.buffers.ChunkModelBuilder;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.TranslucentGeometryCollector;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.builder.ChunkMeshBufferBuilder;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder;
import net.caffeinemc.mods.sodium.client.services.PlatformBlockAccess;
import net.caffeinemc.mods.sodium.client.util.DirectionUtil;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DefaultFluidRenderer {
   public static final float EPSILON = 0.001F;
   private static final float ALIGNED_EQUALS_EPSILON = 0.011F;
   private static final float DISCARD_SAMPLE = -1.0F;
   private static final float FULL_HEIGHT = 0.8888889F;
   private final boolean hiddenFluidCulling;
   private final boolean improvedFluidShaping;
   private final MutableBlockPos scratchPos = new MutableBlockPos();
   private final MutableBlockPos secondScratchPos = new MutableBlockPos();
   private float scratchHeight = 0.0F;
   private int scratchSamples = 0;
   private final IntList stack = new IntArrayList();
   private long visited = 0L;
   private final Supplier<ShapeComparisonCache> occlusionCache = Suppliers.memoize(ShapeComparisonCache::new);
   private final ModelQuadViewMutable quad = new ModelQuad();
   private final LightPipeline smoothLighter;
   private final LightPipeline flatLighter;
   private final QuadLightData quadLightData = new QuadLightData();
   private final int[] quadColors = new int[4];
   private final float[] brightness = new float[4];
   private final ChunkVertexEncoder.Vertex[] vertices = ChunkVertexEncoder.Vertex.uninitializedQuad();
   private static final int NO_EXPOSURE = 0;
   private static final int OUTWARDS_EXPOSED = 1;
   private static final int BOTH_EXPOSED = 3;

   public DefaultFluidRenderer(LightPipelineProvider lighters) {
      this.quad.setLightFace(Direction.UP);
      this.smoothLighter = lighters.getLighter(LightMode.SMOOTH);
      this.flatLighter = lighters.getFlatFluidLighter();
      this.hiddenFluidCulling = SodiumClientMod.options().quality.hiddenFluidCulling;
      this.improvedFluidShaping = SodiumClientMod.options().quality.improvedFluidShaping;
   }

   private boolean isFullBlockFluidSideVisible(BlockGetter view, BlockPos selfPos, Direction facing, FluidState fluid) {
      BlockState otherState = view.getBlockState(this.secondScratchPos.setWithOffset(selfPos, facing));
      if (PlatformBlockAccess.getInstance().shouldOccludeFluid(facing.getOpposite(), otherState, fluid)) {
         return false;
      }

      if (otherState.getFluidState().getType().isSame(fluid.getType())) {
         return false;
      }

      if (facing == Direction.UP) {
         return true;
      }

      if (!otherState.canOcclude()) {
         return true;
      }

      VoxelShape otherShape = otherState.getFaceOcclusionShape(DirectionUtil.getOpposite(facing));
      return ShapeComparisonCache.isEmptyShape(otherShape) ? true : !ShapeComparisonCache.isFullShape(otherShape);
   }

   private boolean isFluidSelfVisible(BlockState selfBlockState, Direction facing, VoxelShape fluidShape) {
      if (selfBlockState.canOcclude()) {
         VoxelShape selfShape = selfBlockState.getFaceOcclusionShape(facing);
         if (!ShapeComparisonCache.isEmptyShape(selfShape)) {
            if (ShapeComparisonCache.isFullShape(selfShape) && ShapeComparisonCache.isFullShape(fluidShape)) {
               return false;
            }

            return this.occlusionCache.get().lookup(fluidShape, selfShape);
         }
      }

      return true;
   }

   private boolean isFullBlockFluidSelfVisible(BlockState blockState, Direction dir) {
      return this.isFluidSelfVisible(blockState, dir, Shapes.block());
   }

   private boolean isFluidSideExposed(BlockAndTintGetter world, BlockState ownBlockState, BlockPos neighborPos, Direction facing, float height) {
      return this.isFluidSideExposed(ownBlockState, world.getBlockState(neighborPos), facing, height);
   }

   private boolean isFluidSideExposed(BlockState ownBlockState, BlockState neighborBlockState, Direction facing, float height) {
      if (height <= 0.0F) {
         return false;
      }

      if (!neighborBlockState.canOcclude()) {
         return true;
      }

      if (facing == Direction.UP && height < 1.0F) {
         return true;
      }

      VoxelShape neighborShape = neighborBlockState.getFaceOcclusionShape(DirectionUtil.getOpposite(facing));
      if (ShapeComparisonCache.isEmptyShape(neighborShape)) {
         return true;
      }

      if (ShapeComparisonCache.isFullShape(neighborShape)) {
         return false;
      }

      VoxelShape fluidShape;
      if (height >= 1.0F) {
         fluidShape = Shapes.block();
      } else {
         fluidShape = Shapes.box(0.0, 0.0, 0.0, 1.0, height, 1.0);
      }

      VoxelShape ownShape = ownBlockState.getFaceOcclusionShape(facing);
      return this.occlusionCache.get().lookup(fluidShape, neighborShape, ownShape);
   }

   private boolean isSideExposedOffset(BlockAndTintGetter world, BlockState ownBlockState, BlockPos originPos, Direction dir, float height) {
      return this.isFluidSideExposed(world, ownBlockState, this.scratchPos.setWithOffset(originPos, dir), dir, height);
   }

   private boolean isFullBlockFluidVisible(BlockAndTintGetter world, BlockPos pos, Direction dir, BlockState blockState, FluidState fluid) {
      return this.isFullBlockFluidSelfVisible(blockState, dir) && this.isFullBlockFluidSideVisible(world, pos, dir, fluid);
   }

   private float sampleFluidHeight(BlockAndTintGetter world, Fluid fluid, BlockPos blockPos) {
      BlockState blockState = world.getBlockState(blockPos);
      FluidState fluidState = blockState.getFluidState();
      if (fluid.isSame(fluidState.getType())) {
         FluidState fluidStateUp = world.getFluidState(this.scratchPos.setWithOffset(blockPos, Direction.UP));
         return fluid.isSame(fluidStateUp.getType()) ? 1.0F : fluidState.getOwnHeight();
      } else {
         return !blockState.isSolid() ? 0.0F : -1.0F;
      }
   }

   private float sampleFluidHeight(BlockAndTintGetter world, Fluid fluid, BlockPos origin, Direction offset) {
      return this.sampleFluidHeight(world, fluid, this.scratchPos.setWithOffset(origin, offset));
   }

   private void addHeightSample(float sample) {
      if (sample >= 0.8F) {
         this.scratchHeight += sample * 10.0F;
         this.scratchSamples += 10;
      } else if (sample >= 0.0F) {
         this.scratchHeight += sample;
         this.scratchSamples++;
      }
   }

   private float fluidCornerHeight(
      BlockAndTintGetter world,
      BlockPos origin,
      Fluid fluid,
      float fluidHeight,
      Direction dirA,
      Direction dirB,
      float fluidHeightA,
      float fluidHeightB,
      boolean exposedA,
      boolean exposedB
   ) {
      float cornerHeight;
      if (this.improvedFluidShaping) {
         float filteredHeightA = exposedA ? fluidHeightA : -1.0F;
         float filteredHeightB = exposedB ? fluidHeightB : -1.0F;
         if (filteredHeightA >= 1.0F || filteredHeightB >= 1.0F) {
            return 1.0F;
         }

         cornerHeight = this.sampleFluidCornerSmart(
            world, origin, fluid, dirA, dirB, fluidHeightA, fluidHeightB, exposedA, exposedB, filteredHeightA, filteredHeightB
         );
      } else {
         if (fluidHeightA >= 1.0F || fluidHeightB >= 1.0F) {
            return 1.0F;
         }

         cornerHeight = this.sampleFluidCornerBasic(world, origin, fluid, dirA, dirB, fluidHeightA, fluidHeightB);
      }

      if (cornerHeight >= 1.0F) {
         return 1.0F;
      }

      this.addHeightSample(fluidHeight);
      float result = this.scratchHeight / this.scratchSamples;
      this.scratchHeight = 0.0F;
      this.scratchSamples = 0;
      return result;
   }

   private float sampleFluidCornerSmart(
      BlockAndTintGetter world,
      BlockPos origin,
      Fluid fluid,
      Direction dirA,
      Direction dirB,
      float fluidHeightA,
      float fluidHeightB,
      boolean exposedA,
      boolean exposedB,
      float filteredHeightA,
      float filteredHeightB
   ) {
      boolean exposedADB = false;
      if (filteredHeightA > 0.0F || filteredHeightB > 0.0F) {
         BlockPos aNeighbor = this.scratchPos.setWithOffset(origin, dirA);
         BlockState aNeighborState = world.getBlockState(aNeighbor);
         boolean exposedAD = this.isFullBlockFluidSelfVisible(aNeighborState, dirB) && this.isSideExposedOffset(world, aNeighborState, aNeighbor, dirB, 1.0F);
         BlockPos bNeighbor = this.scratchPos.setWithOffset(origin, dirB);
         BlockState bNeighborState = world.getBlockState(bNeighbor);
         boolean exposedBD = this.isFullBlockFluidSelfVisible(bNeighborState, dirA) && this.isSideExposedOffset(world, bNeighborState, bNeighbor, dirA, 1.0F);
         exposedADB = exposedAD && exposedBD;
         if (exposedA && exposedAD || exposedB && exposedBD) {
            BlockPos abNeighbor = this.scratchPos.set(origin).move(dirA).move(dirB);
            float height = this.sampleFluidHeight(world, fluid, abNeighbor);
            if (height >= 1.0F) {
               return 1.0F;
            }

            this.addHeightSample(height);
         }
      }

      if (exposedA || exposedB && exposedADB) {
         this.addHeightSample(fluidHeightA);
      }

      if (exposedB || exposedA && exposedADB) {
         this.addHeightSample(fluidHeightB);
      }

      return Float.NaN;
   }

   private float sampleFluidCornerBasic(
      BlockAndTintGetter world, BlockPos origin, Fluid fluid, Direction dirA, Direction dirB, float fluidHeightA, float fluidHeightB
   ) {
      if (fluidHeightA > 0.0F || fluidHeightB > 0.0F) {
         BlockPos abNeighbor = this.scratchPos.set(origin).move(dirA).move(dirB);
         float height = this.sampleFluidHeight(world, fluid, abNeighbor);
         if (height >= 1.0F) {
            return 1.0F;
         }

         this.addHeightSample(height);
      }

      this.addHeightSample(fluidHeightA);
      this.addHeightSample(fluidHeightB);
      return Float.NaN;
   }

   public void render(
      LevelSlice level,
      BlockState blockState,
      FluidState fluidState,
      BlockPos blockPos,
      BlockPos offset,
      TranslucentGeometryCollector collector,
      ChunkModelBuilder meshBuilder,
      Material material,
      ColorProvider<FluidState> colorProvider,
      FluidModel sprites
   ) {
      Fluid fluid = fluidState.getType();
      boolean upVisible = this.isFullBlockFluidVisible(level, blockPos, Direction.UP, blockState, fluidState);
      boolean downVisible = this.isFullBlockFluidVisible(level, blockPos, Direction.DOWN, blockState, fluidState)
         && this.isSideExposedOffset(level, blockState, blockPos, Direction.DOWN, 0.8888889F);
      boolean northSelfVisible = this.isFullBlockFluidSelfVisible(blockState, Direction.NORTH);
      boolean southSelfVisible = this.isFullBlockFluidSelfVisible(blockState, Direction.SOUTH);
      boolean westSelfVisible = this.isFullBlockFluidSelfVisible(blockState, Direction.WEST);
      boolean eastSelfVisible = this.isFullBlockFluidSelfVisible(blockState, Direction.EAST);
      boolean northVisible = northSelfVisible && this.isFullBlockFluidSideVisible(level, blockPos, Direction.NORTH, fluidState);
      boolean southVisible = southSelfVisible && this.isFullBlockFluidSideVisible(level, blockPos, Direction.SOUTH, fluidState);
      boolean westVisible = westSelfVisible && this.isFullBlockFluidSideVisible(level, blockPos, Direction.WEST, fluidState);
      boolean eastVisible = eastSelfVisible && this.isFullBlockFluidSideVisible(level, blockPos, Direction.EAST, fluidState);
      if (upVisible || downVisible || eastVisible || westVisible || northVisible || southVisible) {
         boolean isWater = fluidState.is(FluidTags.WATER);
         float fluidHeight = this.sampleFluidHeight(level, fluid, blockPos);
         float northWestHeight;
         float southWestHeight;
         float southEastHeight;
         float northEastHeight;
         if (fluidHeight >= 1.0F) {
            northWestHeight = 1.0F;
            southWestHeight = 1.0F;
            southEastHeight = 1.0F;
            northEastHeight = 1.0F;
         } else {
            boolean northExposed = northSelfVisible && this.isSideExposedOffset(level, blockState, blockPos, Direction.NORTH, 1.0F);
            boolean southExposed = southSelfVisible && this.isSideExposedOffset(level, blockState, blockPos, Direction.SOUTH, 1.0F);
            boolean westExposed = westSelfVisible && this.isSideExposedOffset(level, blockState, blockPos, Direction.WEST, 1.0F);
            boolean eastExposed = eastSelfVisible && this.isSideExposedOffset(level, blockState, blockPos, Direction.EAST, 1.0F);
            float heightNorth = this.sampleFluidHeight(level, fluid, blockPos, Direction.NORTH);
            float heightSouth = this.sampleFluidHeight(level, fluid, blockPos, Direction.SOUTH);
            float heightEast = this.sampleFluidHeight(level, fluid, blockPos, Direction.EAST);
            float heightWest = this.sampleFluidHeight(level, fluid, blockPos, Direction.WEST);
            northWestHeight = this.fluidCornerHeight(
               level, blockPos, fluid, fluidHeight, Direction.NORTH, Direction.WEST, heightNorth, heightWest, northExposed, westExposed
            );
            southWestHeight = this.fluidCornerHeight(
               level, blockPos, fluid, fluidHeight, Direction.SOUTH, Direction.WEST, heightSouth, heightWest, southExposed, westExposed
            );
            southEastHeight = this.fluidCornerHeight(
               level, blockPos, fluid, fluidHeight, Direction.SOUTH, Direction.EAST, heightSouth, heightEast, southExposed, eastExposed
            );
            northEastHeight = this.fluidCornerHeight(
               level, blockPos, fluid, fluidHeight, Direction.NORTH, Direction.EAST, heightNorth, heightEast, northExposed, eastExposed
            );
            northVisible &= northExposed;
            southVisible &= southExposed;
            westVisible &= westExposed;
            eastVisible &= eastExposed;
         }

         float yOffset = !downVisible ? 0.0F : 0.001F;
         ModelQuadViewMutable quad = this.quad;
         LightPipeline lighter = isWater && level.useAmbientOcclusion() ? this.smoothLighter : this.flatLighter;
         quad.setFlags(0);
         if (upVisible) {
            float totalMinHeight = Math.min(Math.min(northWestHeight, southWestHeight), Math.min(southEastHeight, northEastHeight));
            upVisible = this.isSideExposedOffset(level, blockState, blockPos, Direction.UP, totalMinHeight);
         }

         boolean inwardsUpFaceVisible = true;
         if (upVisible && fluidState.isSource()) {
            int exposureResult = this.getUpFaceExposureByNeighbors(level, blockPos, fluidState);
            if (this.hiddenFluidCulling) {
               upVisible = exposureResult != 0;
            }

            inwardsUpFaceVisible = exposureResult == 3;
         }

         if (upVisible) {
            northWestHeight -= 0.001F;
            southWestHeight -= 0.001F;
            southEastHeight -= 0.001F;
            northEastHeight -= 0.001F;
            Vec3 velocity = fluidState.getFlow(level, blockPos);
            float u3;
            float u4;
            float v1;
            float v2;
            float v3;
            float v4;
            TextureAtlasSprite sprite;
            float u1;
            float u2;
            if (velocity.x == 0.0 && velocity.z == 0.0) {
               sprite = sprites.stillMaterial().sprite();
               u1 = sprite.getU(0.0F);
               v1 = sprite.getV(0.0F);
               u2 = u1;
               v2 = sprite.getV(1.0F);
               u3 = sprite.getU(1.0F);
               v3 = v2;
               u4 = u3;
               v4 = v1;
            } else {
               sprite = sprites.flowingMaterial().sprite();
               float dir = (float)Mth.atan2(velocity.z, velocity.x) - (float) (Math.PI / 2);
               float sin = Mth.sin(dir) * 0.25F;
               float cos = Mth.cos(dir) * 0.25F;
               u1 = sprite.getU(0.5F + (-cos - sin));
               v1 = sprite.getV(0.5F + -cos + sin);
               u2 = sprite.getU(0.5F + -cos + sin);
               v2 = sprite.getV(0.5F + cos + sin);
               u3 = sprite.getU(0.5F + cos + sin);
               v3 = sprite.getV(0.5F + (cos - sin));
               u4 = sprite.getU(0.5F + (cos - sin));
               v4 = sprite.getV(0.5F + (-cos - sin));
            }

            quad.setSprite(sprite);
            boolean aligned = isAlignedEquals(northEastHeight, northWestHeight)
               && isAlignedEquals(northWestHeight, southEastHeight)
               && isAlignedEquals(southEastHeight, southWestHeight)
               && isAlignedEquals(southWestHeight, northEastHeight);
            boolean creaseNorthEastSouthWest = aligned
               || northEastHeight > northWestHeight && northEastHeight > southEastHeight
               || northEastHeight < northWestHeight && northEastHeight < southEastHeight
               || southWestHeight > northWestHeight && southWestHeight > southEastHeight
               || southWestHeight < northWestHeight && southWestHeight < southEastHeight;
            if (creaseNorthEastSouthWest) {
               setVertex(quad, 1, 0.0F, northWestHeight, 0.0F, u1, v1);
               setVertex(quad, 2, 0.0F, southWestHeight, 1.0F, u2, v2);
               setVertex(quad, 3, 1.0F, southEastHeight, 1.0F, u3, v3);
               setVertex(quad, 0, 1.0F, northEastHeight, 0.0F, u4, v4);
            } else {
               setVertex(quad, 0, 0.0F, northWestHeight, 0.0F, u1, v1);
               setVertex(quad, 1, 0.0F, southWestHeight, 1.0F, u2, v2);
               setVertex(quad, 2, 1.0F, southEastHeight, 1.0F, u3, v3);
               setVertex(quad, 3, 1.0F, northEastHeight, 0.0F, u4, v4);
            }

            this.updateQuad(quad, level, blockPos, lighter, Direction.UP, ModelQuadFacing.POS_Y, 1.0F, colorProvider, fluidState);
            this.writeQuad(meshBuilder, collector, material, offset, quad, aligned ? ModelQuadFacing.POS_Y : ModelQuadFacing.UNASSIGNED, false);
            if (inwardsUpFaceVisible) {
               this.writeQuad(meshBuilder, collector, material, offset, quad, aligned ? ModelQuadFacing.NEG_Y : ModelQuadFacing.UNASSIGNED, true);
            }
         }

         if (downVisible) {
            TextureAtlasSprite sprite = sprites.stillMaterial().sprite();
            float minU = sprite.getU0();
            float maxU = sprite.getU1();
            float minV = sprite.getV0();
            float maxV = sprite.getV1();
            quad.setSprite(sprite);
            setVertex(quad, 0, 0.0F, yOffset, 1.0F, minU, maxV);
            setVertex(quad, 1, 0.0F, yOffset, 0.0F, minU, minV);
            setVertex(quad, 2, 1.0F, yOffset, 0.0F, maxU, minV);
            setVertex(quad, 3, 1.0F, yOffset, 1.0F, maxU, maxV);
            this.updateQuad(quad, level, blockPos, lighter, Direction.DOWN, ModelQuadFacing.NEG_Y, 1.0F, colorProvider, fluidState);
            this.writeQuad(meshBuilder, collector, material, offset, quad, ModelQuadFacing.NEG_Y, false);
            MutableBlockPos below = this.secondScratchPos.setWithOffset(blockPos, Direction.DOWN);
            BlockState blockStateBelow = level.getBlockState(below);
            if (!PlatformBlockAccess.getInstance().shouldShowFluidOverlay(blockStateBelow, level, this.scratchPos, fluidState)) {
               boolean northIsFluid = level.getFluidState(this.scratchPos.setWithOffset(below, Direction.NORTH)).getType().isSame(fluid);
               boolean southIsFluid = level.getFluidState(this.scratchPos.setWithOffset(below, Direction.SOUTH)).getType().isSame(fluid);
               boolean westIsFluid = level.getFluidState(this.scratchPos.setWithOffset(below, Direction.WEST)).getType().isSame(fluid);
               boolean eastIsFluid = level.getFluidState(this.scratchPos.setWithOffset(below, Direction.EAST)).getType().isSame(fluid);
               if (northIsFluid || southIsFluid || westIsFluid || eastIsFluid) {
                  this.writeQuad(meshBuilder, collector, material, offset, quad, ModelQuadFacing.POS_Y, true);
               }
            }
         }

         quad.setFlags(6);

         for (Direction dir : DirectionUtil.HORIZONTAL_DIRECTIONS) {
            float c1;
            float c2;
            float x1;
            float z1;
            float x2;
            float z2;
            switch (dir) {
               case NORTH:
                  if (!northVisible) {
                     continue;
                  }

                  c1 = northWestHeight;
                  c2 = northEastHeight;
                  x1 = 0.0F;
                  x2 = 1.0F;
                  z1 = 0.001F;
                  z2 = z1;
                  break;
               case SOUTH:
                  if (!southVisible) {
                     continue;
                  }

                  c1 = southEastHeight;
                  c2 = southWestHeight;
                  x1 = 1.0F;
                  x2 = 0.0F;
                  z1 = 0.999F;
                  z2 = z1;
                  break;
               case WEST:
                  if (!westVisible) {
                     continue;
                  }

                  c1 = southWestHeight;
                  c2 = northWestHeight;
                  x1 = 0.001F;
                  x2 = x1;
                  z1 = 1.0F;
                  z2 = 0.0F;
                  break;
               case EAST:
                  if (eastVisible) {
                     c1 = northEastHeight;
                     c2 = southEastHeight;
                     x1 = 0.999F;
                     x2 = x1;
                     z1 = 0.0F;
                     z2 = 1.0F;
                     break;
                  }
               default:
                  continue;
            }

            float sideFluidHeight = Math.max(c1, c2);
            this.scratchPos.setWithOffset(blockPos, dir);
            if (this.isFluidSideExposed(level, blockState, this.scratchPos, dir, sideFluidHeight)) {
               TextureAtlasSprite sprite = sprites.flowingMaterial().sprite();
               boolean isOverlay = false;
               if (sprites.overlayMaterial() != null) {
                  BlockState adjBlock = level.getBlockState(this.scratchPos);
                  if (PlatformBlockAccess.getInstance().shouldShowFluidOverlay(adjBlock, level, this.scratchPos, fluidState)) {
                     sprite = sprites.overlayMaterial().sprite();
                     isOverlay = true;
                  }
               }

               float u1 = sprite.getU(0.5F);
               float u2 = sprite.getU(0.0F);
               float v1 = sprite.getV((1.0F - c1) * 0.5F);
               float v2 = sprite.getV((1.0F - c2) * 0.5F);
               float v3 = sprite.getV(0.5F);
               quad.setSprite(sprite);
               setVertex(quad, 0, x2, c2, z2, u2, v2);
               setVertex(quad, 1, x2, yOffset, z2, u2, v3);
               setVertex(quad, 2, x1, yOffset, z1, u1, v3);
               setVertex(quad, 3, x1, c1, z1, u1, v1);
               float br = dir.getAxis() == Axis.Z ? 0.8F : 0.6F;
               ModelQuadFacing facing = ModelQuadFacing.fromDirection(dir);
               this.updateQuad(quad, level, blockPos, lighter, dir, facing, br, colorProvider, fluidState);
               this.writeQuad(meshBuilder, collector, material, offset, quad, facing, false);
               if (!isOverlay) {
                  this.writeQuad(meshBuilder, collector, material, offset, quad, facing.getOpposite(), true);
               }
            }
         }
      }
   }

   private int getUpFaceExposureByNeighbors(BlockAndTintGetter level, BlockPos origin, FluidState fluidState) {
      int radius = this.hiddenFluidCulling ? 2 : 1;
      this.visited = 0L;
      this.stack.clear();
      int result = 0;
      result |= this.visitExposureNeighbor(level, origin, fluidState, 0, 0);
      if (result == 3) {
         return result;
      }

      while (!this.stack.isEmpty()) {
         int z = this.stack.removeInt(this.stack.size() - 1);
         int x = this.stack.removeInt(this.stack.size() - 1);
         if (x < radius) {
            result |= this.visitExposureNeighbor(level, origin, fluidState, x + 1, z);
            if (result == 3) {
               return result;
            }
         }

         if (x > -radius) {
            result |= this.visitExposureNeighbor(level, origin, fluidState, x - 1, z);
            if (result == 3) {
               return result;
            }
         }

         if (z < radius) {
            result |= this.visitExposureNeighbor(level, origin, fluidState, x, z + 1);
            if (result == 3) {
               return result;
            }
         }

         if (z > -radius) {
            result |= this.visitExposureNeighbor(level, origin, fluidState, x, z - 1);
            if (result == 3) {
               return result;
            }
         }
      }

      return result;
   }

   private long offsetToMask(int x, int z) {
      return 1L << x + 2 + (z + 2) * 5;
   }

   private int visitExposureNeighbor(BlockAndTintGetter level, BlockPos origin, FluidState fluidState, int xOffset, int zOffset) {
      long upNeighborMask = this.offsetToMask(xOffset, zOffset);
      if ((this.visited & upNeighborMask) != 0L) {
         return 0;
      }

      this.visited |= upNeighborMask;
      BlockState neighborBlockState = level.getBlockState(this.scratchPos.setWithOffset(origin, xOffset, 0, zOffset));
      if (neighborBlockState.isSolidRender()) {
         return 0;
      }

      Fluid fluid = fluidState.getType();
      BlockState aboveBlockState = level.getBlockState(this.scratchPos.move(Direction.UP));
      boolean aboveIsSameFluid = aboveBlockState.getFluidState().isSourceOfType(fluid);
      int result = 0;
      if (neighborBlockState.getFluidState().isSourceOfType(fluid)) {
         if (!aboveIsSameFluid) {
            this.stack.add(xOffset);
            this.stack.add(zOffset);
         }
      } else {
         result = 1;
      }

      if (!aboveIsSameFluid && !aboveBlockState.isSolidRender()) {
         if (!PlatformBlockAccess.getInstance().shouldShowFluidOverlay(aboveBlockState, level, this.scratchPos, fluidState)) {
            return 3;
         }

         result |= 1;
      }

      return result;
   }

   private static boolean isAlignedEquals(float a, float b) {
      return Math.abs(a - b) <= 0.011F;
   }

   private void updateQuad(
      ModelQuadViewMutable quad,
      LevelSlice level,
      BlockPos pos,
      LightPipeline lighter,
      Direction dir,
      ModelQuadFacing facing,
      float brightness,
      ColorProvider<FluidState> colorProvider,
      FluidState fluidState
   ) {
      int normal;
      if (facing.isAligned()) {
         normal = facing.getPackedAlignedNormal();
      } else {
         normal = quad.calculateNormal();
      }

      quad.setFaceNormal(normal);
      QuadLightData light = this.quadLightData;
      lighter.calculate(quad, pos, light, null, dir, false, false);
      colorProvider.getColors(level, pos, this.scratchPos, fluidState, quad, this.quadColors, level.hasBiomeBlend());

      for (int i = 0; i < 4; i++) {
         this.quadColors[i] = ColorARGB.toABGR(this.quadColors[i]);
         this.brightness[i] = light.br[i] * brightness;
      }
   }

   private void writeQuad(
      ChunkModelBuilder builder,
      TranslucentGeometryCollector collector,
      Material material,
      BlockPos offset,
      ModelQuadView quad,
      ModelQuadFacing facing,
      boolean flip
   ) {
      ChunkVertexEncoder.Vertex[] vertices = this.vertices;

      for (int i = 0; i < 4; i++) {
         ChunkVertexEncoder.Vertex out = vertices[flip ? 3 - i + 1 & 3 : i];
         out.x = offset.getX() + quad.getX(i);
         out.y = offset.getY() + quad.getY(i);
         out.z = offset.getZ() + quad.getZ(i);
         out.color = this.quadColors[i];
         out.ao = this.brightness[i];
         out.u = quad.getTexU(i);
         out.v = quad.getTexV(i);
         out.light = this.quadLightData.lm[i];
      }

      TextureAtlasSprite sprite = quad.getSprite();
      if (sprite != null) {
         builder.addSprite(sprite);
      }

      if (material.isTranslucent() && collector != null) {
         int normal;
         if (facing.isAligned()) {
            normal = facing.getPackedAlignedNormal();
         } else {
            normal = quad.getFaceNormal();
         }

         if (flip) {
            normal = NormI8.flipPacked(normal);
         }

         if (collector.appendQuad(vertices, facing, normal)) {
            return;
         }
      }

      ChunkMeshBufferBuilder vertexBuffer = builder.getVertexBuffer(facing);
      vertexBuffer.push(vertices, material);
   }

   private static void setVertex(ModelQuadViewMutable quad, int i, float x, float y, float z, float u, float v) {
      quad.setX(i, x);
      quad.setY(i, y);
      quad.setZ(i, z);
      quad.setTexU(i, u);
      quad.setTexV(i, v);
   }
}
