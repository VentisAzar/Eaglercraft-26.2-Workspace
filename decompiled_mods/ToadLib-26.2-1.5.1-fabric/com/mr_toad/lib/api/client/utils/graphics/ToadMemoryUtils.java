package com.mr_toad.lib.api.client.utils.graphics;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import org.lwjgl.system.MemoryUtil;

public class ToadMemoryUtils {
   public static ByteBuffer fromStream(InputStream stream) throws IOException {
      try (ReadableByteChannel channel = Channels.newChannel(stream)) {
         int initialCapacity = Math.max(stream.available(), 8192);
         ByteBuffer buffer = MemoryUtil.memAlloc(initialCapacity);

         while (channel.read(buffer) != -1) {
            if (!buffer.hasRemaining()) {
               int newCapacity = buffer.capacity() + (buffer.capacity() >> 1);
               buffer = MemoryUtil.memRealloc(buffer, newCapacity);
            }
         }

         buffer.flip();
         return buffer;
      }
   }
}
