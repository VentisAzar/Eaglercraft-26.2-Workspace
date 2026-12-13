package net.caffeinemc.mods.sodium.client.render.texture;

import net.minecraft.client.Minecraft;
import net.minecraft.data.AtlasIds;

public class SpriteFinderCache {
   private static SodiumSpriteFinder blockAtlasSpriteFinder;
   private static SodiumSpriteFinder itemAtlasSpriteFinder;

   public static SodiumSpriteFinder forBlockAtlas() {
      if (blockAtlasSpriteFinder == null) {
         blockAtlasSpriteFinder = ((ExtendedTextureAtlas)Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS)).sodium$getSpriteFinder();
      }

      return blockAtlasSpriteFinder;
   }

   public static SodiumSpriteFinder forItemAtlas() {
      if (itemAtlasSpriteFinder == null) {
         itemAtlasSpriteFinder = ((ExtendedTextureAtlas)Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.ITEMS)).sodium$getSpriteFinder();
      }

      return itemAtlasSpriteFinder;
   }

   public static void resetSpriteFinder() {
      blockAtlasSpriteFinder = null;
   }

   public static void resetItemSpriteFinder() {
      itemAtlasSpriteFinder = null;
   }
}
