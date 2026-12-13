package bl4ckscor3.mod.snowundertrees.manager;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

public interface SnowManager {
   boolean placeSnow(WorldGenLevel var1, BlockPos var2);

   boolean canBeReplaced(BlockState var1);

   boolean isSnow(WorldGenLevel var1, BlockPos var2);

   BlockState getStateAfterMelting(BlockState var1, WorldGenLevel var2, BlockPos var3);
}
