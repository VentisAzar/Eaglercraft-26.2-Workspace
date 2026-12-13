package com.ishland.c2me.base.mixin.access;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkMap.DistanceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DistanceManager.class)
public interface IThreadedAnvilChunkStorageLevelManager {
   @Accessor("this$0")
   ChunkMap c2me$getSuperClass();
}
