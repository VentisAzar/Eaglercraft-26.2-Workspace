package net.fabricmc.fabric.api.client.renderer.v1.sprite;

public interface FabricTextureAtlas {
   default SpriteFinder spriteFinder() {
      throw new UnsupportedOperationException();
   }
}
