package net.caffeinemc.mods.sodium.client.render.model;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;

public enum SodiumQuadAtlas {
   BLOCK,
   ITEM;

   public static SodiumQuadAtlas of(Identifier atlasTextureId) {
      if (atlasTextureId.equals(TextureAtlas.LOCATION_BLOCKS)) {
         return BLOCK;
      } else {
         return atlasTextureId.equals(TextureAtlas.LOCATION_ITEMS) ? ITEM : null;
      }
   }
}
