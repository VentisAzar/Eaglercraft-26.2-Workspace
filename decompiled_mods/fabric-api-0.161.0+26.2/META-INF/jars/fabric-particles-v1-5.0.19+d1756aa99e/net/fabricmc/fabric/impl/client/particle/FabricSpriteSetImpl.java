package net.fabricmc.fabric.impl.client.particle;

import java.util.List;
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleResources.MutableSpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.util.RandomSource;

public record FabricSpriteSetImpl(MutableSpriteSet delegate) implements FabricSpriteSet {
   @Override
   public TextureAtlas getAtlas() {
      return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES);
   }

   @Override
   public List<TextureAtlasSprite> getSprites() {
      return this.delegate.sprites;
   }

   public TextureAtlasSprite get(int i, int j) {
      return this.delegate.get(i, j);
   }

   public TextureAtlasSprite get(RandomSource random) {
      return this.delegate.get(random);
   }

   public TextureAtlasSprite first() {
      return this.delegate.first();
   }
}
