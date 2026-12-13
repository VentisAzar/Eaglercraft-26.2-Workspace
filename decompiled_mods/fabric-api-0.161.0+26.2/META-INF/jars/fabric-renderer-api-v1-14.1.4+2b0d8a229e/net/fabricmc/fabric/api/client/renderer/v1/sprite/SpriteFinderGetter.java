package net.fabricmc.fabric.api.client.renderer.v1.sprite;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadAtlas;

@FunctionalInterface
public interface SpriteFinderGetter {
   SpriteFinder spriteFinder(QuadAtlas var1);
}
