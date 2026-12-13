package net.fabricmc.fabric.api.client.renderer.v1.sprite;

public interface FabricPreparations {
   default SpriteFinder spriteFinder() {
      throw new UnsupportedOperationException();
   }
}
