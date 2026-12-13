package net.fabricmc.fabric.impl.client.renderer;

import net.fabricmc.fabric.api.client.renderer.v1.sprite.SpriteFinder;
import org.jspecify.annotations.Nullable;

public interface SpriteLoaderPreparationsExtension {
   @Nullable SpriteFinder fabric_spriteFinderNullable();
}
