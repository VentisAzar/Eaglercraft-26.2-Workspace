package net.caffeinemc.mods.sodium.client.gpu.device.context;

import com.mojang.blaze3d.buffers.GpuBufferSlice.MappedView;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.MappableRingBuffer;

public class VKIndirectContext extends VKDrawContext {
   private static final int INITIAL_SIZE = 512000;
   private MappableRingBuffer ringBuffer;
   public MappedView mappedView;
   private int currentOffset;
   private int currentSize;

   public VKIndirectContext() {
      this.recreateRingBuffer(512000);
   }

   public long addCommand(int size) {
      int oldOffset = this.currentOffset;
      this.currentOffset += size;
      if (this.currentOffset >= this.currentSize) {
         this.recreateRingBuffer(Math.max(this.currentOffset, this.currentSize * 2));
      }

      return oldOffset;
   }

   private void recreateRingBuffer(int size) {
      MappableRingBuffer lastRingBuffer = this.ringBuffer;
      int lastSize = this.currentSize;
      this.currentSize = size;
      this.ringBuffer = new MappableRingBuffer(() -> "Indirect ring buffer", 538, size);
      if (lastRingBuffer != null) {
         this.mappedView.close();
         RenderSystem.getDevice()
            .createCommandEncoder()
            .copyToBuffer(lastRingBuffer.currentBuffer().slice(), this.ringBuffer.currentBuffer().slice(0L, lastSize));
         lastRingBuffer.close();
      }

      this.mappedView = this.ringBuffer.currentBuffer().map(false, true);
   }

   @Override
   public void rotate() {
      this.mappedView.close();
      this.ringBuffer.rotate();
      this.mappedView = this.ringBuffer.currentBuffer().map(false, true);
      this.currentOffset = 0;
   }

   @Override
   public void delete() {
      this.mappedView.close();
      this.ringBuffer.close();
   }

   @Override
   public void endDraw() {
   }
}
