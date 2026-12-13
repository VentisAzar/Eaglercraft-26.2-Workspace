package net.fabricmc.fabric.api.client.renderer.v1.sprite;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface SpriteFinder {
   TextureAtlasSprite find(QuadView var1);

   TextureAtlasSprite find(float var1, float var2);
}
