package com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainVertexFormat;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiTerrainBufferContainer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiTerrainContainerUniformBufferWrapper;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiVertexBufferWrapper;
import com.seibel.distanthorizons.api.objects.math.DhApiVec3i;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos;
import com.seibel.distanthorizons.core.render.RenderThreadTaskHandler;
import com.seibel.distanthorizons.core.util.ExceptionUtil;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListCheckout;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListPool;
import com.seibel.distanthorizons.core.wrapperInterfaces.IWrapperFactory;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.DependencyInjection.OverrideInjector;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.Nullable;

public class LodBufferContainer implements IDhApiTerrainBufferContainer, AutoCloseable {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IWrapperFactory WRAPPER_FACTORY = SingletonInjector.INSTANCE.get(IWrapperFactory.class);
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   public static final PhantomArrayListPool ARRAY_LIST_POOL = new PhantomArrayListPool("LodBufferContainer");
   public final DhApiVec3i minCornerBlockPos;
   public final long pos;
   private final EDhApiTerrainVertexFormat vertexFormat;
   public boolean buffersUploaded = false;
   private final AbstractDhApiRenderDefinition renderDef = OverrideInjector.INSTANCE.get(AbstractDhApiRenderDefinition.class);
   private IDhApiVertexBufferWrapper[] vboOpaqueWrappers;
   private IDhApiVertexBufferWrapper[] vboTransparentWrappers;
   private IDhApiVertexBufferWrapper[] vboWithoutSsaoWrappers;
   private final IDhApiTerrainContainerUniformBufferWrapper uniformContainer;

   private LodBufferContainer(long pos, DhBlockPos minCornerBlockPos, EDhApiTerrainVertexFormat vertexFormat) {
      this.pos = pos;
      this.minCornerBlockPos = new DhApiVec3i(minCornerBlockPos.getX(), minCornerBlockPos.getY(), minCornerBlockPos.getZ());
      this.vertexFormat = vertexFormat;
      this.vboOpaqueWrappers = new IDhApiVertexBufferWrapper[0];
      this.vboTransparentWrappers = new IDhApiVertexBufferWrapper[0];
      this.vboWithoutSsaoWrappers = new IDhApiVertexBufferWrapper[0];
      this.uniformContainer = this.renderDef.createLodContainerUniformWrapper();
   }

   @Override
   public IDhApiVertexBufferWrapper[] getVboOpaqueWrappers() {
      return this.vboOpaqueWrappers;
   }

   @Override
   public IDhApiVertexBufferWrapper[] getVboTransparentWrappers() {
      return this.vboTransparentWrappers;
   }

   @Override
   public IDhApiVertexBufferWrapper[] getVboWithoutSsaoWrappers() {
      return this.vboWithoutSsaoWrappers;
   }

   @Override
   public IDhApiTerrainContainerUniformBufferWrapper getUniformContainer() {
      return this.uniformContainer;
   }

   @Override
   public byte getDetailLevel() {
      return (byte)(DhSectionPos.getDetailLevel(this.pos) - 6);
   }

   @Override
   public int getLodPosX() {
      return DhSectionPos.getX(this.pos);
   }

   @Override
   public int getLodPosZ() {
      return DhSectionPos.getZ(this.pos);
   }

   @Override
   public DhApiVec3i getMinCornerBlockPos() {
      return this.minCornerBlockPos;
   }

   public boolean isIncompatibleWith(AbstractDhApiRenderDefinition renderDefinition) {
      return this.renderDef != renderDefinition || this.vertexFormat != renderDefinition.getTerrainVertexFormat();
   }

   public static CompletableFuture<LodBufferContainer> tryMakeAndUploadBuffersAsync(
      long pos,
      IClientLevelWrapper clientLevelWrapper,
      ArrayList<ByteBuffer> opaqueBuffers,
      ArrayList<ByteBuffer> transparentBuffers,
      ArrayList<ByteBuffer> withoutSsaoBuffers,
      EDhApiTerrainVertexFormat vertexFormat
   ) {
      CompletableFuture<LodBufferContainer> future = new CompletableFuture<>();
      DhBlockPos minCornerBlockPos = new DhBlockPos(
         DhSectionPos.getMinCornerBlockX(pos), clientLevelWrapper.getMinHeight(), DhSectionPos.getMinCornerBlockZ(pos)
      );
      LodBufferContainer bufferContainer = new LodBufferContainer(pos, minCornerBlockPos, vertexFormat);
      bufferContainer.vboOpaqueWrappers = resizeWrapperArray(bufferContainer.vboOpaqueWrappers, opaqueBuffers.size());
      bufferContainer.vboTransparentWrappers = resizeWrapperArray(bufferContainer.vboTransparentWrappers, transparentBuffers.size());
      bufferContainer.vboWithoutSsaoWrappers = resizeWrapperArray(bufferContainer.vboWithoutSsaoWrappers, withoutSsaoBuffers.size());
      PhantomArrayListCheckout opaqueIndexCheckout = ARRAY_LIST_POOL.checkoutByteBuffers(opaqueBuffers.size());
      PhantomArrayListCheckout transparentIndexCheckout = ARRAY_LIST_POOL.checkoutByteBuffers(transparentBuffers.size());
      PhantomArrayListCheckout withoutSsaoIndexCheckout = ARRAY_LIST_POOL.checkoutByteBuffers(withoutSsaoBuffers.size());
      future.thenRun(() -> {
         opaqueIndexCheckout.close();
         transparentIndexCheckout.close();
         withoutSsaoIndexCheckout.close();
      });
      boolean useSingleIbo = MC_RENDER.useSingleIbo();
      ArrayList<ByteBuffer> opaqueIndexBuffers = useSingleIbo ? null : bufferContainer.createIndexBuffers(opaqueIndexCheckout, opaqueBuffers);
      ArrayList<ByteBuffer> transparentIndexBuffers = useSingleIbo ? null : bufferContainer.createIndexBuffers(transparentIndexCheckout, transparentBuffers);
      ArrayList<ByteBuffer> withoutSsaoIndexBuffers = useSingleIbo ? null : bufferContainer.createIndexBuffers(withoutSsaoIndexCheckout, withoutSsaoBuffers);
      CompletableFuture<Void> createFuture = new CompletableFuture<>();
      RenderThreadTaskHandler.INSTANCE
         .queueRunningOnRenderThread(
            "LodBufferContainer Setup",
            () -> {
               try {
                  if (Thread.interrupted() || future.isCancelled()) {
                     throw new InterruptedException();
                  }

                  createBufferWrappers(bufferContainer.renderDef, bufferContainer.vboOpaqueWrappers, opaqueBuffers);
                  createBufferWrappers(bufferContainer.renderDef, bufferContainer.vboTransparentWrappers, transparentBuffers);
                  createBufferWrappers(bufferContainer.renderDef, bufferContainer.vboWithoutSsaoWrappers, withoutSsaoBuffers);
                  createFuture.complete(null);
               } catch (Exception e) {
                  if (!ExceptionUtil.isShutdownException(e)) {
                     LOGGER.error(
                        "Unexpected issue creating buffers for pos: [" + DhSectionPos.toString(bufferContainer.pos) + "], error: [" + e.getMessage() + "].", e
                     );
                  }

                  bufferContainer.close();
                  createFuture.completeExceptionally(e);
               }
            }
         );
      createFuture.exceptionally(e -> {
         if (!ExceptionUtil.isShutdownException(e)) {
            LOGGER.error("Unexpected issue creating buffer [" + bufferContainer.minCornerBlockPos + "], error: [" + e.getMessage() + "].", e);
         }

         bufferContainer.close();
         future.completeExceptionally(e);
         return null;
      });
      createFuture.thenRun(
         () -> {
            int bytesPerVertex = bufferContainer.vertexFormat.bytesPerVertex;
            CompletableFuture<Void> opaqueFuture = uploadBuffersAsync(
               future, bufferContainer.vboOpaqueWrappers, opaqueBuffers, opaqueIndexBuffers, bytesPerVertex
            );
            CompletableFuture<Void> transparentFuture = uploadBuffersAsync(
               future, bufferContainer.vboTransparentWrappers, transparentBuffers, transparentIndexBuffers, bytesPerVertex
            );
            CompletableFuture<Void> withoutSsaoFuture = uploadBuffersAsync(
               future, bufferContainer.vboWithoutSsaoWrappers, withoutSsaoBuffers, withoutSsaoIndexBuffers, bytesPerVertex
            );
            CompletableFuture<Void> uploadFuture = CompletableFuture.allOf(opaqueFuture, transparentFuture, withoutSsaoFuture);
            uploadFuture.exceptionally(e -> {
               if (!ExceptionUtil.isShutdownException(e)) {
                  LOGGER.error("Unexpected issue uploading buffer [" + bufferContainer.minCornerBlockPos + "], error: [" + e.getMessage() + "].", e);
               }

               bufferContainer.close();
               future.completeExceptionally(e);
               return null;
            });
            uploadFuture.thenRun(() -> {
               bufferContainer.buffersUploaded = true;
               future.complete(bufferContainer);
            });
         }
      );
      return future;
   }

   private ArrayList<ByteBuffer> createIndexBuffers(PhantomArrayListCheckout checkout, ArrayList<ByteBuffer> vertexBuffers) {
      ArrayList<ByteBuffer> indexBuffers = new ArrayList<>();

      for (int i = 0; i < vertexBuffers.size(); i++) {
         ByteBuffer vertexBuffer = vertexBuffers.get(i);
         int size = vertexBuffer.limit() - vertexBuffer.position();
         int maxVertexCount = size / this.vertexFormat.bytesPerVertex;
         int quadCount = maxVertexCount / 4;
         ByteBuffer indexBuffer = IndexBufferBuilder.populateBuffer(checkout, i, quadCount);
         indexBuffers.add(indexBuffer);
      }

      return indexBuffers;
   }

   private static IDhApiVertexBufferWrapper[] resizeWrapperArray(IDhApiVertexBufferWrapper[] vbos, int newSize) {
      if (vbos.length == newSize) {
         return vbos;
      }

      IDhApiVertexBufferWrapper[] newVbos = new IDhApiVertexBufferWrapper[newSize];
      System.arraycopy(vbos, 0, newVbos, 0, Math.min(vbos.length, newSize));
      if (newSize < vbos.length) {
         for (int i = newSize; i < vbos.length; i++) {
            if (vbos[i] != null) {
               vbos[i].close();
            }
         }
      }

      return newVbos;
   }

   private static void createBufferWrappers(
      AbstractDhApiRenderDefinition renderDef, IDhApiVertexBufferWrapper[] vboWrappers, ArrayList<ByteBuffer> vertexBuffers
   ) {
      for (int i = 0; i < vertexBuffers.size(); i++) {
         if (i >= vboWrappers.length) {
            throw new RuntimeException("Too many vertex buffers!!");
         }

         if (vboWrappers[i] == null) {
            vboWrappers[i] = renderDef.createVboWrapper("distantHorizons:TerrainRenderer");
         }
      }
   }

   private static CompletableFuture<Void> uploadBuffersAsync(
      CompletableFuture<LodBufferContainer> parentFuture,
      IDhApiVertexBufferWrapper[] vboWrappers,
      ArrayList<ByteBuffer> vertexBuffers,
      @Nullable ArrayList<ByteBuffer> indexBuffers,
      int bytesPerVertex
   ) {
      ArrayList<CompletableFuture<Void>> uploadFutureList = new ArrayList<>();
      int vboIndex = 0;

      for (int i = 0; i < vertexBuffers.size(); i++) {
         if (vboIndex >= vboWrappers.length) {
            throw new RuntimeException("Too many vertex buffers!!");
         }

         IDhApiVertexBufferWrapper finalVboWrapper = vboWrappers[vboIndex];
         ByteBuffer finalVertexBuffer = vertexBuffers.get(vboIndex);
         ByteBuffer finalIndexBuffer = indexBuffers != null ? indexBuffers.get(vboIndex) : null;
         int finalVertexCount = vertexByteBufferToVertexCount(finalVertexBuffer, bytesPerVertex);
         CompletableFuture<Void> vertexUploadFuture = new CompletableFuture<>();
         uploadFutureList.add(vertexUploadFuture);
         RenderThreadTaskHandler.INSTANCE.queueRunningOnRenderThread("LodBufferContainer VBO Upload", () -> {
            try {
               if (Thread.interrupted() || parentFuture.isCancelled()) {
                  throw new InterruptedException();
               }

               finalVboWrapper.uploadVertexBuffer(finalVertexBuffer, finalVertexCount);
               vertexUploadFuture.complete(null);
            } catch (Exception e) {
               LOGGER.error("Failed to upload buffer. Error: [" + e.getMessage() + "].", e);
               vertexUploadFuture.completeExceptionally(e);
            }
         });
         if (finalIndexBuffer != null) {
            CompletableFuture<Void> indexUploadFuture = new CompletableFuture<>();
            uploadFutureList.add(indexUploadFuture);
            RenderThreadTaskHandler.INSTANCE.queueRunningOnRenderThread("LodBufferContainer IBO Upload", () -> {
               try {
                  if (Thread.interrupted() || parentFuture.isCancelled()) {
                     throw new InterruptedException();
                  }

                  finalVboWrapper.uploadIndexBuffer(finalIndexBuffer, finalVertexCount);
                  indexUploadFuture.complete(null);
               } catch (Exception e) {
                  finalVboWrapper.close();
                  indexUploadFuture.completeExceptionally(e);
               }
            });
         }

         vboIndex++;
      }

      if (vboIndex < vboWrappers.length) {
         throw new RuntimeException("Too few vertex buffers!!");
      }

      CompletableFuture<?>[] futureArray = new CompletableFuture[uploadFutureList.size()];

      for (int i = 0; i < uploadFutureList.size(); i++) {
         futureArray[i] = uploadFutureList.get(i);
      }

      return CompletableFuture.allOf(futureArray);
   }

   private static int vertexByteBufferToVertexCount(ByteBuffer buffer, int bytesPerVertex) {
      int size = buffer.limit() - buffer.position();
      return size / bytesPerVertex;
   }

   public boolean hasNonNullVbos() {
      return this.vboOpaqueWrappers != null || this.vboTransparentWrappers != null || this.vboWithoutSsaoWrappers != null;
   }

   public int vboBufferCount() {
      int count = 0;
      if (this.vboOpaqueWrappers != null) {
         count += this.vboOpaqueWrappers.length;
      }

      if (this.vboTransparentWrappers != null) {
         count += this.vboTransparentWrappers.length;
      }

      if (this.vboWithoutSsaoWrappers != null) {
         count += this.vboWithoutSsaoWrappers.length;
      }

      return count;
   }

   @Override
   public void close() {
      this.buffersUploaded = false;
      RenderThreadTaskHandler.INSTANCE.queueRunningOnRenderThread("LodBufferContainer Close", () -> {
         tryCloseBufferWrapperArray(this.vboOpaqueWrappers);
         tryCloseBufferWrapperArray(this.vboTransparentWrappers);
         tryCloseBufferWrapperArray(this.vboWithoutSsaoWrappers);
         this.uniformContainer.close();
      });
   }

   private static void tryCloseBufferWrapperArray(@Nullable IDhApiVertexBufferWrapper[] bufferWrappers) {
      if (bufferWrappers != null) {
         for (int i = 0; i < bufferWrappers.length; i++) {
            IDhApiVertexBufferWrapper buffer = bufferWrappers[i];
            bufferWrappers[i] = null;
            if (buffer != null) {
               buffer.close();
            }
         }
      }
   }
}
