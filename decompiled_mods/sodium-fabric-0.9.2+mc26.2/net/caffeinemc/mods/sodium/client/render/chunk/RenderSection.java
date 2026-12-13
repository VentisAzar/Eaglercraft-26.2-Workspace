package net.caffeinemc.mods.sodium.client.render.chunk;

import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.util.List;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.BuilderTaskOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkSortOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.MeshResultSize;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.executor.ChunkJob;
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionInfo;
import net.caffeinemc.mods.sodium.client.render.chunk.occlusion.GraphDirectionSet;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.TranslucentData;
import net.minecraft.core.SectionPos;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class RenderSection {
   private final RenderRegion region;
   private final int sectionIndex;
   private final int chunkX;
   private final int chunkY;
   private final int chunkZ;
   private long[] visibilityData = null;
   private int incomingDirectionsWide;
   private int incomingDirectionsRegular;
   private int incomingDirectionsLocal;
   private int searchToken = -1;
   private long allowedAngles;
   private int adjacentMask;
   public RenderSection adjacentDown;
   public RenderSection adjacentUp;
   public RenderSection adjacentNorth;
   public RenderSection adjacentSouth;
   public RenderSection adjacentWest;
   public RenderSection adjacentEast;
   private @Nullable TranslucentData translucentData;
   private final List<ChunkJob> runningJobs = new ReferenceArrayList(2);
   private long lastMeshResultSize = MeshResultSize.NO_DATA;
   private @Nullable ChunkBuildOutput pendingBuildOutput;
   private int frameOfBuildSubmit;
   private @Nullable ChunkSortOutput pendingDynamicSortOutput;
   private int frameOfSortSubmit;
   private int pendingUpdateType;
   private long pendingUpdateSince;
   private boolean disposed;
   private boolean consumeFade = true;
   private static final int ANGLE_BITS = 10;
   private static final int ANGLE_MASK = 1023;
   private static final long ANGLES_MIN_MASK = 1124801467909119L;
   private static final long ANGLES_MAX_MASK = 1151796703138937856L;
   private static final int LUT_DIM = 32;
   private static final int LUT_SHIFT = 5;
   private static final int[] ANGLE_LUT = new int[1024];

   public RenderSection(RenderRegion region, int chunkX, int chunkY, int chunkZ) {
      this.chunkX = chunkX;
      this.chunkY = chunkY;
      this.chunkZ = chunkZ;
      int rX = this.getChunkX() & 7;
      int rY = this.getChunkY() & 3;
      int rZ = this.getChunkZ() & 7;
      this.sectionIndex = LocalSectionIndex.pack(rX, rY, rZ);
      this.region = region;
   }

   public RenderSection getAdjacent(int direction) {
      return switch (direction) {
         case 0 -> this.adjacentDown;
         case 1 -> this.adjacentUp;
         case 2 -> this.adjacentNorth;
         case 3 -> this.adjacentSouth;
         case 4 -> this.adjacentWest;
         case 5 -> this.adjacentEast;
         default -> null;
      };
   }

   public void setAdjacentNode(int direction, RenderSection node) {
      if (node == null) {
         this.adjacentMask = this.adjacentMask & ~GraphDirectionSet.of(direction);
      } else {
         this.adjacentMask = this.adjacentMask | GraphDirectionSet.of(direction);
      }

      switch (direction) {
         case 0:
            this.adjacentDown = node;
            break;
         case 1:
            this.adjacentUp = node;
            break;
         case 2:
            this.adjacentNorth = node;
            break;
         case 3:
            this.adjacentSouth = node;
            break;
         case 4:
            this.adjacentWest = node;
            break;
         case 5:
            this.adjacentEast = node;
      }
   }

   public int getAdjacentMask() {
      return this.adjacentMask;
   }

   public TranslucentData getTranslucentData() {
      return this.translucentData;
   }

   public void setTranslucentData(TranslucentData translucentData) {
      if (translucentData == null) {
         throw new IllegalArgumentException("new translucentData cannot be null");
      }

      this.translucentData = translucentData;
   }

   public void delete() {
      for (ChunkJob job : this.runningJobs) {
         job.setCancelled();
      }

      this.runningJobs.clear();
      this.clearRenderState();
      this.disposed = true;
   }

   public int setInfo(@Nullable BuiltSectionInfo info) {
      return info != null ? this.setRenderState(info) : this.clearRenderState();
   }

   private int setRenderState(@NonNull BuiltSectionInfo info) {
      int prevFlags = this.region.getSectionFlags(this.sectionIndex);
      long[] prevVisibilityData = this.visibilityData;
      this.region.setSectionRenderState(this.sectionIndex, info);
      this.visibilityData = info.visibilityData;
      int changes = 0;
      if (prevFlags != this.region.getSectionFlags(this.sectionIndex) || prevVisibilityData != this.visibilityData) {
         changes |= 1;
      }

      if (info.culledBlockEntities != null || info.animatedSprites != null) {
         changes |= 2;
      }

      return changes;
   }

   private int clearRenderState() {
      boolean wasBuilt = this.isBuilt();
      this.region.clearSectionRenderState(this.sectionIndex);
      this.visibilityData = null;
      return wasBuilt ? 1 : 0;
   }

   public void setLastMeshResultSize(long size) {
      this.lastMeshResultSize = size;
   }

   public long getLastMeshResultSize() {
      return this.lastMeshResultSize;
   }

   public SectionPos getPosition() {
      return SectionPos.of(this.chunkX, this.chunkY, this.chunkZ);
   }

   public int getOriginX() {
      return this.chunkX << 4;
   }

   public int getOriginY() {
      return this.chunkY << 4;
   }

   public int getOriginZ() {
      return this.chunkZ << 4;
   }

   public float getSquaredDistance(float x, float y, float z) {
      float xDist = x - this.getCenterX();
      float yDist = y - this.getCenterY();
      float zDist = z - this.getCenterZ();
      return xDist * xDist + yDist * yDist + zDist * zDist;
   }

   public int getCenterX() {
      return this.getOriginX() + 8;
   }

   public int getCenterY() {
      return this.getOriginY() + 8;
   }

   public int getCenterZ() {
      return this.getOriginZ() + 8;
   }

   public int getChunkX() {
      return this.chunkX;
   }

   public int getChunkY() {
      return this.chunkY;
   }

   public int getChunkZ() {
      return this.chunkZ;
   }

   public boolean isDisposed() {
      return this.disposed;
   }

   @Override
   public String toString() {
      return String.format(
         "RenderSection at chunk (%d, %d, %d) from (%d, %d, %d) to (%d, %d, %d)",
         this.chunkX,
         this.chunkY,
         this.chunkZ,
         this.getOriginX(),
         this.getOriginY(),
         this.getOriginZ(),
         this.getOriginX() + 15,
         this.getOriginY() + 15,
         this.getOriginZ() + 15
      );
   }

   public boolean isBuilt() {
      return (this.region.getSectionFlags(this.sectionIndex) & 8) != 0;
   }

   public int getSectionIndex() {
      return this.sectionIndex;
   }

   public RenderRegion getRegion() {
      return this.region;
   }

   public boolean isInvisible() {
      return this.region.sectionIsInvisible(this.sectionIndex);
   }

   public void resetOnFirstVisit(int token) {
      this.searchToken = token;
      this.incomingDirectionsWide = 0;
      this.incomingDirectionsRegular = 0;
      this.incomingDirectionsLocal = 0;
   }

   public int getSearchToken() {
      return this.searchToken;
   }

   public int getIncomingDirectionsWide() {
      return this.incomingDirectionsWide;
   }

   public int getIncomingDirectionsRegular() {
      return this.incomingDirectionsRegular;
   }

   public int getIncomingDirectionsLocal() {
      return this.incomingDirectionsLocal == -1 ? 0 : this.incomingDirectionsLocal;
   }

   public void addIncomingDirectionsWide(int directions) {
      this.incomingDirectionsWide |= directions;
   }

   public void addIncomingDirectionsRegular(int directions) {
      this.incomingDirectionsRegular |= directions;
   }

   public void addIncomingDirectionsLocal(int directions) {
      if (this.incomingDirectionsLocal != -1) {
         this.incomingDirectionsLocal |= directions;
      }
   }

   public void blockLocalIncoming() {
      this.incomingDirectionsLocal = -1;
   }

   private static int generateAngles(int rise, int run) {
      double minAngle = Math.atan2(rise - 1, run + 1);
      double maxAngle = Math.atan2(rise + 1, run - 1);
      int minQuant = (int)(Math.max(0.0, minAngle) * 651.2620271320358);
      int maxQuant = (int)(Math.min(Math.PI / 2, maxAngle) * 651.2620271320358);
      return minQuant & 1023 | (maxQuant & 1023) << 10;
   }

   public void setOriginAngles() {
      this.allowedAngles = 1151796703138937856L;
   }

   public boolean intersectSlopes(SectionPos origin, RenderSection other, int token) {
      int dx = Math.abs(origin.getX() - this.getChunkX());
      int dy = Math.abs(origin.getY() - this.getChunkY());

      int dz;
      for (dz = Math.abs(origin.getZ() - this.getChunkZ()); (dx | dy | dz) >= 32; dz >>= 1) {
         dx >>= 1;
         dy >>= 1;
      }

      long baseAngles = ANGLE_LUT[dx + (dy << 5)] | (long)ANGLE_LUT[dz + (dx << 5)] << 20 | (long)ANGLE_LUT[dy + (dz << 5)] << 40;
      long pathAngles = parallel_unsigned_max_min(other.allowedAngles, baseAngles);
      long borrows = parallel_unsigned_lt_msbs((pathAngles & 1151796703138937856L) >> 10, pathAngles & 1124801467909119L);
      if (borrows != 0L) {
         return false;
      }

      if (this.searchToken == token) {
         pathAngles = parallel_unsigned_min_max(pathAngles, this.allowedAngles);
      }

      this.allowedAngles = pathAngles;
      return true;
   }

   private static long parallel_unsigned_lt_msbs(long a, long b) {
      long LANE_MSB = 512L;
      long LANE_MSB_MASK = 577024252550054400L;
      long LANE_NON_MSB_MASK = 575897252056792575L;
      long vhaddu_result = (~a & b) + ((~a ^ b) >>> 1 & 575897252056792575L);
      return vhaddu_result & 577024252550054400L;
   }

   private static long parallel_unsigned_borrow_mask(long a, long b) {
      long msbs = parallel_unsigned_lt_msbs(a, b);
      return msbs + msbs - (msbs >>> 9);
   }

   private static long parallel_unsigned_min_max(long a, long b) {
      long mask = parallel_unsigned_borrow_mask(a, b);
      mask ^= 1151796703138937856L;
      return a & mask | b & ~mask;
   }

   private static long parallel_unsigned_max_min(long a, long b) {
      long mask = parallel_unsigned_borrow_mask(a, b);
      mask ^= 1124801467909119L;
      return a & mask | b & ~mask;
   }

   public long[] getVisibilityData() {
      return this.visibilityData;
   }

   public void clearRunningJob(ChunkJob job) {
      this.runningJobs.remove(job);
   }

   public void addRunningJob(ChunkJob job) {
      this.runningJobs.add(job);
   }

   public int getPendingUpdate() {
      return this.pendingUpdateType;
   }

   public long getPendingUpdateSince() {
      return this.pendingUpdateSince;
   }

   public void setPendingUpdate(int type, long now) {
      this.pendingUpdateType = type;
      this.pendingUpdateSince = now;
   }

   public void clearPendingUpdate() {
      this.pendingUpdateType = 0;
   }

   public void prepareTrigger(boolean isDirectTrigger) {
      if (this.translucentData != null) {
         this.translucentData.prepareTrigger(isDirectTrigger);
      }
   }

   public boolean addBuildOutput(BuilderTaskOutput output) {
      boolean hasNoPendingOutputs = this.pendingBuildOutput == null && this.pendingDynamicSortOutput == null;
      if (output instanceof ChunkBuildOutput buildOutput) {
         this.addMeshBuildOutput(buildOutput);
      } else {
         if (!(output instanceof ChunkSortOutput sortOutput)) {
            throw new IllegalArgumentException("Unexpected output type: " + output.getClass());
         }

         this.addDynamicSortOutput(sortOutput);
      }

      return hasNoPendingOutputs && (this.pendingBuildOutput != null || this.pendingDynamicSortOutput != null);
   }

   private void addMeshBuildOutput(ChunkBuildOutput output) {
      if (this.pendingBuildOutput == null && output.submitTime > this.frameOfBuildSubmit
         || this.pendingBuildOutput != null && output.submitTime > this.pendingBuildOutput.submitTime) {
         this.pendingBuildOutput = output;
         if (output.containsNewIndexData()) {
            this.pendingDynamicSortOutput = output;
         }
      }
   }

   private void addDynamicSortOutput(ChunkSortOutput output) {
      if (this.pendingDynamicSortOutput == null && output.submitTime > this.frameOfSortSubmit
         || this.pendingDynamicSortOutput != null && output.submitTime > this.pendingDynamicSortOutput.submitTime) {
         this.pendingDynamicSortOutput = output;
      }
   }

   public @Nullable ChunkBuildOutput retrievePendingBuildOutput() {
      ChunkBuildOutput output = null;
      if (this.pendingBuildOutput != null) {
         this.frameOfBuildSubmit = this.pendingBuildOutput.submitTime;
         output = this.pendingBuildOutput;
      }

      this.pendingBuildOutput = null;
      return output;
   }

   public @Nullable ChunkSortOutput retrievePendingDynamicSortOutput(ChunkBuildOutput buildOutput) {
      ChunkSortOutput output = null;
      if (this.pendingDynamicSortOutput != null) {
         this.frameOfSortSubmit = this.pendingDynamicSortOutput.submitTime;
         if (this.pendingDynamicSortOutput != buildOutput) {
            output = this.pendingDynamicSortOutput;
         }
      }

      this.pendingDynamicSortOutput = null;
      return output;
   }

   public boolean consumeFade() {
      boolean consume = this.consumeFade;
      this.consumeFade = false;
      return consume;
   }

   static {
      for (int run = 0; run < 32; run++) {
         for (int rise = 0; rise < 32; rise++) {
            ANGLE_LUT[rise + run * 32] = generateAngles(rise, run);
         }
      }
   }
}
