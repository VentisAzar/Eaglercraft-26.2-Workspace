package ca.fxco.moreculling.mixin.models.cullshape;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.api.blockstate.StateCullingShapeCache;
import ca.fxco.moreculling.api.model.BakedOpacity;
import ca.fxco.moreculling.mixin.accessors.BlockBehaviourAccessor;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockStateBase.class)
public abstract class BlockStateBase_cullShapeMixin implements StateCullingShapeCache {
   @Shadow
   @Final
   private boolean canOcclude;
   @Shadow
   private VoxelShape[] occlusionShapesByFace;
   @Shadow
   @Final
   private static VoxelShape[] EMPTY_OCCLUSION_SHAPES;
   @Shadow
   @Final
   private static VoxelShape[] FULL_BLOCK_OCCLUSION_SHAPES;
   @Shadow
   @Final
   private static Direction[] DIRECTIONS;
   @Unique
   private VoxelShape[] moreculling$cullingShapesByFace;

   @Shadow
   protected abstract BlockState asState();

   @Shadow
   public abstract Block getBlock();

   @Override
   public void moreculling$initCustomCullingShape() {
      VoxelShape voxelShape = null;
      if (MoreCulling.bakedModelManager != null) {
         BlockStateModel model = MoreCulling.bakedModelManager.getBlockStateModelSet().get(this.asState());
         if (model != null) {
            if (((BakedOpacity)model).moreculling$getHasAutoModelShape() && this.canOcclude) {
               this.moreculling$cullingShapesByFace = this.occlusionShapesByFace;
               return;
            }

            voxelShape = ((BakedOpacity)model).moreculling$getCullingShape(this.asState());
         }
      }

      if (voxelShape == null) {
         if (this.canOcclude) {
            this.moreculling$cullingShapesByFace = this.occlusionShapesByFace;
            return;
         }

         voxelShape = ((BlockBehaviourAccessor)this.getBlock()).moreculling$getOcclusionShape(this.asState());
         if (voxelShape == Shapes.block()) {
            this.moreculling$cullingShapesByFace = this.occlusionShapesByFace;
            return;
         }
      }

      if (voxelShape == Shapes.empty() || voxelShape.isEmpty()) {
         this.moreculling$cullingShapesByFace = EMPTY_OCCLUSION_SHAPES;
      } else if (Block.isShapeFullBlock(voxelShape)) {
         this.moreculling$cullingShapesByFace = FULL_BLOCK_OCCLUSION_SHAPES;
      } else {
         this.moreculling$cullingShapesByFace = new VoxelShape[DIRECTIONS.length];

         for (Direction direction : DIRECTIONS) {
            this.moreculling$cullingShapesByFace[direction.ordinal()] = voxelShape.getFaceShape(direction);
         }
      }
   }

   @Override
   public VoxelShape moreculling$getFaceCullingShape(Direction face) {
      if (this.moreculling$cullingShapesByFace == null) {
         this.moreculling$cullingShapesByFace = EMPTY_OCCLUSION_SHAPES;
         this.moreculling$initCustomCullingShape();
      }

      return this.moreculling$cullingShapesByFace[face.ordinal()];
   }
}
