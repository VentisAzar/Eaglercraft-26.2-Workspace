package net.caffeinemc.mods.sodium.client.gpu.arena;

import com.mojang.blaze3d.buffers.GpuBuffer;
import java.util.stream.Stream;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;

public class RegionAllocatorHandle implements AllocatorBase, SizedTreeMap.Sized {
   private final RenderRegion region;
   private final RegionAllocatorHandle.AllocationChangeConsumer onChange;
   private BufferArena backingArena;
   long used;
   int usedSegments;
   int identifier;
   private static int nextIdentifier = 1;

   public RegionAllocatorHandle(RenderRegion region, RegionAllocatorHandle.AllocationChangeConsumer onChange, BufferArena backingArena) {
      this.region = region;
      this.onChange = onChange;
      this.backingArena = backingArena;
      this.identifier = nextIdentifier++;
      this.backingArena.registerOwner(this);
   }

   float getFillFractionInv() {
      return this.region.getFillFractionInv();
   }

   void setBackingArena(BufferArena arena) {
      this.backingArena = arena;
   }

   @Override
   public long getDeviceAllocatedMemory() {
      return this.backingArena.getDeviceAllocatedMemory();
   }

   @Override
   public long getDeviceUsedMemory() {
      return this.backingArena.getDeviceUsedMemory();
   }

   @Override
   public void free(BufferSegment entry) {
      this.backingArena.free(entry);
   }

   public void deleteSingleOwner() {
      this.backingArena.deleteSingleOwner(this);
   }

   @Override
   public boolean isEmpty() {
      return this.backingArena.isOwnerEmpty(this);
   }

   @Override
   public GpuBuffer getBufferObject() {
      return this.backingArena.getBufferObject();
   }

   public boolean upload(Stream<PendingUpload> stream) {
      BufferArena prevBackingArena = this.backingArena;
      boolean bufferChanged = this.backingArena.upload(this, stream);
      return bufferChanged || this.backingArena != prevBackingArena;
   }

   public BufferArena getBackingArena() {
      return this.backingArena;
   }

   public boolean isSingleOwner() {
      return !(this.backingArena instanceof SharedBufferArena);
   }

   public void notifyBufferChanged() {
      this.onChange.onBufferChanged();
   }

   public void notifySegmentChanged(int ownerIndex) {
      this.onChange.onSegmentChanged(ownerIndex);
   }

   @Override
   public long getSize() {
      return this.used;
   }

   @Override
   public long getIdentifier() {
      return this.identifier;
   }

   public interface AllocationChangeConsumer {
      void onBufferChanged();

      void onSegmentChanged(int var1);
   }
}
