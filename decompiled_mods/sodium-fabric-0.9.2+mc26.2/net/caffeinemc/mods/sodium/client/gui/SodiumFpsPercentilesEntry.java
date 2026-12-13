package net.caffeinemc.mods.sodium.client.gui;

import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

public class SodiumFpsPercentilesEntry implements DebugScreenEntry {
   public void display(DebugScreenDisplayer displayer, @Nullable Level level, @Nullable LevelChunk clientChunk, @Nullable LevelChunk serverChunk) {
   }

   public boolean isAllowed(boolean reducedDebugInfo) {
      return true;
   }
}
