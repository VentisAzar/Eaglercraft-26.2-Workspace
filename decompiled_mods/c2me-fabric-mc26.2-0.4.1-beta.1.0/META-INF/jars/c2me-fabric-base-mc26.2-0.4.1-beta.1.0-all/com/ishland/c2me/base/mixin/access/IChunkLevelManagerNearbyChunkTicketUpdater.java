package com.ishland.c2me.base.mixin.access;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import net.minecraft.server.level.DistanceManager.PlayerTicketTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerTicketTracker.class)
public interface IChunkLevelManagerNearbyChunkTicketUpdater {
   @Accessor("queueLevels")
   Long2IntMap getDistances();
}
