package com.seibel.distanthorizons.common.wrappers.gui;

import com.seibel.distanthorizons.core.logging.f3.F3Screen;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DhDebugScreenEntry implements DebugScreenEntry {
   public static void register() {
      DebugScreenEntries.register("distant_horizons", new DhDebugScreenEntry());
   }

   public void display(@NotNull DebugScreenDisplayer displayer, @Nullable Level level, @Nullable LevelChunk clientChunk, @Nullable LevelChunk serverChunk) {
      List<String> messageList = new ArrayList<>();
      F3Screen.addStringToDisplay(messageList);

      for (String message : messageList) {
         displayer.addLine(message);
      }
   }

   public boolean isAllowed(boolean reducedDebugInfo) {
      return true;
   }
}
