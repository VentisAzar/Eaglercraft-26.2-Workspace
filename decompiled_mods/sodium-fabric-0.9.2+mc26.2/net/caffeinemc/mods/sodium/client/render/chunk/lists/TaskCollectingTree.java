package net.caffeinemc.mods.sodium.client.render.chunk.lists;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkUpdateTypes;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.occlusion.CullType;
import net.caffeinemc.mods.sodium.client.render.chunk.occlusion.SectionTree;
import net.caffeinemc.mods.sodium.client.render.viewport.Viewport;
import net.caffeinemc.mods.sodium.client.util.MathUtil;
import net.minecraft.world.level.Level;

public class TaskCollectingTree extends SectionTree {
   public static final int SECTION_Y_MIN = -128;
   static final float PENDING_TIME_FACTOR = -2.0E-10F;
   static final float WITHIN_FRUSTUM_BIAS = -3.0F;
   static final float PROXIMITY_FACTOR = 3.0F;
   static final float CLOSE_DISTANCE = 50.0F;
   static final float CLOSE_PROXIMITY_FACTOR = 0.6F;
   static final float INV_MAX_DISTANCE_CLOSE = 0.012F;
   private final LongArrayList pendingTasks = new LongArrayList();
   private final float invMaxDistance;
   private final long creationTime = System.nanoTime();

   public TaskCollectingTree(Viewport viewport, float buildDistance, int frame, CullType cullType, Level level) {
      super(viewport, buildDistance, frame, cullType, level);
      this.invMaxDistance = 3.0F / buildDistance;
   }

   @Override
   public void visit(RenderSection section, boolean inFrustum) {
      super.visit(section, inFrustum);
      int type = section.getPendingUpdate();
      if (type != 0) {
         this.addPendingSection(section, type, inFrustum);
      }
   }

   protected void addPendingSection(RenderSection section, int type, boolean inFrustum) {
      float priority = this.getSectionPriority(section, type, inFrustum);
      int localX = section.getChunkX() - this.baseOffsetX;
      int localY = section.getChunkY() - -128;
      int localZ = section.getChunkZ() - this.baseOffsetZ;
      long taskCoordinate = (long)(localX & 1023) << 20 | (long)(localY & 1023) << 10 | localZ & 1023;
      this.pendingTasks.add((long)MathUtil.floatToComparableInt(priority) << 32 | taskCoordinate);
   }

   private float getSectionPriority(RenderSection section, int type, boolean inFrustum) {
      float priority = ChunkUpdateTypes.getPriorityValue(type);
      int deltaX = Math.abs(section.getCenterX() - this.cameraX);
      int deltaY = Math.abs(section.getCenterY() - this.cameraY);
      int deltaZ = Math.abs(section.getCenterZ() - this.cameraZ);
      float distance = (float)Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
      priority += distance * this.invMaxDistance;
      priority += Math.max(distance, 50.0F) * 0.012F;
      long taskPendingTimeNanos = this.creationTime - section.getPendingUpdateSince();
      priority += (float)taskPendingTimeNanos * -2.0E-10F;
      if (inFrustum) {
         priority += -3.0F;
      }

      return priority;
   }

   public DeferredTaskList getPendingTaskLists() {
      return DeferredTaskList.createHeapCopyOf(this.pendingTasks, this.baseOffsetX, this.baseOffsetZ);
   }
}
