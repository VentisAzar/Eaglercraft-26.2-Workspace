package net.raphimc.immediatelyfast.feature.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import net.raphimc.immediatelyfast.feature.batch_animated_item_updates.AnimatedItemAtlas;
import net.raphimc.immediatelyfast.feature.map_atlas_generation.MapAtlas;
import net.raphimc.immediatelyfast.injection.interfaces.IGuiRenderer;
import net.raphimc.immediatelyfast.injection.interfaces.IMapTextureManager;

public class ImmediatelyFastDebugScreenEntry implements DebugScreenEntry {
   public static final Identifier ENTRY_ID = Identifier.fromNamespaceAndPath("immediatelyfast", "immediatelyfast");
   private static final Identifier SECTION_ID = ENTRY_ID;

   public void display(DebugScreenDisplayer displayer, Level level, LevelChunk clientChunk, LevelChunk serverChunk) {
      List<String> lines = new ArrayList<>();
      lines.add("ImmediatelyFast " + ImmediatelyFast.VERSION);
      if (Minecraft.getInstance().getMapTextureManager() instanceof IMapTextureManager mapTextureManager) {
         Collection<MapAtlas> atlasTextures = mapTextureManager.immediatelyFast$getAtlases();
         int totalMapCount = atlasTextures.stream().mapToInt(MapAtlas::getMapCount).sum();
         lines.add("Map Atlas: " + atlasTextures.size() + "x" + MapAtlas.ATLAS_SIZE + "x" + MapAtlas.ATLAS_SIZE + " (" + totalMapCount + " maps)");
      }

      if (Minecraft.getInstance().gameRenderer.guiRenderer instanceof IGuiRenderer guiRenderer) {
         AnimatedItemAtlas animatedItemAtlas = guiRenderer.immediatelyFast$getAnimatedItemAtlas();
         if (animatedItemAtlas != null) {
            lines.add(
               "Animated Item Atlas: "
                  + animatedItemAtlas.textureSize()
                  + "x"
                  + animatedItemAtlas.textureSize()
                  + " ("
                  + animatedItemAtlas.getLastUsedSlotCount()
                  + " items)"
            );
         } else {
            lines.add("Animated Item Atlas: Not allocated");
         }
      }

      if (ImmediatelyFast.signTextCache != null) {
         lines.add("Sign Text Cache: " + ImmediatelyFast.signTextCache.slotCache.size() + " entries");
      }

      displayer.addToGroup(SECTION_ID, lines);
   }

   public boolean isAllowed(boolean reducedDebugInfo) {
      return true;
   }
}
