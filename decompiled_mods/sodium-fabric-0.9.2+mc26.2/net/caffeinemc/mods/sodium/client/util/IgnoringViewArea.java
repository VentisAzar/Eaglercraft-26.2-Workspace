package net.caffeinemc.mods.sodium.client.util;

import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import org.jspecify.annotations.Nullable;

public class IgnoringViewArea extends ViewArea {
   private SectionPos ppos;

   public IgnoringViewArea(SectionRenderDispatcher sectionRenderDispatcher) {
      super(sectionRenderDispatcher, 0, 0, 0, 0, 0, null);
   }

   public void releaseAllBuffers() {
   }

   public boolean repositionCamera(SectionPos cameraSectionPos) {
      if (!cameraSectionPos.equals(this.ppos)) {
         this.ppos = cameraSectionPos;
         return true;
      } else {
         return false;
      }
   }

   public RenderSection/* @Nullable */ getRenderSectionAt(BlockPos pos) {
      return null;
   }

   protected RenderSection/* @Nullable */ getRenderSection(long sectionNode) {
      return null;
   }
}
