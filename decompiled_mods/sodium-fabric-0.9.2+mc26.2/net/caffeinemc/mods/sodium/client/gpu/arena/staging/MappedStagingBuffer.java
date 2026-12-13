package net.caffeinemc.mods.sodium.client.gpu.arena.staging;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.buffers.GpuBufferSlice.MappedView;
import com.mojang.blaze3d.opengl.DirectStateAccess;
import com.mojang.blaze3d.opengl.GlBuffer;
import com.mojang.blaze3d.opengl.GlDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.PriorityQueue;
import it.unimi.dsi.fastutil.objects.ObjectArrayFIFOQueue;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import net.caffeinemc.mods.sodium.client.gpu.device.backend.DrawBackend;
import net.caffeinemc.mods.sodium.client.util.MathUtil;
import net.caffeinemc.mods.sodium.mixin.core.GpuDeviceAccessor;
import org.lwjgl.system.MemoryUtil;

public class MappedStagingBuffer implements StagingBuffer {
   private static final float UPLOAD_LIMIT_MARGIN = 0.8F;
   private final MappedStagingBuffer.MappedBuffer mappedBuffer;
   private final PriorityQueue<MappedStagingBuffer.CopyCommand> pendingCopies = new ObjectArrayFIFOQueue();
   private final PriorityQueue<MappedStagingBuffer.FencedMemoryRegion> fencedRegions = new ObjectArrayFIFOQueue();
   private int start = 0;
   private int pos = 0;
   private final int capacity;
   private int remaining;

   public MappedStagingBuffer(int capacity) {
      GpuBuffer buffer = RenderSystem.getDevice().createBuffer(() -> "Staging", 26, capacity);
      MappedView map = buffer.map(false, true);
      this.mappedBuffer = new MappedStagingBuffer.MappedBuffer(buffer, map, MemoryUtil.memAddress(map.data()));
      this.capacity = capacity;
      this.remaining = this.capacity;
   }

   @Override
   public void enqueueCopy(ByteBuffer data, GpuBuffer dst, long writeOffset) {
      int length = data.remaining();
      if (length > this.remaining) {
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(dst.slice(writeOffset, length), data);
      } else {
         int remaining = this.capacity - this.pos;
         if (length > remaining) {
            int split = length - remaining;
            this.addTransfer(data.slice(0, remaining), dst, this.pos, writeOffset);
            this.addTransfer(data.slice(remaining, split), dst, 0L, writeOffset + remaining);
            this.pos = split;
         } else {
            this.addTransfer(data, dst, this.pos, writeOffset);
            this.pos += length;
         }

         this.remaining -= length;
      }
   }

   private void addTransfer(ByteBuffer data, GpuBuffer dst, long readOffset, long writeOffset) {
      this.mappedBuffer.write(data, (int)readOffset);
      this.pendingCopies.enqueue(new MappedStagingBuffer.CopyCommand(dst, readOffset, writeOffset, data.remaining()));
   }

   @Override
   public void flush() {
      if (!this.pendingCopies.isEmpty()) {
         if (DrawBackend.BACKEND == DrawBackend.OPENGL) {
            DirectStateAccess dsa = ((GlDevice)((GpuDeviceAccessor)RenderSystem.getDevice()).sodium$getBackend()).directStateAccess();
            int buffer = ((GlBuffer)this.mappedBuffer.buffer).handle();
            int usage = this.mappedBuffer.buffer.usage();
            if (this.pos < this.start) {
               dsa.flushMappedBufferRange(buffer, this.start, this.capacity - this.start, usage);
               dsa.flushMappedBufferRange(buffer, 0L, this.pos, usage);
            } else {
               dsa.flushMappedBufferRange(buffer, this.start, this.pos - this.start, usage);
            }
         }

         int bytes = 0;

         for (MappedStagingBuffer.CopyCommand command : consolidateCopies(this.pendingCopies)) {
            bytes = (int)(bytes + command.bytes);
            RenderSystem.getDevice()
               .createCommandEncoder()
               .copyToBuffer(this.mappedBuffer.buffer.slice(command.readOffset, command.bytes), command.buffer.slice(command.writeOffset, command.bytes));
         }

         this.fencedRegions.enqueue(new MappedStagingBuffer.FencedMemoryRegion(RenderSystem.getDevice().createCommandEncoder().createFence(), bytes));
         this.start = this.pos;
      }
   }

   private static List<MappedStagingBuffer.CopyCommand> consolidateCopies(PriorityQueue<MappedStagingBuffer.CopyCommand> queue) {
      List<MappedStagingBuffer.CopyCommand> merged = new ArrayList<>();
      MappedStagingBuffer.CopyCommand last = null;

      while (!queue.isEmpty()) {
         MappedStagingBuffer.CopyCommand command = (MappedStagingBuffer.CopyCommand)queue.dequeue();
         if (last != null
            && last.buffer == command.buffer
            && last.writeOffset + last.bytes == command.writeOffset
            && last.readOffset + last.bytes == command.readOffset) {
            last.bytes = last.bytes + command.bytes;
         } else {
            merged.add(last = new MappedStagingBuffer.CopyCommand(command));
         }
      }

      return merged;
   }

   @Override
   public void delete() {
      while (!this.fencedRegions.isEmpty()) {
         MappedStagingBuffer.FencedMemoryRegion region = (MappedStagingBuffer.FencedMemoryRegion)this.fencedRegions.dequeue();
         GpuFence fence = region.fence();
         fence.awaitCompletion(1000L);
         fence.close();
      }

      this.mappedBuffer.delete();
      this.pendingCopies.clear();
   }

   @Override
   public void flip() {
      while (!this.fencedRegions.isEmpty()) {
         MappedStagingBuffer.FencedMemoryRegion region = (MappedStagingBuffer.FencedMemoryRegion)this.fencedRegions.first();
         GpuFence fence = region.fence();
         if (fence.awaitCompletion(0L)) {
            fence.close();
            this.fencedRegions.dequeue();
            this.remaining = this.remaining + region.length();
            continue;
         }
         break;
      }
   }

   @Override
   public long getUploadSizeLimit(long frameDuration) {
      return (long)(this.capacity * 0.8F);
   }

   @Override
   public String toString() {
      return "Mapped (%s/%s MiB)".formatted(MathUtil.toMib(this.remaining), MathUtil.toMib(this.capacity));
   }

   private static final class CopyCommand {
      private final GpuBuffer buffer;
      private final long readOffset;
      private final long writeOffset;
      private long bytes;

      private CopyCommand(GpuBuffer buffer, long readOffset, long writeOffset, long bytes) {
         this.buffer = buffer;
         this.readOffset = readOffset;
         this.writeOffset = writeOffset;
         this.bytes = bytes;
      }

      public CopyCommand(MappedStagingBuffer.CopyCommand command) {
         this.buffer = command.buffer;
         this.writeOffset = command.writeOffset;
         this.readOffset = command.readOffset;
         this.bytes = command.bytes;
      }
   }

   private record FencedMemoryRegion(GpuFence fence, int length) {
   }

   private record MappedBuffer(GpuBuffer buffer, MappedView map, long mapAddr) {
      public void delete() {
         this.map.close();
         this.buffer.close();
      }

      public void write(ByteBuffer data, int readOffset) {
         MemoryUtil.memCopy(MemoryUtil.memAddress(data), this.mapAddr + readOffset, data.remaining());
      }
   }
}
