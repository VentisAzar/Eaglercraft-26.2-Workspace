package ca.fxco.moreculling.mixin.blocks.cullshape;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(CampfireBlock.class)
public abstract class CampfireBlock_voxelMixin extends Block {
   @Unique
   private static final VoxelShape moreculling$CULL_SHAPE_X = Shapes.or(
      Block.box(0.0, 0.0, 1.0, 16.0, 4.0, 5.0),
      new VoxelShape[]{
         Block.box(11.0, 3.0, 0.0, 15.0, 7.0, 16.0),
         Block.box(0.0, 0.0, 11.0, 16.0, 4.0, 15.0),
         Block.box(1.0, 3.0, 0.0, 5.0, 7.0, 16.0),
         Block.box(0.0, 0.0, 5.0, 16.0, 1.0, 11.0)
      }
   );
   @Unique
   private static final VoxelShape moreculling$CULL_SHAPE_Z = Shapes.or(
      Block.box(1.0, 0.0, 0.0, 5.0, 4.0, 16.0),
      new VoxelShape[]{
         Block.box(0.0, 3.0, 11.0, 16.0, 7.0, 15.0),
         Block.box(11.0, 0.0, 0.0, 15.0, 4.0, 16.0),
         Block.box(0.0, 3.0, 1.0, 16.0, 7.0, 5.0),
         Block.box(5.0, 0.0, 0.0, 11.0, 1.0, 16.0)
      }
   );

   public CampfireBlock_voxelMixin(Properties settings) {
      super(settings);
   }

   public VoxelShape getOcclusionShape(BlockState state) {
      return ((Direction)state.getValue(CampfireBlock.FACING)).getAxis() == Axis.X ? moreculling$CULL_SHAPE_X : moreculling$CULL_SHAPE_Z;
   }
}
