package dev.tr7zw.entityculling.debugEntries;

import dev.tr7zw.entityculling.EntityCullingMod;
import dev.tr7zw.entityculling.EntityCullingModBase;
import net.minecraft.client.gui.components.debug.DebugEntryCategory;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class TickCullingEntry implements DebugScreenEntry {
   private int lastTickedEntities = 0;
   private int lastSkippedEntityTicks = 0;

   public void display(DebugScreenDisplayer debugScreenDisplayer, Level level, LevelChunk levelChunk, LevelChunk levelChunk2) {
      debugScreenDisplayer.addToGroup(
         EntityCullingMod.DEBUG_CATEGORY_ID, "[Culling] Ticked Entities: " + this.lastTickedEntities + " Skipped: " + this.lastSkippedEntityTicks
      );
      if (EntityCullingModBase.instance.tickedEntities != 0 || EntityCullingModBase.instance.skippedEntityTicks != 0) {
         this.lastTickedEntities = EntityCullingModBase.instance.tickedEntities;
         this.lastSkippedEntityTicks = EntityCullingModBase.instance.skippedEntityTicks;
         EntityCullingModBase.instance.tickedEntities = 0;
         EntityCullingModBase.instance.skippedEntityTicks = 0;
      }
   }

   public boolean isAllowed(boolean reducedDebugInfo) {
      return !reducedDebugInfo;
   }

   public DebugEntryCategory category() {
      return EntityCullingMod.DEBUG_CATEGORY;
   }
}
