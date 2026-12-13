package net.caffeinemc.mods.sodium.client.render.texture;

import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.render.model.SodiumQuadAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface SodiumSpriteFinder {
   TextureAtlasSprite find(ModelQuadView var1);

   TextureAtlasSprite find(float var1, float var2);

   SodiumQuadAtlas getAtlas();
}
