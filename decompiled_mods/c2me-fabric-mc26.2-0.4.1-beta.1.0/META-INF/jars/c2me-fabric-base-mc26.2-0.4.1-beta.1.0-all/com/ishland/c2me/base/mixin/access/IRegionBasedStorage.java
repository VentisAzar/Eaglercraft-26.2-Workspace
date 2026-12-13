package com.ishland.c2me.base.mixin.access;

import java.io.IOException;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RegionFileStorage.class)
public interface IRegionBasedStorage {
   @Invoker("getRegionFile")
   RegionFile invokeGetRegionFile(ChunkPos var1) throws IOException;
}
