package com.mr_toad.lib.api.client.utils.graphics.gl;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mr_toad.lib.api.client.utils.graphics.GraphicsException;
import com.mr_toad.lib.core.ToadLib;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.Objects;
import java.util.function.IntSupplier;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

public class GLU {
   public static final int STORAGE_FLAGS = 66;
   public static final int FLUSH_MAP_FLAGS = 82;
   private static final Long2ObjectMap<GLProfiler> PROFILERS = new Long2ObjectOpenHashMap();

   public static GLProfiler getProfiler(String s, int target) {
      long key = Objects.hash(s, target);
      GLProfiler profiler = (GLProfiler)PROFILERS.get(key);
      if (profiler != null) {
         return profiler;
      }

      GLProfiler p = new GLProfiler(s, target);
      PROFILERS.put(key, p);
      return p;
   }

   public static void destroyProfilers() {
      if (!PROFILERS.isEmpty()) {
         int totalCount = 0;
         ObjectIterator arena = PROFILERS.values().iterator();

         while (arena.hasNext()) {
            GLProfiler a = (GLProfiler)arena.next();
            totalCount += a.getQueries().length;
         }

         if (totalCount != 0) {
            try (Arena arenax = Arena.ofConfined()) {
               MemorySegment segment = arenax.allocate(totalCount * 4L, ValueLayout.JAVA_INT.byteAlignment());
               long offset = 0L;
               ObjectIterator var5 = PROFILERS.values().iterator();

               while (var5.hasNext()) {
                  GLProfiler value = (GLProfiler)var5.next();
                  int[] arr = value.getQueries();
                  long byteSize = arr.length * 4L;
                  segment.asSlice(offset, byteSize).copyFrom(MemorySegment.ofArray(arr));
                  offset += byteSize;
               }

               GL15.nglDeleteQueries(totalCount, segment.address());
            }
         }
      }
   }

   public static void unbindBuffer(int target) {
      GlStateManager._glBindBuffer(target, 0);
   }

   public static boolean checkErrors(boolean shutdown) {
      int error = GlStateManager._getError();
      if (error != 0) {
         ToadLib.LOGGER.error("OpenGL got error: {}", error);
         if (shutdown) {
            ToadLib.LOGGER.warn("Exiting...");
            throw new GraphicsException("'" + error + "'", GraphicsException.In.GL);
         } else {
            ToadLib.LOGGER.warn("This error may cause crash or optimization problems!");
            return false;
         }
      } else {
         return true;
      }
   }

   public static void deleteBuffers(IntArrayList list) {
      GL15.glDeleteBuffers(list.elements());
   }

   @Deprecated(since = "1.5.0")
   public static void delBuffers(IntSupplier... buffers) {
      for (IntSupplier buffer : buffers) {
         GlStateManager._glDeleteBuffers(buffer.getAsInt());
      }
   }

   public static long getQueryResult(int id) {
      return GL33.glGetQueryObjectui64(id, 34918);
   }
}
