package net.caffeinemc.mods.sodium.client.gpu.arena.staging;

import com.mojang.blaze3d.buffers.GpuBuffer;
import java.nio.ByteBuffer;

public interface StagingBuffer {
   void enqueueCopy(ByteBuffer var1, GpuBuffer var2, long var3);

   void flush();

   void delete();

   void flip();

   long getUploadSizeLimit(long var1);
}
