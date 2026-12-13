package com.mr_toad.lib.api.client.utils.graphics.gl;

import com.mr_toad.lib.core.ToadLib;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL45;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

public class GLProfiler implements AutoCloseable {
   private static final int BUFFER_SIZE = 16;
   private final long[] cpuTimes = new long[16];
   private final int[] queries = new int[16];
   private long start;
   private int frame;
   private boolean running;
   private final String name;
   private final int target;
   private final Marker marker;

   public GLProfiler(String name, int target) {
      this.name = name;
      this.target = target;
      this.marker = MarkerFactory.getMarker("RenderProfiler[" + name + "]");
      GL45.glCreateQueries(target, this.queries);
   }

   public GLProfiler start() {
      if (this.running) {
         ToadLib.LOGGER.warn(this.marker, "Profiler '{}' is already started.", this.name);
         return this;
      } else {
         this.running = true;
         GL15.glBeginQuery(this.target, this.queries[this.frame]);
         this.start = System.nanoTime();
         return this;
      }
   }

   @Override
   public void close() {
      if (!this.running) {
         ToadLib.LOGGER.warn(this.marker, "Profiler '{}' not started.", this.name);
      } else {
         GL15.glEndQuery(this.target);
         this.running = false;
         this.cpuTimes[this.frame] = System.nanoTime() - this.start;
         int read = (this.frame + 1) % 16;
         if (GL15.glGetQueryObjecti(this.queries[read], 34919) != 0) {
            long value = GLU.getQueryResult(this.queries[read]);
            long cpu = this.cpuTimes[read];
            ToadLib.LOGGER
               .info(
                  this.marker,
                  "{} + {} | CPU Time: {}, GPU Statistics: {}({} in ms)",
                  new Object[]{this.name, this.targetName(), cpu * 1.0E-6, value, value * 1.0E-6}
               );
         }

         this.frame = (this.frame + 1) % 16;
      }
   }

   public void destroy() {
      GL15.glDeleteQueries(this.queries);
   }

   public int[] getQueries() {
      return this.queries;
   }

   private String targetName() {
      return switch (this.target) {
         case 35007 -> "TIME";
         case 35092 -> "SAMPLES_PASSED";
         case 35887 -> "ANY_SAMPLES_PASSED";
         case 35975 -> "PRIMITIVES_GENERATED";
         default -> "0x" + Integer.toHexString(this.target);
      };
   }
}
