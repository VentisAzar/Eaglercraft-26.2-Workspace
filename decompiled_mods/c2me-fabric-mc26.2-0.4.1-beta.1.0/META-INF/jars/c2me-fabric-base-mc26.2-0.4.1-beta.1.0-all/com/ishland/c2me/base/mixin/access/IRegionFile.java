package com.ishland.c2me.base.mixin.access;

import java.io.IOException;
import java.nio.ByteBuffer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RegionFile.class)
public interface IRegionFile {
   @Invoker("write")
   void invokeWriteChunk(ChunkPos var1, ByteBuffer var2) throws IOException;

   @Accessor("version")
   RegionFileVersion getCompressionFormat();
}
