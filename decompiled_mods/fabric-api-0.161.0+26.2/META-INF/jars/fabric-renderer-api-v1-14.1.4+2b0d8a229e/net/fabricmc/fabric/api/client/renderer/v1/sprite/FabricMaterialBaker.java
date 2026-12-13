package net.fabricmc.fabric.api.client.renderer.v1.sprite;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadAtlas;
import net.minecraft.resources.Identifier;

public interface FabricMaterialBaker extends SpriteFinderGetter {
   default SpriteFinder spriteFinder(Identifier atlasId) {
      throw new UnsupportedOperationException();
   }

   @Override
   default SpriteFinder spriteFinder(QuadAtlas quadAtlas) {
      return this.spriteFinder(quadAtlas.getId());
   }
}
