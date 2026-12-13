package net.caffeinemc.mods.sodium.client.render.chunk;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.textures.GpuSampler;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderListIterable;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import net.caffeinemc.mods.sodium.client.util.FogParameters;

public interface ChunkRenderer {
   void render(
      ChunkRenderMatrices var1,
      ChunkRenderListIterable var2,
      TerrainRenderPass var3,
      CameraTransform var4,
      FogParameters var5,
      boolean var6,
      GpuSampler var7,
      GpuBufferSlice var8,
      GpuBuffer var9
   );

   void rotate();

   void delete();
}
