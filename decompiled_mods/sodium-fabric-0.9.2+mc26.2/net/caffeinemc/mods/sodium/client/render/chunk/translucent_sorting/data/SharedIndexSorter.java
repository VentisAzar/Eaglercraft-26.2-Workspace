package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data;

import java.nio.IntBuffer;
import net.caffeinemc.mods.sodium.client.util.NativeBuffer;

public record SharedIndexSorter(int quadCount) implements Sorter {
   @Override
   public NativeBuffer getIndexBuffer() {
      return null;
   }

   @Override
   public IntBuffer getIntBuffer() {
      return null;
   }

   @Override
   public void writeIndexBuffer(CombinedCameraPos cameraPos) {
   }

   @Override
   public void destroy() {
   }
}
