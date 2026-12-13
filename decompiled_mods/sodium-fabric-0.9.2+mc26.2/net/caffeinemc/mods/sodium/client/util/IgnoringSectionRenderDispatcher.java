package net.caffeinemc.mods.sodium.client.util;

import java.util.function.Consumer;
import net.minecraft.TracingExecutor;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.SectionMesh;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSectionBufferSlice;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class IgnoringSectionRenderDispatcher extends SectionRenderDispatcher {
   public IgnoringSectionRenderDispatcher(
      TracingExecutor executor, RenderBuffers renderBuffers, SectionCompiler sectionCompiler, Consumer<RenderSection> onSectionMeshUpdate
   ) {
      super(executor, renderBuffers, sectionCompiler, onSectionMeshUpdate);
      super.dispose();
   }

   public void setCompiler(SectionCompiler sectionCompiler) {
   }

   public void setCameraPosition(Vec3 cameraPosition) {
   }

   public @Nullable RenderSectionBufferSlice getRenderSectionSlice(SectionMesh sectionMesh, ChunkSectionLayer layer) {
      return null;
   }

   public void lock() {
   }

   public void unlock() {
   }

   public void uploadTerrainBuffersToGpu() {
   }

   public void clearCompileQueue() {
   }

   public boolean isQueueEmpty() {
      return true;
   }

   public void dispose() {
   }

   public String getStats() {
      return "None";
   }

   public int getCompileQueueSize() {
      return 0;
   }

   public int getFreeBufferCount() {
      return 0;
   }
}
