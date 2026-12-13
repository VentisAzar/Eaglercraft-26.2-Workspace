package com.seibel.distanthorizons.common.render.blaze.wrappers.buffer;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiVertexBufferWrapper;
import com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding.IndexBufferBuilder;
import com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding.LodBufferContainer;
import com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding.LodQuadBuilder;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderThreadTaskHandler;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListCheckout;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicInteger;

public class BlazeVertexBufferWrapper implements IDhApiVertexBufferWrapper {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   private static final AtomicInteger BUFFER_COUNT_REF = new AtomicInteger(0);
   public final String name;
   public GpuBuffer vertexGpuBuffer = null;
   public int vertexCount = -1;
   public int indexCount = -1;
   public boolean uploaded = false;
   private GpuBuffer indexGpuBuffer = null;
   private static GpuBuffer GLOBAL_INDEX_GPU_BUFFER = null;

   public String getName() {
      return this.name;
   }

   @Override
   public int getVertexCount() {
      return this.vertexCount;
   }

   public GpuBuffer getIndexGpuBuffer() {
      return MC_RENDER.useSingleIbo() ? GLOBAL_INDEX_GPU_BUFFER : this.indexGpuBuffer;
   }

   public BlazeVertexBufferWrapper(String name) {
      this.name = name;
   }

   @Override
   public void uploadVertexBuffer(ByteBuffer vertexBuffer, int vertexCount) {
      int oldVertexCount = this.vertexCount;
      this.vertexCount = vertexCount;
      this.indexCount = (int)(vertexCount * 1.5);
      this.uploaded = true;
      if (this.vertexGpuBuffer == null || oldVertexCount != vertexCount) {
         if (this.vertexGpuBuffer == null) {
            BUFFER_COUNT_REF.incrementAndGet();
         }

         if (this.vertexGpuBuffer != null) {
            this.vertexGpuBuffer.close();
         }

         int usage = 40;
         int byteSize = vertexBuffer.limit() - vertexBuffer.position();
         this.vertexGpuBuffer = GPU_DEVICE.createBuffer(this::getName, usage, byteSize);
         GpuBufferSlice bufferSlice = new GpuBufferSlice(this.vertexGpuBuffer, 0L, byteSize);
         COMMAND_ENCODER.writeToBuffer(bufferSlice, vertexBuffer);
      }
   }

   @Override
   public void uploadIndexBuffer(ByteBuffer indexBuffer, int vertexCount) {
      int oldIndexCount = this.indexCount;
      this.indexCount = (int)(vertexCount * 1.5);
      if (!MC_RENDER.useSingleIbo()) {
         if (this.indexGpuBuffer == null || oldIndexCount != this.indexCount) {
            if (this.indexGpuBuffer == null) {
               BUFFER_COUNT_REF.incrementAndGet();
            }

            if (this.indexGpuBuffer != null) {
               this.indexGpuBuffer.close();
            }

            int usage = 72;
            this.indexGpuBuffer = GPU_DEVICE.createBuffer(BlazeVertexBufferWrapper::getIndexBufferName, usage, indexBuffer.capacity());
            GpuBufferSlice bufferSlice = new GpuBufferSlice(this.indexGpuBuffer, 0L, indexBuffer.capacity());
            COMMAND_ENCODER.writeToBuffer(bufferSlice, indexBuffer);
         }
      }
   }

   private static String getIndexBufferName() {
      return "distantHorizons:LodIndexBuffer";
   }

   @Override
   public void close() {
      if (this.vertexGpuBuffer != null) {
         BUFFER_COUNT_REF.decrementAndGet();
         this.vertexGpuBuffer.close();
      }

      if (this.indexGpuBuffer != null) {
         BUFFER_COUNT_REF.decrementAndGet();
         this.indexGpuBuffer.close();
      }
   }

   static {
      if (MC_RENDER.useSingleIbo()) {
         RenderThreadTaskHandler.INSTANCE.queueRunningOnRenderThread("Global IBO Creation", () -> {
            try (PhantomArrayListCheckout checkout = LodBufferContainer.ARRAY_LIST_POOL.checkoutByteBuffers(1)) {
               int maxSize = LodQuadBuilder.getMaxBufferByteSize();
               int maxVertexCount = maxSize / LodQuadBuilder.BYTES_PER_VERTEX;
               int maxQuadCount = maxVertexCount / 4;
               ByteBuffer indexBuffer = IndexBufferBuilder.populateBuffer(checkout, 0, maxQuadCount);
               int usage = 72;
               GLOBAL_INDEX_GPU_BUFFER = GPU_DEVICE.createBuffer(BlazeVertexBufferWrapper::getIndexBufferName, usage, indexBuffer.capacity());
               GpuBufferSlice bufferSlice = new GpuBufferSlice(GLOBAL_INDEX_GPU_BUFFER, 0L, indexBuffer.capacity());
               COMMAND_ENCODER.writeToBuffer(bufferSlice, indexBuffer);
            }
         });
      }
   }
}
