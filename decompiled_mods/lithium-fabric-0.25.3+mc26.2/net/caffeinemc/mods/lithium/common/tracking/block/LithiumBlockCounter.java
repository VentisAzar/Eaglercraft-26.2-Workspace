package net.caffeinemc.mods.lithium.common.tracking.block;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer.CountConsumer;

public interface LithiumBlockCounter extends CountConsumer<BlockState> {
   void lithium$initBlockCounter(short[] var1);
}
