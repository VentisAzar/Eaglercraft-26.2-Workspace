package com.ishland.c2me.base.mixin.access;

import net.minecraft.server.level.DistanceManager.FixedPlayerDistanceChunkTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FixedPlayerDistanceChunkTracker.class)
public interface IChunkLevelManagerDistanceFromNearestPlayerTracker {
   @Accessor("maxDistance")
   int getMaxDistance();
}
