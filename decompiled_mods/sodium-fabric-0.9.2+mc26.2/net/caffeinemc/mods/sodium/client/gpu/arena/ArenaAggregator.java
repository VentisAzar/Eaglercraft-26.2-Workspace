package net.caffeinemc.mods.sodium.client.gpu.arena;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.caffeinemc.mods.sodium.client.gpu.arena.staging.StagingBuffer;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkMeshFormats;
import net.caffeinemc.mods.sodium.client.util.MathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class ArenaAggregator {
   public static final float MAX_BUFFER_REUSE_SIZE_FACTOR = 1.4F;
   private static final float DEFRAG_COPIES_PER_FRAME = 32.0F / (float)MathUtil.fromMib(1024L);
   private static final float DEFRAG_BYTES_PER_FRAME = (float)MathUtil.fromMib(32L) / (float)MathUtil.fromMib(1024L);
   private static final float MIN_FREE_FRACTION_AFTER_DEALLOC = 0.07F;
   private static final float FREE_FRACTION_AFTER_DEALLOC_ABORT_LIMIT = 0.04F;
   private static final long RATE_MEASURE_INTERVAL_NANOS = 500000000L;
   private static final float PAUSE_DEALLOCATION_ABOVE_FRACTION = 2.0E-11F;
   private static final float RESIZE_TO_COMPACT_TOTAL_FREE_FRACTION = 0.05F;
   private static final float COMPACTION_MARGIN = 0.1F;
   private static final long MAX_DYNAMIC_BUFFER_SIZE = MathUtil.fromMib(1536L);
   private static final float HUGE_BUFFER_SIZE_FACTOR = 1.1F;
   private static final int DISALLOW_NEW_ALLOCATION = 0;
   private static final int ALLOW_NEW_ALLOCATION = 1;
   private static final int REQUIRE_NEW_ALLOCATION = 2;
   final StagingBuffer stagingBuffer;
   private final GpuBuffer[] freeBuffers = new GpuBuffer[8];
   private int freeBufferCount = 0;
   private ArenaAggregator.DefragBudget lastDefragBudget;
   private final ArenaAggregator.DataType index = new ArenaAggregator.DataType("Index", 4) {
      @Override
      long calculateArenaSize(int newArenaCount, long requiredSize) {
         long factorSize = switch (newArenaCount) {
            case 1 -> MathUtil.fromMib(16L);
            case 2 -> MathUtil.fromMib(32L);
            default -> MathUtil.fromMib(64L);
         };
         long capacitySize = requiredSize * 3L;
         capacitySize = limitLargeBufferSize(requiredSize, capacitySize);
         return Math.max(capacitySize, factorSize);
      }
   };
   private final ArenaAggregator.DataType geometry = new ArenaAggregator.DataType("Geometry", ChunkMeshFormats.COMPACT.getVertexFormat().getVertexSize()) {
      @Override
      long calculateArenaSize(int newArenaCount, long requiredSize) {
         long factorSize = switch (newArenaCount) {
            case 1 -> MathUtil.fromMib(32L);
            case 2 -> MathUtil.fromMib(128L);
            default -> MathUtil.fromMib(256L);
         };
         long capacitySize;
         if (requiredSize >= MathUtil.fromMib(256L)) {
            capacitySize = requiredSize * 2L;
         } else if (requiredSize >= MathUtil.fromMib(32L) && newArenaCount >= 3) {
            capacitySize = requiredSize * 4L;
         } else {
            capacitySize = requiredSize * 7L;
         }

         capacitySize = limitLargeBufferSize(requiredSize, capacitySize);
         return Math.max(capacitySize, factorSize);
      }
   };
   private final List<ArenaAggregator.DataType> dataTypes = List.of(this.index, this.geometry);
   private long lastRateMeasureTime = 0L;
   private int arenaDefragOffset = 0;
   private int totalCopyCount = 0;
   private long totalCopyBytes = 0L;
   private int allocationCount = 0;
   private long allocationBytes = 0L;

   public ArenaAggregator(StagingBuffer stagingBuffer) {
      this.stagingBuffer = stagingBuffer;
   }

   public RegionAllocatorHandle getGeometryBufferAllocator(RenderRegion region, int stride, RegionAllocatorHandle.AllocationChangeConsumer onChange) {
      return this.createAllocator(region, stride, onChange);
   }

   public RegionAllocatorHandle getIndexBufferAllocator(RenderRegion region, int stride, RegionAllocatorHandle.AllocationChangeConsumer onChange) {
      return this.createAllocator(region, stride, onChange);
   }

   private RegionAllocatorHandle createAllocator(RenderRegion region, int stride, RegionAllocatorHandle.AllocationChangeConsumer onChange) {
      BufferArena backingArena = this.getArenaFittingFor(0L, stride, true);
      return new RegionAllocatorHandle(region, onChange, backingArena);
   }

   private ArenaAggregator.DataType getDataTypeForStride(int stride) {
      if (stride == this.index.stride) {
         return this.index;
      } else if (stride == this.geometry.stride) {
         return this.geometry;
      } else {
         throw new IllegalArgumentException("Unsupported stride: " + stride);
      }
   }

   BufferArena getArenaFittingFor(long requiredCapacity, int stride, boolean allowNewAllocation) {
      return this.getDataTypeForStride(stride).ensureSharedArena(requiredCapacity, allowNewAllocation ? 1 : 0);
   }

   BufferArena createDedicatedArena(long requiredCapacity, int stride) {
      GpuBuffer buffer = this.getBufferOfSizeAtLeast(requiredCapacity * stride);
      long actualCapacity = buffer.size() / stride;
      return new SingleOwnerBufferArena(this, buffer, actualCapacity, stride);
   }

   GpuBuffer getBufferOfSizeAtLeast(long bytes) {
      GpuBuffer buffer = null;
      if (this.freeBufferCount > 0) {
         long maxAcceptableSize = (long)((float)bytes * 1.4F);
         int candidateIndex = -1;

         for (int i = 0; i < this.freeBuffers.length; i++) {
            GpuBuffer freeBuffer = this.freeBuffers[i];
            if (freeBuffer != null) {
               long testSize = freeBuffer.size();
               if (testSize >= bytes && testSize <= maxAcceptableSize && (buffer == null || testSize < buffer.size())) {
                  candidateIndex = i;
                  buffer = freeBuffer;
               }
            }
         }

         if (buffer != null) {
            this.freeBuffers[candidateIndex] = null;
            this.freeBufferCount--;
         }
      }

      if (buffer == null) {
         buffer = RenderSystem.getDevice().createBuffer(() -> "Arena buffer", 120, bytes);
         this.allocationCount++;
         this.allocationBytes += bytes;
      }

      return buffer;
   }

   void releaseBufferForReuse(GpuBuffer buffer) {
      if (this.freeBufferCount < this.freeBuffers.length) {
         for (int i = 0; i < this.freeBuffers.length; i++) {
            if (this.freeBuffers[i] == null) {
               this.freeBuffers[i] = buffer;
               this.freeBufferCount++;
               return;
            }
         }
      }

      int evictIndex = (int)(Math.random() * this.freeBuffers.length);
      if (this.freeBuffers[evictIndex] != null) {
         this.freeBuffers[evictIndex].close();
      }

      this.freeBuffers[evictIndex] = buffer;
   }

   public void delete() {
      for (int i = 0; i < this.freeBuffers.length; i++) {
         GpuBuffer buffer = this.freeBuffers[i];
         if (buffer != null) {
            buffer.close();
            this.freeBuffers[i] = null;
         }
      }

      this.freeBufferCount = 0;

      for (ArenaAggregator.DataType dataType : this.dataTypes) {
         for (SharedBufferArena arenaEntry : dataType.arenas) {
            arenaEntry.deleteShared();
         }

         dataType.arenas.clear();
      }
   }

   public void update() {
      long currentTime = System.nanoTime();
      long timeSinceLastMeasure = currentTime - this.lastRateMeasureTime;
      if (timeSinceLastMeasure >= 500000000L) {
         this.lastRateMeasureTime = currentTime;
      }

      long budgetAllocatedBytes = 0L;

      for (ArenaAggregator.DataType dataType : this.dataTypes) {
         budgetAllocatedBytes += dataType.getDeviceAllocatedMemory();
      }

      budgetAllocatedBytes = Math.max(budgetAllocatedBytes, MathUtil.fromMib(1024L));
      ArenaAggregator.DefragBudget budget = new ArenaAggregator.DefragBudget(
         (int)(DEFRAG_COPIES_PER_FRAME * (float)budgetAllocatedBytes), (long)(DEFRAG_BYTES_PER_FRAME * (float)budgetAllocatedBytes)
      );
      this.lastDefragBudget = budget;
      int typeOffset = (int)Math.floor(Math.random() * this.dataTypes.size());

      for (int i = 0; i < this.dataTypes.size(); i++) {
         int dataTypeIndex = (typeOffset + i) % this.dataTypes.size();
         ArenaAggregator.DataType dataType = this.dataTypes.get(dataTypeIndex);
         dataType.update(budget, timeSinceLastMeasure);
      }

      this.totalCopyCount = this.totalCopyCount + budget.getUsedCopyCount();
      this.totalCopyBytes = this.totalCopyBytes + budget.getUsedCopyBytes();
      this.arenaDefragOffset++;
   }

   public long getGeometryDeviceUsedMemory() {
      return this.geometry.getDeviceUsedMemory();
   }

   public long getIndexDeviceUsedMemory() {
      return this.index.getDeviceUsedMemory();
   }

   public long getGeometryDeviceAllocatedMemory() {
      return this.geometry.getDeviceAllocatedMemory();
   }

   public long getIndexDeviceAllocatedMemory() {
      return this.index.getDeviceAllocatedMemory();
   }

   public long getMiscAllocatedMemory() {
      long allocated = 0L;

      for (GpuBuffer buffer : this.freeBuffers) {
         if (buffer != null) {
            allocated += buffer.size();
         }
      }

      return allocated;
   }

   public int getBufferCount() {
      int count = this.freeBufferCount;

      for (ArenaAggregator.DataType dataType : this.dataTypes) {
         count += dataType.arenas.size();
      }

      return count;
   }

   public void renderBufferDebug(GuiGraphicsExtractor graphics) {
      int leftPadding = 10;
      int topPadding = 20;
      int bottomPadding = 50;
      int verticalPadding = 10;
      int arenaPadding = 5;
      int targetWidth = graphics.guiWidth() / 2;
      int targetHeight = graphics.guiHeight();
      int totalMapHeight = targetHeight - verticalPadding - topPadding - bottomPadding * this.dataTypes.size();
      int countOffset = 2;
      int mapCount = this.dataTypes.stream().mapToInt(dt -> dt.arenas.size() + countOffset).sum();
      if (mapCount != 0) {
         int y = topPadding;

         for (ArenaAggregator.DataType dataType : this.dataTypes) {
            String str = String.format(
               "%s Shared Arenas: %d (Used: %d MiB / Allocated: %d MiB) %s",
               dataType.name,
               dataType.arenas.size(),
               MathUtil.toMib(dataType.getDeviceUsedMemory()),
               MathUtil.toMib(dataType.getDeviceAllocatedMemory()),
               dataType.pauseDeallocation ? "deallocation paused" : ""
            );
            graphics.text(Minecraft.getInstance().font, str, leftPadding, y, -3342866);
            y += verticalPadding;
            int x = leftPadding;
            int arenaCount = dataType.arenas.size();
            if (arenaCount != 0) {
               int rows = Math.max(1, (int)Math.floor(Math.sqrt(arenaCount / 2.0)));
               int cols = (int)Math.ceil((float)arenaCount / rows);
               int mapWidth = (targetWidth - leftPadding * 2 - arenaPadding * (cols - 1)) / cols;
               int typeHeight = totalMapHeight * (arenaCount + countOffset) / mapCount;
               int mapHeight = (typeHeight - arenaPadding * (rows - 1)) / rows;

               for (SharedBufferArena arenaEntry : dataType.arenas) {
                  arenaEntry.renderDebugMap(graphics, x, y, mapWidth, mapHeight);
                  x += mapWidth + arenaPadding;
                  if (x + mapWidth > leftPadding + targetWidth) {
                     x = leftPadding;
                     y += mapHeight + arenaPadding;
                  }
               }
            }
         }

         graphics.text(
            Minecraft.getInstance().font,
            String.format("Defragmentation copies: %d (%d MiB)", this.totalCopyCount, MathUtil.toMib(this.totalCopyBytes)),
            leftPadding,
            30,
            -3342866
         );
         if (this.lastDefragBudget != null) {
            graphics.text(
               Minecraft.getInstance().font,
               String.format(
                  "Defragmentation budget per frame: %d copies / %d MiB",
                  this.lastDefragBudget.getStartCopyCount(),
                  MathUtil.toMib(this.lastDefragBudget.getStartCopyBytes())
               ),
               leftPadding,
               40,
               -3342866
            );
            graphics.text(
               Minecraft.getInstance().font,
               String.format(
                  "Defragmentation used this frame: %d copies / %d MiB",
                  this.lastDefragBudget.getUsedCopyCount(),
                  MathUtil.toMib(this.lastDefragBudget.getUsedCopyBytes())
               ),
               leftPadding,
               50,
               -3342866
            );
         }

         graphics.text(
            Minecraft.getInstance().font,
            String.format("Buffer allocations: %d (%d MiB)", this.allocationCount, MathUtil.toMib(this.allocationBytes)),
            leftPadding,
            60,
            -3342866
         );
      }
   }

   private abstract class DataType {
      final String name;
      final int stride;
      final ArrayList<SharedBufferArena> arenas;
      long totalUsedLastCheckpoint;
      boolean pauseDeallocation = true;

      DataType(String name, int stride) {
         this.name = name;
         this.stride = stride;
         this.arenas = new ArrayList<>();
      }

      abstract long calculateArenaSize(int var1, long var2);

      protected static long limitLargeBufferSize(long requiredSize, long capacitySize) {
         if (capacitySize >= ArenaAggregator.MAX_DYNAMIC_BUFFER_SIZE) {
            long limitedSize = (long)((float)requiredSize * 1.1F);
            capacitySize = Math.max(limitedSize, ArenaAggregator.MAX_DYNAMIC_BUFFER_SIZE);
         }

         return capacitySize;
      }

      SharedBufferArena createSharedArena(long requiredSize) {
         GpuBuffer buffer = ArenaAggregator.this.getBufferOfSizeAtLeast(requiredSize);
         long actualCapacity = buffer.size() / this.stride;
         return new SharedBufferArena(ArenaAggregator.this, buffer, actualCapacity, this.stride);
      }

      SharedBufferArena ensureSharedArena(long requiredCapacity, int newAllocationMode) {
         SharedBufferArena bestArena = null;
         if (newAllocationMode != 2) {
            long biggestFreeSegmentSize = requiredCapacity;

            for (SharedBufferArena arena : this.arenas) {
               long arenaBiggestFreeSegmentSize = arena.getBiggestFreeSegmentSize();
               if (!arena.isEmptying() && arenaBiggestFreeSegmentSize >= biggestFreeSegmentSize) {
                  bestArena = arena;
                  biggestFreeSegmentSize = arenaBiggestFreeSegmentSize;
               }
            }
         }

         if (bestArena == null && newAllocationMode != 0) {
            long allocationSize = this.calculateArenaSize(this.arenas.size() + 1, requiredCapacity * this.stride);
            if (allocationSize <= 0L) {
               throw new IllegalStateException("Cannot allocate arena of with " + requiredCapacity + " bytes");
            }

            bestArena = this.createSharedArena(allocationSize);
            this.arenas.add(bestArena);
         }

         return bestArena;
      }

      long getDeviceUsedMemory() {
         long used = 0L;

         for (SharedBufferArena arenaEntry : this.arenas) {
            used += arenaEntry.getDeviceUsedMemory();
         }

         return used;
      }

      long getDeviceAllocatedMemory() {
         long allocated = 0L;

         for (SharedBufferArena arenaEntry : this.arenas) {
            allocated += arenaEntry.getDeviceAllocatedMemory();
         }

         return allocated;
      }

      void update(ArenaAggregator.DefragBudget budget, long nanosSinceMeasure) {
         budget.setupElementCopy(this.stride);
         long totalUsed = 0L;
         long totalCapacity = 0L;
         long totalUnfragmentedFree = 0L;
         SharedBufferArena emptyingArena = null;
         boolean canDeleteArena = this.arenas.size() > 1;
         Iterator<SharedBufferArena> it = this.arenas.iterator();

         while (it.hasNext()) {
            SharedBufferArena arena = it.next();
            if (arena.isEmpty() && canDeleteArena && !arena.isCompactionTarget()) {
               arena.deleteShared();
               it.remove();
            } else {
               totalUsed += arena.getUsed();
               totalCapacity += arena.getCapacity();
               totalUnfragmentedFree += arena.getBiggestFreeSegmentSize();
               if (arena.isEmptying()) {
                  emptyingArena = arena;
               }
            }
         }

         if (nanosSinceMeasure >= 500000000L) {
            long allocationRate = totalUsed - this.totalUsedLastCheckpoint;
            float allocationFractionPerSecond = (float)allocationRate / (float)totalCapacity / (float)nanosSinceMeasure;
            this.pauseDeallocation = allocationFractionPerSecond > 2.0E-11F;
            this.totalUsedLastCheckpoint = totalUsed;
         }

         if (emptyingArena != null) {
            if (emptyingArena.getGlobalFreeFractionAfterEmptying(totalCapacity, totalUnfragmentedFree) < 0.04F || !canDeleteArena || this.pauseDeallocation) {
               emptyingArena.setEmptying(false);
               emptyingArena = null;
            } else if (emptyingArena.continueEmptying(budget)) {
               emptyingArena.deleteShared();
               this.arenas.remove(emptyingArena);
               emptyingArena = null;
            }
         }

         if (emptyingArena == null || !budget.isElementBudgetEmpty()) {
            SharedBufferArena leastUsedArena = null;
            SharedBufferArena smallestArena = null;
            SharedBufferArena compactionCandidate = null;

            for (int i = 0; i < this.arenas.size(); i++) {
               int arenaIndex = (ArenaAggregator.this.arenaDefragOffset + i) % this.arenas.size();
               SharedBufferArena arena = this.arenas.get(arenaIndex);
               if (!arena.isEmptying()) {
                  if (leastUsedArena == null || arena.getUsed() < leastUsedArena.getUsed()) {
                     leastUsedArena = arena;
                  }

                  if (smallestArena == null || arena.getCapacity() < smallestArena.getCapacity()) {
                     smallestArena = arena;
                  }

                  if ((compactionCandidate == null || arena.getFree() > compactionCandidate.getFree()) && arena.isNotCompacting()) {
                     compactionCandidate = arena;
                  }

                  if (!budget.isElementBudgetEmpty()) {
                     arena.defragmentIncremental(budget);
                  }
               }
            }

            if (emptyingArena == null
               && leastUsedArena != null
               && canDeleteArena
               && !this.pauseDeallocation
               && leastUsedArena.isNotCompacting()
               && leastUsedArena.getGlobalFreeFractionAfterEmptying(totalCapacity, totalUnfragmentedFree) >= 0.07F) {
               leastUsedArena.setEmptying(true);
               emptyingArena = leastUsedArena;
            }

            if (emptyingArena == null
               && canDeleteArena
               && smallestArena != null
               && smallestArena.isNotCompacting()
               && smallestArena.getGlobalFreeFractionAfterEmptying(totalCapacity, totalUnfragmentedFree) >= 0.07F) {
               smallestArena.setEmptying(true);
            }
         }
      }
   }

   public static class DefragBudget {
      private final int startCopyCount;
      private final long startCopyBytes;
      private int copyCount;
      private long copyBytes;
      private long copyElements;

      public DefragBudget(int copyCount, long copyBytes) {
         this.startCopyCount = copyCount;
         this.startCopyBytes = copyBytes;
         this.copyCount = copyCount;
         this.copyBytes = copyBytes;
      }

      public void setupElementCopy(int elementSize) {
         this.copyElements = this.copyBytes / elementSize;
      }

      public void consumeElementCopy(long elementsCopied, long bytesCopied) {
         this.copyCount--;
         this.copyBytes -= bytesCopied;
         this.copyElements -= elementsCopied;
      }

      public boolean isElementBudgetEmpty() {
         return this.copyCount <= 0 || this.copyBytes <= 0L || this.copyElements <= 0L;
      }

      public boolean elementCopyExceedsBudget(long elements) {
         return elements > this.copyElements;
      }

      public int getUsedCopyCount() {
         return this.startCopyCount - this.copyCount;
      }

      public long getUsedCopyBytes() {
         return this.startCopyBytes - this.copyBytes;
      }

      public int getStartCopyCount() {
         return this.startCopyCount;
      }

      public long getStartCopyBytes() {
         return this.startCopyBytes;
      }
   }
}
