package ca.fxco.moreculling.mixin.blocks.cullshape;

import net.minecraft.core.Direction;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EndRodBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EndRodBlock.class)
public class EndRodBlock_voxelMixin extends Block {
   @Unique
   private static final VoxelShape[] moreculling$SHAPES = (VoxelShape[])Util.make(new VoxelShape[6], voxelShapes -> {
      voxelShapes[0] = Shapes.or(Block.box(6.0, 15.0, 6.0, 10.0, 16.0, 10.0), Block.box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0));
      voxelShapes[1] = Shapes.or(Block.box(6.0, 0.0, 6.0, 10.0, 1.0, 10.0), Block.box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0));
      voxelShapes[2] = Shapes.or(Block.box(6.0, 6.0, 15.0, 10.0, 10.0, 16.0), Block.box(7.0, 7.0, 0.0, 9.0, 9.0, 16.0));
      voxelShapes[3] = Shapes.or(Block.box(6.0, 6.0, 0.0, 10.0, 10.0, 1.0), Block.box(7.0, 7.0, 0.0, 9.0, 9.0, 16.0));
      voxelShapes[4] = Shapes.or(Block.box(15.0, 6.0, 6.0, 16.0, 10.0, 10.0), Block.box(0.0, 7.0, 7.0, 16.0, 9.0, 9.0));
      voxelShapes[5] = Shapes.or(Block.box(0.0, 6.0, 6.0, 1.0, 10.0, 10.0), Block.box(0.0, 7.0, 7.0, 16.0, 9.0, 9.0));
   });

   public EndRodBlock_voxelMixin(Properties properties) {
      super(properties);
   }

   public VoxelShape getOcclusionShape(BlockState state) {
      return moreculling$SHAPES[((Direction)state.getValue(BlockStateProperties.FACING)).ordinal()];
   }
}
