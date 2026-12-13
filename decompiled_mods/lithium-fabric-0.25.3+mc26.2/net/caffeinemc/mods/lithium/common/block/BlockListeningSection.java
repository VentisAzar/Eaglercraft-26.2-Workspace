package net.caffeinemc.mods.lithium.common.block;

import net.caffeinemc.mods.lithium.common.tracking.block.SectionedBlockChangeTracker;
import net.minecraft.world.level.Level;

public interface BlockListeningSection {
   void lithium$addToCallback(SectionedBlockChangeTracker var1, long var2, Level var4);

   void lithium$removeFromCallback(SectionedBlockChangeTracker var1);
}
