package dev.architectury.registry.client.particle.fabric;

import dev.architectury.registry.client.particle.ParticleProviderRegistry;
import java.util.List;
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteSet;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.util.RandomSource;

public class ParticleProviderRegistryImpl {
   public static <T extends ParticleOptions> void register(ParticleType<T> type, ParticleProvider<T> provider) {
      net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry.getInstance().register(type, provider);
   }

   public static <T extends ParticleOptions> void register(ParticleType<T> type, ParticleProviderRegistry.DeferredParticleProvider<T> provider) {
      net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry.getInstance()
         .register(type, sprites -> provider.create(new ParticleProviderRegistryImpl.ExtendedSpriteSetImpl(sprites)));
   }

   public record ExtendedSpriteSetImpl(FabricSpriteSet delegate) implements ParticleProviderRegistry.ExtendedSpriteSet {
      @Override
      public TextureAtlas getAtlas() {
         return this.delegate.getAtlas();
      }

      @Override
      public List<TextureAtlasSprite> getSprites() {
         return this.delegate.getSprites();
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
}
