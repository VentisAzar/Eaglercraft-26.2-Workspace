package dev.tr7zw.entityculling.debugEntries;

import dev.tr7zw.entityculling.EntityCullingMod;
import dev.tr7zw.entityculling.EntityCullingModBase;
import java.text.DecimalFormat;
import net.minecraft.client.gui.components.debug.DebugEntryCategory;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class CullTimingEntry implements DebugScreenEntry {
   private final DecimalFormat entityCullingFormatter = new DecimalFormat("###.##");

   public void display(DebugScreenDisplayer debugScreenDisplayer, Level level, LevelChunk levelChunk, LevelChunk levelChunk2) {
      debugScreenDisplayer.addToGroup(
         EntityCullingMod.DEBUG_CATEGORY_ID,
         "[Culling] Last pass: "
            + this.entityCullingFormatter.format(EntityCullingModBase.instance.cullTask.lastTime)
            + "ms/"
            + this.entityCullingFormatter.format(EntityCullingModBase.instance.lastTickTime)
            + "ms"
      );
   }

   public boolean isAllowed(boolean reducedDebugInfo) {
      return !reducedDebugInfo;
   }

   public DebugEntryCategory category() {
      return EntityCullingMod.DEBUG_CATEGORY;
   }
}
