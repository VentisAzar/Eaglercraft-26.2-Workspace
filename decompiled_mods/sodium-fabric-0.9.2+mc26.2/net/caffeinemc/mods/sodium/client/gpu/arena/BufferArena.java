package net.caffeinemc.mods.sodium.client.gpu.arena;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Stream;
import net.caffeinemc.mods.sodium.api.util.ColorARGB;
import net.caffeinemc.mods.sodium.client.gpu.arena.staging.StagingBuffer;
import net.caffeinemc.mods.sodium.client.util.MathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public abstract class BufferArena implements AllocatorBase {
   public static boolean CHECK_ASSERTIONS = false;
   public static boolean CHECK_SEGMENT_ASSERTIONS = true;
   public static final int MIN_SEGMENTS_FOR_AVG = 16;
   public static final float FEW_SEGMENTS_GROWTH_FACTOR = 1.5F;
   public static final float EXPECTED_SIZE_TARGET_FACTOR = 1.5F;
   final ArenaAggregator parent;
   final StagingBuffer stagingBuffer;
   GpuBuffer arenaBuffer;
   BufferSegment head;
   long capacity;
   long used;
   int usedSegments;
   final int stride;
   private final Identifier textureId = Identifier.parse("sodium:buffer_debug_" + System.identityHashCode(this));
   public final DynamicTexture texture = new DynamicTexture(this.textureId::toString, 200, 200, true);

   protected BufferArena(ArenaAggregator parent, GpuBuffer initialBuffer, long capacity, int stride) {
      this.texture.getPixels().setPixelABGR(0, 0, -1);
      this.texture.upload();
      Minecraft.getInstance().getTextureManager().register(this.textureId, this.texture);
      this.parent = parent;
      this.stagingBuffer = parent.stagingBuffer;
      this.arenaBuffer = initialBuffer;
      this.capacity = capacity;
      this.stride = stride;
      this.head = BufferSegment.createFreeSegment(this, 0L, capacity);
   }

   protected abstract void handleResizeUploads(RegionAllocatorHandle var1, List<PendingUpload> var2, long var3);

   protected abstract int receiveSegmentsFrom(List<BufferSegment> var1, GpuBuffer var2, RegionAllocatorHandle var3);

   List<PendingBufferCopyCommand> buildTransferList(List<BufferSegment> usedSegments, long base) {
      List<PendingBufferCopyCommand> pendingCopies = new ArrayList<>();
      PendingBufferCopyCommand currentCopyCommand = null;
      long writeOffset = base;

      for (int i = 0; i < usedSegments.size(); i++) {
         BufferSegment segment = usedSegments.get(i);
         if (currentCopyCommand != null && currentCopyCommand.getReadOffset() + currentCopyCommand.getLength() == segment.getOffset()) {
            currentCopyCommand.setLength(currentCopyCommand.getLength() + segment.getLength());
         } else {
            if (currentCopyCommand != null) {
               pendingCopies.add(currentCopyCommand);
            }

            currentCopyCommand = new PendingBufferCopyCommand(segment.getOffset(), writeOffset, segment.getLength());
         }

         segment.setOffset(writeOffset);
         if (i + 1 < usedSegments.size()) {
            segment.setNext(usedSegments.get(i + 1));
         } else {
            segment.setNext(null);
         }

         if (i - 1 < 0) {
            segment.setPrev(null);
         } else {
            segment.setPrev(usedSegments.get(i - 1));
         }

         writeOffset += segment.getLength();
      }

      if (currentCopyCommand != null) {
         pendingCopies.add(currentCopyCommand);
      }

      return pendingCopies;
   }

   void executeCopyCommands(Collection<PendingBufferCopyCommand> list, GpuBuffer srcBufferObj, GpuBuffer dstBufferObj) {
      for (PendingBufferCopyCommand cmd : list) {
         RenderSystem.getDevice()
            .createCommandEncoder()
            .copyToBuffer(
               srcBufferObj.slice(cmd.getReadOffset() * this.stride, cmd.getLength() * this.stride),
               dstBufferObj.slice(cmd.getWriteOffset() * this.stride, cmd.getLength() * this.stride)
            );
      }
   }

   @Override
   public long getDeviceUsedMemory() {
      return this.used * this.stride;
   }

   @Override
   public long getDeviceAllocatedMemory() {
      return this.capacity * this.stride;
   }

   void updateUsed(long deltaUsed, RegionAllocatorHandle owner) {
      this.used += deltaUsed;
      this.usedSegments = this.usedSegments + Long.signum(deltaUsed);
   }

   public void registerOwner(RegionAllocatorHandle regionAllocatorHandle) {
   }

   BufferSegment alloc(long size, RegionAllocatorHandle owner, int ownerIndex) {
      this.checkAssertions();
      BufferSegment free = this.takeFree(size);
      if (free == null) {
         return null;
      }

      BufferSegment result;
      if (free.getLength() == size) {
         free.setOwner(owner, ownerIndex);
         result = free;
      } else {
         result = new BufferSegment(this, owner, ownerIndex, free.getEnd() - size, size);
         result.setNext(free.getNext());
         result.setPrev(free);
         if (result.getNext() != null) {
            result.getNext().setPrev(result);
         }

         free.setLength(free.getLength() - size);
         free.setNext(result);
      }

      this.updateUsed(result.getLength(), owner);
      this.checkAssertions();
      return result;
   }

   BufferSegment takeFree(long size) {
      BufferSegment entry = this.head;
      BufferSegment best = null;

      while (entry != null) {
         if (entry.isFree()) {
            if (entry.getLength() == size) {
               return entry;
            }

            if (entry.getLength() >= size && (best == null || best.getLength() > entry.getLength())) {
               best = entry;
            }
         }

         entry = entry.getNext();
      }

      return best;
   }

   @Override
   public void free(BufferSegment entry) {
      if (entry.isFree()) {
         throw new IllegalStateException("Already freed");
      }

      RegionAllocatorHandle owner = entry.getOwner();
      entry.setFree();
      this.updateUsed(-entry.getLength(), owner);
      BufferSegment next = entry.getNext();
      if (next != null && next.isFree()) {
         entry.mergeInto(next);
      }

      BufferSegment prev = entry.getPrev();
      if (prev != null && prev.isFree()) {
         prev.mergeInto(entry);
      }

      this.checkAssertions();
   }

   public abstract void deleteSingleOwner(RegionAllocatorHandle var1);

   @Override
   public boolean isEmpty() {
      return this.used <= 0L;
   }

   abstract boolean isOwnerEmpty(RegionAllocatorHandle var1);

   @Override
   public GpuBuffer getBufferObject() {
      return this.arenaBuffer;
   }

   public boolean upload(RegionAllocatorHandle owner, Stream<PendingUpload> stream) {
      GpuBuffer prevBuffer = this.arenaBuffer;
      long totalUploadBytes = 0L;
      List<PendingUpload> queue = new LinkedList<>();

      for (PendingUpload upload : stream::iterator) {
         totalUploadBytes += upload.getDataBuffer().getLength();
         queue.add(upload);
      }

      long totalUploadSize = totalUploadBytes / this.stride;
      long totalOwnerUsageAfterUploads = totalUploadSize + owner.used;
      if (totalUploadSize < this.capacity - this.used) {
         this.tryUploads(owner, queue);
      }

      if (!queue.isEmpty()) {
         this.handleResizeUploads(owner, queue, totalOwnerUsageAfterUploads);
      }

      return this.arenaBuffer != prevBuffer;
   }

   static long estimateNewCapacity(int newSegmentCount, float regionFillFractionInv, long requiredNewSize) {
      long newCapacity;
      if (newSegmentCount >= 16) {
         newCapacity = (long)(estimateTotalSize(newSegmentCount, regionFillFractionInv, requiredNewSize) * 1.5F);
      } else {
         newCapacity = (long)((float)requiredNewSize * 1.5F);
      }

      return newCapacity + 3L & -4L;
   }

   long estimateNewCapacityAfterUpload(float regionFillFractionInv, List<PendingUpload> queue) {
      long requiredNewSize = this.getNewRequiredSize(queue);
      int newSegmentCount = this.usedSegments + queue.size();
      return estimateNewCapacity(newSegmentCount, regionFillFractionInv, requiredNewSize);
   }

   static float estimateTotalSize(int newSegmentCount, float regionFillFractionInv, long requiredTotalSize) {
      long averageNewSegmentSize = requiredTotalSize / newSegmentCount + 1L;
      float expectedSegmentCount = newSegmentCount * regionFillFractionInv;
      return (float)averageNewSegmentSize * expectedSegmentCount;
   }

   long getNewRequiredSize(List<PendingUpload> queue) {
      long remainingUploadBytes = 0L;

      for (PendingUpload upload : queue) {
         remainingUploadBytes += upload.getDataBuffer().getLength();
      }

      long remainingSize = remainingUploadBytes / this.stride;
      return remainingSize + this.used;
   }

   void tryUploads(RegionAllocatorHandle owner, List<PendingUpload> queue) {
      queue.removeIf(upload -> this.tryUpload(owner, upload));
      this.stagingBuffer.flush();
   }

   private boolean tryUpload(RegionAllocatorHandle owner, PendingUpload upload) {
      ByteBuffer data = upload.getDataBuffer().getDirectBuffer();
      int elementCount = data.remaining() / this.stride;
      BufferSegment dst = this.alloc(elementCount, owner, upload.getSegmentOwnerIndex());
      if (dst == null) {
         return false;
      }

      this.stagingBuffer.enqueueCopy(data, this.arenaBuffer, dst.getOffset() * this.stride);
      upload.setResult(dst);
      return true;
   }

   void checkSegmentAssertions(BufferSegment seg) {
      if (CHECK_SEGMENT_ASSERTIONS || CHECK_ASSERTIONS) {
         if (seg.getOffset() < 0L) {
            throw new IllegalStateException("segment.start < 0: out of bounds");
         }

         if (seg.getEnd() > this.capacity) {
            throw new IllegalStateException("segment.end > arena.capacity: out of bounds");
         }

         BufferSegment next = seg.getNext();
         if (next != null) {
            if (next.getOffset() < seg.getEnd()) {
               throw new IllegalStateException("segment.next.start < segment.end: overlapping segments (corrupted)");
            }

            if (next.getOffset() > seg.getEnd()) {
               throw new IllegalStateException("segment.next.start > segment.end: not truly connected (sparsity error)");
            }

            if (next.isFree() && next.getNext() != null && next.getNext().isFree()) {
               throw new IllegalStateException("segment.free && segment.next.free: not merged consecutive segments");
            }

            if (next.getPrev() != seg) {
               throw new IllegalStateException("segment.next.prev != segment: broken linkage");
            }

            if (next == seg) {
               throw new IllegalStateException("segment.next == segment: infinite loop");
            }

            if (next == this.head) {
               throw new IllegalStateException("segment.next == arena.head: infinite loop");
            }
         }

         BufferSegment prev = seg.getPrev();
         if (prev != null) {
            if (prev.getEnd() > seg.getOffset()) {
               throw new IllegalStateException("segment.prev.end > segment.start: overlapping segments (corrupted)");
            }

            if (prev.getEnd() < seg.getOffset()) {
               throw new IllegalStateException("segment.prev.end < segment.start: not truly connected (sparsity error)");
            }

            if (prev.isFree() && prev.getPrev() != null && prev.getPrev().isFree()) {
               throw new IllegalStateException("segment.free && segment.prev.free: not merged consecutive segments");
            }

            if (prev.getNext() != seg) {
               throw new IllegalStateException("segment.prev.next != segment: broken linkage");
            }
         }
      }
   }

   void checkAssertions() {
      if (CHECK_ASSERTIONS) {
         this.checkAssertions0();
      }
   }

   private void checkAssertions0() {
      BufferSegment seg = this.head;
      long used = 0L;

      while (seg != null) {
         this.checkSegmentAssertions(seg);
         if (!seg.isFree()) {
            used += seg.getLength();
         }

         seg = seg.getNext();
      }

      if (this.used < 0L) {
         throw new IllegalStateException("arena.used < 0: failure to track");
      }

      if (this.used > this.capacity) {
         throw new IllegalStateException("arena.used > arena.capacity: failure to track");
      }

      if (this.used != used) {
         throw new IllegalStateException("arena.used is invalid");
      }
   }

   public void renderDebugMap(GuiGraphicsExtractor graphics, int x, int y, int drawWidth, int drawHeight) {
      NativeImage image = this.texture.getPixels();
      int width = image.getWidth();
      int height = image.getHeight();
      int pixelCount = width * height;
      BufferSegment seg = this.head;
      double pos = 0.0;
      int sameOwnerSegments = 0;

      while (seg != null) {
         double length = (double)seg.getLength() / this.capacity * pixelCount;
         int color;
         if (seg.isFree()) {
            color = -16777216;
         } else {
            RegionAllocatorHandle owner = seg.getOwner();
            int ownerHash = System.identityHashCode(owner);
            if (seg.getPrev() != null && seg.getPrev().getOwner() == owner) {
               sameOwnerSegments++;
            } else {
               sameOwnerSegments = 0;
            }

            color = ColorARGB.fromHSV(
               owner.identifier * 0.618034F % 1.0F,
               Mth.map(ownerHash & 0xFF, 0.0F, 255.0F, 0.5F, 1.0F),
               Mth.map(ownerHash >> 8 & 0xFF, 0.0F, 255.0F, 0.5F, 0.8F) + Mth.map(sameOwnerSegments & 3, 0.0F, 3.0F, 0.0F, 0.2F)
            );
         }

         int lineWidth = width - 1;

         while (length > 0.0) {
            int yPos = (int)Math.floor(pos / lineWidth);
            double xPos = pos - yPos * lineWidth;
            double drawLength = Math.min(length, lineWidth - xPos);
            if (yPos >= height || xPos < 0.0) {
               break;
            }

            image.fillRect((int)xPos, yPos, (int)Math.ceil(drawLength), 1, color);
            pos += drawLength;
            length -= drawLength;
         }

         seg = seg.getNext();
      }

      this.texture.upload();
      graphics.blit(RenderPipelines.GUI_TEXTURED, this.textureId, x, y, 0.0F, 0.0F, drawWidth, drawHeight, 1, 1, 1, 1);
      int usageOffset = 3;
      graphics.text(Minecraft.getInstance().font, String.format("%d MiB", MathUtil.toMib(this.getDeviceUsedMemory())), x + usageOffset, y + drawHeight - 30, -1);
      graphics.text(Minecraft.getInstance().font, "of", x + usageOffset, y + drawHeight - 20, -1);
      graphics.text(
         Minecraft.getInstance().font, String.format("%d MiB", MathUtil.toMib(this.getDeviceAllocatedMemory())), x + usageOffset, y + drawHeight - 10, -1
      );
   }
}
