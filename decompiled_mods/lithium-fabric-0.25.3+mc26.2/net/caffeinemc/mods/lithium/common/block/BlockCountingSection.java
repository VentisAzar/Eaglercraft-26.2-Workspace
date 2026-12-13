package net.caffeinemc.mods.lithium.common.block;

import net.minecraft.world.level.block.state.BlockState;

public interface BlockCountingSection {
   boolean lithium$mayContainAny(TrackedBlockStatePredicate var1);

   short lithium$getCount(int var1);

   default short lithium$getCount(TrackedBlockStatePredicate trackedBlockStatePredicate) {
      return this.lithium$getCount(trackedBlockStatePredicate.getIndex());
   }

   void lithium$trackBlockStateChange(BlockState var1, BlockState var2);
}
