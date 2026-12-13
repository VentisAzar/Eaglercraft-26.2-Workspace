package ca.fxco.moreculling.mixin.blocks.cullshape;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MossyCarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MossyCarpetBlock.class)
public class MossyCarpetBlock_voxelMixin extends Block {
   public MossyCarpetBlock_voxelMixin(Properties properties) {
      super(properties);
   }

   public VoxelShape getOcclusionShape(BlockState state) {
      return super.getOcclusionShape(this.defaultBlockState());
   }
}
