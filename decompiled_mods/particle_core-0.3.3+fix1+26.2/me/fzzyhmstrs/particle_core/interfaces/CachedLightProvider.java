package me.fzzyhmstrs.particle_core.interfaces;

import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;

public interface CachedLightProvider {
   ConcurrentHashMap<BlockPos, Integer> particle_core_getCache();
}
