package bl4ckscor3.mod.snowundertrees;

import com.dtteam.dynamictrees.data.tags.DTBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class DynamicTreesHandler {
   public static BlockPos findGround(WorldGenLevel level, MutableBlockPos pos) {
      pos.set(pos.getX(), pos.getY() - 1, pos.getZ());

      BlockState state;
      for (state = level.getBlockState(pos); state.isAir() || state.is(DTBlockTags.BRANCHES) || state.is(DTBlockTags.LEAVES); state = level.getBlockState(pos)) {
         int newY = pos.getY() - 1;
         if (newY < level.getMinY()) {
            return null;
         }

         pos.set(pos.getX(), newY, pos.getZ());
      }

      if (!state.is(DTBlockTags.FOLIAGE) && state.getBlock() != Blocks.SWEET_BERRY_BUSH) {
         pos.set(pos.getX(), pos.getY() + 1, pos.getZ());
      }

      return pos;
   }
}
