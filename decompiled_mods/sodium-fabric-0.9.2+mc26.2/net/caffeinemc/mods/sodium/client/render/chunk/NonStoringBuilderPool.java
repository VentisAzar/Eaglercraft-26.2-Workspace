package net.caffeinemc.mods.sodium.client.render.chunk;

import java.util.List;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.SectionBufferBuilderPool;
import org.jspecify.annotations.Nullable;

public class NonStoringBuilderPool extends SectionBufferBuilderPool {
   public NonStoringBuilderPool() {
      SectionBufferBuilderPack pack = new SectionBufferBuilderPack();
      pack.close();
      super(List.of(pack));
   }

   public @Nullable SectionBufferBuilderPack acquire() {
      return null;
   }

   public void release(SectionBufferBuilderPack blockBufferBuilderStorage) {
   }

   public boolean isEmpty() {
      return true;
   }

   public int getFreeBufferCount() {
      return 0;
   }
}
